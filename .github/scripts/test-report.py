#!/usr/bin/env python3
"""Eén testrapport voor de hele run: API, web en mobiel samen (PE 4: "elke run levert een rapport op").

Gebruik:
  python3 .github/scripts/test-report.py <map-met-artifacts> --out <map> [--title ...] [--suite full|smoke]
         [--job api=success --job web=failure ...]

Schrijft:
- <out>/testrapport.html: zelfstandig HTML-bestand (geen externe bestanden), met per niveau de totalen en de poort,
  de bekende bugs met link naar het bugrapport, onverwachte fouten, flaky tests en de lijst van alle tests;
- <out>/testrapport.md: dezelfde samenvatting in Markdown, voor de Summary van de run ($GITHUB_STEP_SUMMARY);
- <out>/testrapport.json: de cijfers per niveau, voor wie verder wil rekenen (bv. de metrics in de presentatie).

De volledige rapporten per niveau (Newman-HTML, surefire-HTML met traces, Cucumber-HTML met screenshots) blijven
apart als artifact bestaan; dit rapport verwijst ernaar.
"""
import argparse
import datetime
import html
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import testresults as tr  # noqa: E402

UNITS = {"api": "assertions", "web": "tests", "mobiel": "scenario's"}
JOB_LABEL = {"success": "geslaagd", "failure": "rood", "cancelled": "geannuleerd", "skipped": "overgeslagen"}


def pct(part, whole):
    return f"{100 * part / whole:.1f} %".replace(".", ",") if whole else "-"


def summarize(results, jobs):
    levels = {}
    for level in tr.LEVELS:
        rs = [r for r in results if r.level == level]
        executed = [r for r in rs if r.status != "skipped"]
        variants = sorted({r.variant for r in rs})
        known_failed = [r for r in rs if r.known_failure]
        unexpected = [r for r in rs if r.unexpected]
        flaky = [r for r in rs if r.status == "flaky"]
        passed = [r for r in rs if r.status in ("passed", "flaky")]
        stable = [r for r in executed if not r.known_failure and r.group != "bekende-bugs"]
        job = jobs.get(level)
        if not rs:
            gate = "geen resultaten" + (f" (job {JOB_LABEL.get(job, job)})" if job else "")
            gate_ok = job in (None, "success", "skipped") and job != "failure"
        else:
            gate_ok = not unexpected and job in (None, "success")
            gate = "groen" if gate_ok else ("rood: onverwachte fouten" if unexpected else f"rood (job {JOB_LABEL.get(job, job)})")
        levels[level] = {
            "naam": tr.LEVEL_NAMES[level], "eenheid": UNITS[level], "varianten": variants,
            "uitgevoerd": len(executed), "geslaagd": len(passed), "bekende_bugs": len(known_failed),
            "onverwacht": len(unexpected), "flaky": len(flaky), "overgeslagen": len(rs) - len(executed),
            "stabiel_uitgevoerd": len(stable), "stabiel_geslaagd": len([r for r in stable if r.status in ("passed", "flaky")]),
            "poort": gate, "poort_groen": gate_ok,
        }
    return levels


def bug_overview(results, reports):
    """Per bekende bug: hoeveel controles falen, of 'mogelijk opgelost' als de tests ervan uitgevoerd én geslaagd zijn."""
    rows = []
    for level in tr.LEVELS:
        for bug in tr.known_bug_ids(level):
            rs = [r for r in results if r.level == level and r.bug == bug]
            failing = [r for r in rs if r.status == "failed"]
            if failing:
                state = f"{len(failing)} falend"
            elif any(r.status in ("passed", "flaky") for r in rs):
                state = "niet gezien: de tests ervan slagen (mogelijk opgelost)"
            else:
                state = "niet uitgevoerd in deze run"
            info = reports.get(bug, {})
            rows.append({"bug": bug, "niveau": level, "titel": info.get("title", ""), "ernst": info.get("severity", ""),
                         "status": state, "aantal": len(failing), "url": tr.bug_url(bug, reports)})
    return rows


