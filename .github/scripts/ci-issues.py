#!/usr/bin/env python3
"""Maakt automatisch een issue (bugrapport) voor elke test die onverwacht faalt, zonder dubbels.

Gebruik (in een job ná de tests, met de artifacts van de run gedownload):
  python3 .github/scripts/ci-issues.py <map-met-artifacts> --level web|api|mobiel [--job-result success|failure]
         [--threshold 5] [--dry-run]

Wat telt: enkel "onverwacht" (testresults.py), dus wat ook de poort rood maakt: een fout in onze test of een
nieuwe bug. Tests van bekende bugs (bug-reports/, known-bugs.json) hebben al een bugrapport en krijgen geen issue.

Geen dubbels, ook niet na veel runs:
- Elke test heeft een vaste sleutel (niveau, variant en testnaam; zie Result.key). Die staat verborgen in het issue.
  Er is per sleutel hoogstens één issue: bestaat het al, dan wordt het bijgewerkt (laatst gezien, aantal runs)
  in plaats van een nieuw te maken. Dezelfde run twee keer verwerken (re-run van de job) telt maar één keer.
- Gesloten en de test faalt opnieuw: het issue gaat terug open, met een reactie. Gesloten als "not planned"
  (bewust genegeerd): dan blijft het dicht.
- Slaagt de test weer (zonder retry) in een latere run: het issue wordt automatisch gesloten, met de run erbij.
- Faalt een groot deel tegelijk (meer dan --threshold onverwachte fouten per niveau en variant, bv. de SUT ligt
  plat of het inloggen werkt niet): één verzamel-issue in plaats van tientallen losse.
- Faalt de job zonder testresultaten (build, emulator, ...): één pipeline-issue per niveau.
- Labels: "ci-fout" en het niveau. Enkel issues met het label "ci-fout" worden ooit aangepast.

Omgeving: GITHUB_TOKEN (issues: write), GITHUB_REPOSITORY, GITHUB_RUN_ID, GITHUB_RUN_ATTEMPT, GITHUB_SHA.
Met --dry-run wordt enkel getoond wat er zou gebeuren (geen token nodig, wel om bestaande issues te lezen).
"""
import argparse
import datetime
import json
import os
import re
import sys
import urllib.error
import urllib.parse
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import testresults as tr  # noqa: E402

LABEL = "ci-fout"
LABEL_COLORS = {LABEL: ("d73a4a", "Automatisch gemeld door de pipeline: test faalt zonder bugrapport"),
                "api": ("1d76db", "API-tests (Newman)"), "web": ("0e8a16", "Web-tests (Playwright)"),
                "mobiel": ("5319e7", "Mobiele tests (Appium)")}
MARKER = re.compile(r"<!-- ci-issue (\{.*?\}) -->", re.S)
MAX_RUNS_KEPT = 20


class GitHub:
    def __init__(self, dry_run):
        self.api = os.environ.get("GITHUB_API_URL", "https://api.github.com")
        self.repo = os.environ["GITHUB_REPOSITORY"]
        self.token = os.environ.get("GITHUB_TOKEN") or os.environ.get("GH_TOKEN")
        self.dry_run = dry_run
        if not self.token and not dry_run:
            sys.exit("GITHUB_TOKEN ontbreekt.")

    def call(self, method, path, body=None, write=True):
        if write and self.dry_run:
            print(f"  [dry-run] {method} {path} {json.dumps(body, ensure_ascii=False)[:160] if body else ''}")
            return {}
        req = urllib.request.Request(f"{self.api}/repos/{self.repo}{path}", method=method,
                                     data=json.dumps(body).encode() if body is not None else None)
        req.add_header("Accept", "application/vnd.github+json")
        req.add_header("X-GitHub-Api-Version", "2022-11-28")
        if self.token:
            req.add_header("Authorization", f"Bearer {self.token}")
        if body is not None:
            req.add_header("Content-Type", "application/json")
        with urllib.request.urlopen(req, timeout=30) as resp:
            raw = resp.read()
            return json.loads(raw) if raw else {}

    def issues(self):
        """Alle issues met het label ci-fout (open en gesloten), zonder pull requests."""
        found, page = [], 1
        while page <= 20:
            q = urllib.parse.urlencode({"labels": LABEL, "state": "all", "per_page": 100, "page": page})
            batch = self.call("GET", f"/issues?{q}", write=False)
            found += [i for i in batch if "pull_request" not in i]
            if len(batch) < 100:
                break
            page += 1
        return found

    def ensure_labels(self, names):
        for name in names:
            color, description = LABEL_COLORS[name]
            try:
                self.call("POST", "/labels", {"name": name, "color": color, "description": description})
            except urllib.error.HTTPError as err:
                if err.code != 422:  # 422 = bestaat al
                    raise


def meta_of(issue):
    m = MARKER.search(issue.get("body") or "")
    if not m:
        return None
    try:
        return json.loads(m.group(1))
    except ValueError:
        return None