def markdown(title, meta, levels, bugs, results):
    out = [f"## {title}", ""]
    out.append(" · ".join(f"**{k}:** {v}" for k, v in meta.items() if v))
    out += ["", "| Niveau | Poort (onze tests) | Uitgevoerd | Geslaagd | Bekende bugs (rood, verwacht) | Onverwacht | Flaky |",
            "|---|---|---:|---:|---:|---:|---:|"]
    for lv in levels.values():
        icon = "✅" if lv["poort_groen"] else "❌"
        out.append(f"| {lv['naam']} ({', '.join(lv['varianten']) or '-'}) | {icon} {lv['poort']} | {lv['uitgevoerd']} {lv['eenheid']} | "
                   f"{lv['geslaagd']} ({pct(lv['geslaagd'], lv['uitgevoerd'])}) | {lv['bekende_bugs']} | {lv['onverwacht']} | {lv['flaky']} |")
    unexpected = [r for r in results if r.unexpected]
    if unexpected:
        out += ["", "### Onverwachte fouten (een fout in onze test of een nieuwe bug)", "", "| Niveau | Test | Reden |", "|---|---|---|"]
        out += [f"| {tr.LEVEL_NAMES[r.level]} ({r.variant}) | {r.suite} / {r.name} | {r.message.replace('|', '/')[:200]} |" for r in unexpected]
    flaky = [r for r in results if r.status == "flaky"]
    if flaky:
        out += ["", "### Flaky (geslaagd na een retry, onderzoeken)", ""]
        out += [f"- {tr.LEVEL_NAMES[r.level]} ({r.variant}): {r.suite} / {r.name}" for r in flaky]
    shown = [b for b in bugs if b["status"] != "niet uitgevoerd in deze run"]
    if shown:
        out += ["", "### Bekende bugs", "", "| Bugrapport | Ernst | Titel | In deze run |", "|---|---|---|---|"]
        for b in shown:
            link = f"[{b['bug']}]({b['url']})" if b["url"] else b["bug"]
            out.append(f"| {link} | {b['ernst']} | {b['titel']} | {b['status']} |")
    out += ["", "Volledig rapport met alle tests: artifact **testrapport** (`testrapport.html`). "
            "De rapporten per niveau (Newman, surefire met traces, Cucumber met screenshots) staan in de andere artifacts van deze run."]
    return "\n".join(out) + "\n"


CSS = """
body{font-family:system-ui,-apple-system,Segoe UI,Roboto,sans-serif;margin:0;color:#1f2328;background:#f6f8fa}
main{max-width:1100px;margin:0 auto;padding:24px}
h1{font-size:24px;margin:0 0 4px}h2{font-size:18px;margin:32px 0 8px}
.meta{color:#59636e;font-size:14px}.meta a{color:inherit}
.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:12px;margin-top:16px}
.card{background:#fff;border:1px solid #d1d9e0;border-radius:8px;padding:16px}
.card h3{margin:0 0 8px;font-size:16px}.big{font-size:28px;font-weight:600}
.ok{color:#1a7f37}.bad{color:#cf222e}.warn{color:#9a6700}.muted{color:#59636e}
table{border-collapse:collapse;width:100%;background:#fff;font-size:14px}
th,td{border:1px solid #d1d9e0;padding:6px 8px;text-align:left;vertical-align:top}th{background:#f0f3f6}
td.num{text-align:right;white-space:nowrap}td a{white-space:nowrap}
details{background:#fff;border:1px solid #d1d9e0;border-radius:8px;margin:6px 0;padding:6px 12px}
summary{cursor:pointer;font-weight:600}
.pill{display:inline-block;border-radius:10px;padding:0 8px;font-size:12px;font-weight:600;white-space:nowrap}
.passed{background:#dafbe1;color:#1a7f37}.failed{background:#ffebe9;color:#cf222e}
.known{background:#fff8c5;color:#9a6700}.flaky{background:#fff1e5;color:#bc4c00}.skipped{background:#eff2f5;color:#59636e}
.msg{color:#59636e;font-size:12px;word-break:break-word}
"""


def pill(r):
    if r.known_failure:
        return '<span class="pill known">bekende bug</span>'
    label = {"passed": "geslaagd", "failed": "onverwacht rood", "flaky": "flaky", "skipped": "overgeslagen"}[r.status]
    return f'<span class="pill {r.status}">{label}</span>'