def run_info():
    run_id = os.environ.get("GITHUB_RUN_ID", "lokaal")
    return {"run": run_id,
            "url": tr.repo_url(f"/actions/runs/{run_id}") if run_id != "lokaal" else "",
            "sha": os.environ.get("GITHUB_SHA", "")[:7],
            "datum": datetime.datetime.now(datetime.timezone.utc).strftime("%d/%m/%Y %H:%M UTC")}


def run_link(info):
    return f"[run {info['run']}]({info['url']})" if info.get("url") else f"run {info['run']}"


def reproduce(r):
    if r.level == "web":
        method = r.name.split("(", 1)[0]
        return (f"cd web-tests\nmvn test -Dtest='{r.suite}#{method}' -Dbrowser.type={r.variant}"
                + ("  # zonder -DexcludedGroups, want het is een known-bug-test" if r.group == "bekende-bugs" else ""))
    if r.level == "mobiel":
        scenario = r.name.split(" - Examples", 1)[0]
        return f"cd mobile-tests\nmvn test -Ddevice.udid=<udid> \"-Dcucumber.filter.name=^{re.escape(scenario)}\""
    return f"cd api-tests\nnode tools/run-newman.mjs\n# en bekijk in reports/newman-report.html de request \"{r.suite}\""


def body_for(meta, title_lines, message, repro, tests=None):
    first, last = meta["first"], meta["last"]
    rows = "\n".join(f"| {k} | {v} |" for k, v in title_lines)
    parts = [
        "Automatisch gemeld door de pipeline: een test faalt zonder bugrapport. Dat is een fout in onze testcode "
        "of een nieuwe bug van de app.",
        "",
        "| | |", "|---|---|", rows,
        f"| Eerst gezien | {run_link(first)} op {first['datum']}, commit `{first['sha']}` |",
        f"| Laatst gezien | {run_link(last)} op {last['datum']}, commit `{last['sha']}` |",
        f"| Aantal runs met deze fout | {meta['count']} |",
        "",
    ]
    if tests:
        parts += ["### Falende tests (laatste run)", ""] + [f"- {t}" for t in tests[:50]]
        if len(tests) > 50:
            parts.append(f"- ... en nog {len(tests) - 50}")
        parts.append("")
    if message:
        parts += ["### Foutmelding (laatste run)", "", "```", message[:1500], "```", ""]
    if repro:
        parts += ["### Reproduceren", "", "```bash", repro, "```", ""]
    parts += [
        "### Rapporten",
        "",
        f"Screenshots, traces, logs en het volledige rapport staan onder *Artifacts* van {run_link(last)}.",
        "",
        "### Wat nu?",
        "",
        "- **Fout in onze test:** test herstellen. Dit issue sluit vanzelf zodra de test in een volgende run op `main` slaagt.",
        "- **Bug in de app:** bugrapport maken in `bug-reports/` (sjabloon), de test als bekende bug koppelen "
        "(`known-bug` tag en `known-bugs.json`), hier naar het rapport verwijzen en dit issue sluiten.",
        "- **Niet relevant:** sluiten als *not planned*. Dan heropent de pipeline het niet meer.",
        "",
        f"<!-- ci-issue {json.dumps(meta, ensure_ascii=False)} -->",
    ]
    return "\n".join(parts)


class Sync:
    def __init__(self, gh, level):
        self.gh, self.level = gh, level
        self.info = run_info()
        self.run_key = f"{self.info['run']}.{os.environ.get('GITHUB_RUN_ATTEMPT', '1')}"
        self.by_fp = {}
        for issue in sorted(gh.issues(), key=lambda i: i["number"]):
            meta = meta_of(issue)
            if meta and meta.get("fp"):
                # Bij een dubbel (zou niet mogen) wint het oudste issue; de rest wordt niet meer aangeraakt.
                self.by_fp.setdefault(meta["fp"], (issue, meta))
        self.stats = {"nieuw": 0, "bijgewerkt": 0, "heropend": 0, "gesloten": 0, "overgeslagen": 0}
        self.labels_ready = False

    def _labels(self):
        if not self.labels_ready:
            self.gh.ensure_labels([LABEL, self.level])
            self.labels_ready = True

    def failing(self, fp, title, title_lines, message, repro, tests=None):
        found = self.by_fp.get(fp)
        if found is None:
            meta = {"fp": fp, "count": 1, "first": self.info, "last": self.info, "runs": [self.run_key]}
            self._labels()
            print(f"NIEUW: {title}")
            created = self.gh.call("POST", "/issues", {"title": title[:250], "labels": [LABEL, self.level],
                                                       "body": body_for(meta, title_lines, message, repro, tests)})
            self.by_fp[fp] = (created or {"number": 0, "state": "open"}, meta)
            self.stats["nieuw"] += 1
            return
        issue, meta = found
        number = issue["number"]
        if issue["state"] == "closed" and issue.get("state_reason") == "not_planned":
            print(f"OVERGESLAGEN (#{number} gesloten als not planned): {title}")
            self.stats["overgeslagen"] += 1
            return
        if self.run_key in meta.get("runs", []):
            print(f"AL VERWERKT in deze run (#{number}): {title}")
            return
        meta = {**meta, "count": int(meta.get("count", 1)) + 1, "last": self.info,
                "runs": (meta.get("runs", []) + [self.run_key])[-MAX_RUNS_KEPT:]}
        update = {"body": body_for(meta, title_lines, message, repro, tests)}
        if issue["state"] == "closed":
            update["state"] = "open"
            print(f"HEROPEND #{number}: {title}")
            self.gh.call("POST", f"/issues/{number}/comments",
                         {"body": f"Faalt opnieuw in {run_link(self.info)} (commit `{self.info['sha']}`). Automatisch heropend."})
            self.stats["heropend"] += 1
        else:
            print(f"BIJGEWERKT #{number} ({meta['count']} runs): {title}")
            self.stats["bijgewerkt"] += 1
        self.gh.call("PATCH", f"/issues/{number}", update)
        self.by_fp[fp] = ({**issue, "state": "open"}, meta)

    def passing(self, fp, why):
        found = self.by_fp.get(fp)
        if not found or found[0]["state"] != "open":
            return
        issue, meta = found
        number = issue["number"]
        print(f"GESLOTEN #{number}: {why}")
        self.gh.call("POST", f"/issues/{number}/comments",
                     {"body": f"{why} in {run_link(self.info)} (commit `{self.info['sha']}`). Automatisch gesloten."})
        self.gh.call("PATCH", f"/issues/{number}", {"state": "closed", "state_reason": "completed"})
        self.by_fp[fp] = ({**issue, "state": "closed", "state_reason": "completed"}, meta)
        self.stats["gesloten"] += 1


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("artifacts")
    ap.add_argument("--level", required=True, choices=tr.LEVELS)
    ap.add_argument("--job-result", default="", help="resultaat van de testjob (needs.<job>.result)")
    ap.add_argument("--threshold", type=int, default=5)
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    results = [r for r in tr.collect(args.artifacts) if r.level == args.level]
    sync = Sync(GitHub(args.dry_run), args.level)
    name = tr.LEVEL_NAMES[args.level]
    pipeline_fp = f"{args.level}:pipeline"

    for variant in sorted({r.variant for r in results}):
        rs = [r for r in results if r.variant == variant]
        unexpected = [r for r in rs if r.unexpected]
        mass_fp = f"{args.level}:{variant}:massaal"
        if len(unexpected) > args.threshold:
            # Grote storing: één verzamel-issue. Bestaande issues van deze tests worden wel bijgewerkt.
            sync.failing(mass_fp, f"[CI {args.level}/{variant}] {len(unexpected)} tests falen tegelijk",
                         [("Niveau", f"{name}, {variant}"), ("Soort", f"verzamel-issue: meer dan {args.threshold} onverwachte fouten in één run")],
                         unexpected[0].message, "",
                         [f"{r.suite} / {r.name}: {r.message[:150]}" for r in unexpected])
            for r in unexpected:
                if r.key in sync.by_fp:
                    sync.failing(r.key, f"[CI {args.level}/{variant}] {r.suite} / {r.name}",
                                 [("Niveau", f"{name}, {variant}"), ("Test", f"`{r.suite}` / `{r.name}`"), ("Groep", r.group)],
                                 r.message, reproduce(r))
        else:
            for r in unexpected:
                sync.failing(r.key, f"[CI {args.level}/{variant}] {r.suite} / {r.name}",
                             [("Niveau", f"{name}, {variant}"), ("Test", f"`{r.suite}` / `{r.name}`"), ("Groep", r.group)],
                             r.message, reproduce(r))
            if any(r.status == "passed" for r in rs):
                sync.passing(mass_fp, f"Niet meer massaal: {len(unexpected)} onverwachte fout(en)")
        for r in rs:
            if r.status == "passed":
                sync.passing(r.key, "De test slaagt opnieuw")

    if args.job_result == "failure" and not any(r.unexpected for r in results):
        sync.failing(pipeline_fp, f"[CI {args.level}] De pipeline faalt zonder falende test",
                     [("Niveau", name), ("Soort", "de testjob is rood, maar er is geen falende test gevonden "
                                                  "(build, installatie, emulator, ontbrekende secret, ...)")],
                     "", "")
    elif args.job_result == "success" or results:
        sync.passing(pipeline_fp, "De pipeline levert opnieuw testresultaten")

    print(" · ".join(f"{k}: {v}" for k, v in sync.stats.items()))
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary and not args.dry_run:
        with open(summary, "a", encoding="utf-8") as fh:
            fh.write(f"### Automatische issues ({name})\n\n"
                     + " · ".join(f"{k}: {v}" for k, v in sync.stats.items())
                     + f"\n\n[Open issues met label `{LABEL}`]({tr.repo_url('/issues?q=is%3Aissue+is%3Aopen+label%3A' + LABEL)})\n")


if __name__ == "__main__":
    main()