def render_html(title, meta, levels, bugs, results):
    e = html.escape
    p = [f"<!DOCTYPE html><html lang=\"nl\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
         f"<title>{e(title)}</title><style>{CSS}</style></head><body><main>",
         f"<h1>{e(title)}</h1><div class=\"meta\">"]
    p.append(" · ".join(f"{e(k)}: " + (f'<a href="{e(v[1])}">{e(v[0])}</a>' if isinstance(v, tuple) else e(str(v)))
                        for k, v in meta.items() if v))
    p.append("</div>")
    all_green = all(lv["poort_groen"] for lv in levels.values())
    p.append(f"<p class=\"{'ok' if all_green else 'bad'}\"><strong>"
             + ("Alle poorten groen: geen onverwachte fouten. Wat rood is, is een gemelde bug van de app."
                if all_green else "Minstens één poort is rood: er is een fout in onze tests of een nieuwe, nog niet gemelde bug.")
             + "</strong></p><div class=\"cards\">")
    for lv in levels.values():
        cls = "ok" if lv["poort_groen"] else "bad"
        stable = (f"Zonder bekende bugs: {lv['stabiel_geslaagd']} van {lv['stabiel_uitgevoerd']} "
                  f"({pct(lv['stabiel_geslaagd'], lv['stabiel_uitgevoerd'])})")
        p.append(f"<div class=\"card\"><h3>{e(lv['naam'])} <span class=\"muted\">({e(', '.join(lv['varianten']) or '-')})</span></h3>"
                 f"<div class=\"big {cls}\">{lv['geslaagd']} / {lv['uitgevoerd']}</div>"
                 f"<div class=\"muted\">{e(lv['eenheid'])} geslaagd ({pct(lv['geslaagd'], lv['uitgevoerd'])}). {e(stable)}</div>"
                 f"<p>Poort: <strong class=\"{cls}\">{e(lv['poort'])}</strong><br>"
                 f"Bekende bugs (rood, verwacht): {lv['bekende_bugs']}<br>Onverwacht rood: {lv['onverwacht']}<br>"
                 f"Flaky: {lv['flaky']} · Overgeslagen: {lv['overgeslagen']}</p></div>")
    p.append("</div>")

    unexpected = [r for r in results if r.unexpected]
    p.append("<h2>Onverwachte fouten</h2>")
    if unexpected:
        p.append("<p>Een fout in onze testcode of een nieuwe bug van de app: onderzoeken en ofwel de test herstellen, "
                 "ofwel een bugrapport maken en de test koppelen in <code>known-bugs.json</code>.</p>"
                 "<table><tr><th>Niveau</th><th>Test</th><th>Reden</th></tr>")
        for r in unexpected:
            p.append(f"<tr><td>{e(tr.LEVEL_NAMES[r.level])} ({e(r.variant)})</td><td>{e(r.suite)}<br><strong>{e(r.name)}</strong></td>"
                     f"<td class=\"msg\">{e(r.message)}</td></tr>")
        p.append("</table>")
    else:
        p.append("<p class=\"ok\">Geen.</p>")

    flaky = [r for r in results if r.status == "flaky"]
    p.append("<h2>Flaky tests</h2>")
    if flaky:
        p.append("<p>Geslaagd na een retry: telt als geslaagd, maar moet onderzocht worden.</p><table><tr><th>Niveau</th><th>Test</th><th>Fout bij de eerste poging</th></tr>")
        for r in flaky:
            p.append(f"<tr><td>{e(tr.LEVEL_NAMES[r.level])} ({e(r.variant)})</td><td>{e(r.suite)} / {e(r.name)}</td><td class=\"msg\">{e(r.message)}</td></tr>")
        p.append("</table>")
    else:
        p.append("<p class=\"ok\">Geen.</p>")

    p.append("<h2>Bekende bugs</h2><p>Elke falende test van een bekende bug hoort bij een bugrapport in <code>bug-reports/</code>.</p>"
             "<table><tr><th>Bugrapport</th><th>Niveau</th><th>Ernst</th><th>Titel</th><th>In deze run</th></tr>")
    for b in bugs:
        link = f'<a href="{e(b["url"])}">{e(b["bug"])}</a>' if b["url"] else e(b["bug"])
        cls = "bad" if b["aantal"] else ("warn" if "opgelost" in b["status"] else "muted")
        p.append(f"<tr><td>{link}</td><td>{e(tr.LEVEL_NAMES[b['niveau']])}</td><td>{e(b['ernst'])}</td><td>{e(b['titel'])}</td>"
                 f"<td class=\"{cls}\">{e(b['status'])}</td></tr>")
    p.append("</table>")

    p.append("<h2>Alle tests</h2>")
    for level in tr.LEVELS:
        rs = [r for r in results if r.level == level]
        if not rs:
            continue
        p.append(f"<h3>{e(tr.LEVEL_NAMES[level])}</h3>")
        suites = {}
        for r in rs:
            suites.setdefault((r.variant, r.suite), []).append(r)
        for (variant, suite), items in suites.items():
            bad = sum(1 for r in items if r.status == "failed")
            label = f"{suite}" + (f" ({variant})" if len({r.variant for r in rs}) > 1 else "")
            counts = f"{sum(1 for r in items if r.status in ('passed', 'flaky'))} van {sum(1 for r in items if r.status != 'skipped')} geslaagd"
            p.append(f"<details{' open' if any(r.unexpected for r in items) else ''}><summary>{e(label)} "
                     f"<span class=\"{'bad' if bad else 'muted'}\">· {counts}</span></summary><table>")
            for r in items:
                bug = ""
                if r.bug:
                    url = tr.bug_url(r.bug)
                    bug = f' <a href="{e(url)}">{e(r.bug)}</a>' if url else f" {e(r.bug)}"
                secs = f"{r.seconds:.1f} s" if r.seconds else ""
                p.append(f"<tr><td>{pill(r)}{bug}</td><td>{e(r.name)}"
                         + (f"<div class=\"msg\">{e(r.message)}</div>" if r.message and r.status != "passed" else "")
                         + f"</td><td class=\"num\">{secs}</td></tr>")
            p.append("</table></details>")
    p.append("<p class=\"muted\">Gemaakt door <code>.github/scripts/test-report.py</code> uit de artifacts van deze run.</p></main></body></html>")
    return "\n".join(p)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("artifacts")
    ap.add_argument("--out", required=True)
    ap.add_argument("--title", default="QAcademy: testrapport")
    ap.add_argument("--suite", default="")
    ap.add_argument("--job", action="append", default=[], help="niveau=resultaat van de job, bv. web=success")
    args = ap.parse_args()

    jobs = dict(j.split("=", 1) for j in args.job)
    jobs = {("mobiel" if k in ("mobile", "mobiel") else k): v for k, v in jobs.items()}
    results = tr.collect(args.artifacts)
    reports = tr.bug_reports()
    levels = summarize(results, jobs)
    bugs = bug_overview(results, reports)

    run_id = os.environ.get("GITHUB_RUN_ID")
    run_url = tr.repo_url(f"/actions/runs/{run_id}") if run_id else ""
    sha = os.environ.get("GITHUB_SHA", "")[:7]
    when = datetime.datetime.now(datetime.timezone.utc).strftime("%d/%m/%Y %H:%M UTC")
    meta_html = {"Suite": args.suite, "Datum": when, "Commit": sha,
                 "Run": (f"#{os.environ.get('GITHUB_RUN_NUMBER', run_id)}", run_url) if run_url else ""}
    meta_md = {"Suite": args.suite, "Datum": when, "Commit": sha, "Run": f"[{run_id}]({run_url})" if run_url else ""}

    os.makedirs(args.out, exist_ok=True)
    with open(os.path.join(args.out, "testrapport.html"), "w", encoding="utf-8") as fh:
        fh.write(render_html(args.title, meta_html, levels, bugs, results))
    with open(os.path.join(args.out, "testrapport.md"), "w", encoding="utf-8") as fh:
        fh.write(markdown(args.title, meta_md, levels, bugs, results))
    with open(os.path.join(args.out, "testrapport.json"), "w", encoding="utf-8") as fh:
        json.dump({"niveaus": levels, "bekende_bugs": bugs,
                   "onverwacht": [r.key for r in results if r.unexpected],
                   "flaky": [r.key for r in results if r.status == "flaky"]}, fh, ensure_ascii=False, indent=2)
    # Exitcode 0: de poorten zitten in de pipelines zelf; het rapport moet er altijd komen.


if __name__ == "__main__":
    main()
