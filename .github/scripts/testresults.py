#!/usr/bin/env python3
"""Leest de testresultaten van een run in één formaat, voor alle drie de niveaus.

Invoer: een map met de artifacts van een run, zoals actions/download-artifact ze neerzet (één submap per artifact):
- newman-report-<omgeving>/newman-report.json                 API (Newman)
- stable-tests-<browser>-<shard>/surefire-reports/TEST-*.xml  web, stabiele tests
- known-bug-tests-<browser>/surefire-reports/TEST-*.xml       web, tests van bekende bugs
- smoke-tests-<browser>/surefire-reports/TEST-*.xml           web, smoketests
- mobile-tests-report-<ronde>/surefire-reports/TEST-*.xml     mobiel (Cucumber via JUnit), per ronde

Bekende bugs komen uit dezelfde bestanden als de poorten van de pipelines (api-tests/known-bugs.json,
web-tests/known-bugs.json en mobile-tests/known-bugs.json), met dezelfde regels:
- API: elke falende assertion wordt gekoppeld (zoals tools/classify.mjs);
- web en mobiel: enkel in de job of ronde van de bekende bugs (zoals scripts/test-summary.py --bugs).
Zo betekent "onverwacht" hier precies wat een rode poort betekent: een fout in onze test of een nieuwe bug.

Gebruikt door test-report.py (gecombineerd rapport) en ci-issues.py (automatische issues).
"""
import glob
import json
import os
import re
import xml.etree.ElementTree as ET  # invoer is ons eigen Surefire-rapport, geen onbetrouwbare XML
from dataclasses import dataclass

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
LEVELS = ("api", "web", "mobiel")
LEVEL_NAMES = {"api": "API (Newman)", "web": "Web (Playwright)", "mobiel": "Mobiel (Appium)"}
STATUS_ORDER = {"failed": 0, "flaky": 1, "passed": 2, "skipped": 3}


@dataclass
class Result:
    level: str       # api | web | mobiel
    variant: str     # API: omgeving, web: browser, mobiel: toestel
    group: str       # stabiel, bekende-bugs, smoke, ...
    suite: str       # API: request, web: testklasse, mobiel: feature
    name: str        # API: assertion, web: testmethode, mobiel: scenario
    status: str      # passed | failed | flaky | skipped
    message: str = ""
    bug: str = None  # id van het bugrapport (bug-reports/), enkel voor tests van bekende bugs
    seconds: float = 0.0
    artifact: str = ""

    @property
    def key(self):
        """Vaste sleutel van een test: zelfde test, niveau en variant = zelfde sleutel, run na run."""
        return f"{self.level}:{self.variant}:{self.suite}#{self.name}"

    @property
    def unexpected(self):
        return self.status == "failed" and not self.bug

    @property
    def known_failure(self):
        return self.status == "failed" and bool(self.bug)


def _load(path):
    full = os.path.join(REPO_ROOT, path)
    if not os.path.exists(full):
        return []
    with open(full, encoding="utf-8") as fh:
        return json.load(fh)


def _first_line(text):
    for line in (text or "").strip().splitlines():
        if line.strip():
            return line.strip()[:300]
    return ""


def _artifact_meta(name):
    """(niveau, variant, groep) uit de naam van een artifact, of None als het geen testresultaten zijn."""
    if m := re.fullmatch(r"newman-report-(.+)", name):
        return "api", m.group(1), "volledig"
    if m := re.fullmatch(r"stable-tests-(chromium|firefox|webkit)-(.+)", name):
        return "web", m.group(1), "stabiel"
    if m := re.fullmatch(r"known-bug-tests-(chromium|firefox|webkit)", name):
        return "web", m.group(1), "bekende-bugs"
    if m := re.fullmatch(r"smoke-tests-(chromium|firefox|webkit)", name):
        return "web", m.group(1), "smoke"
    if m := re.fullmatch(r"mobile-tests-report-(.+)", name):
        return "mobiel", "android-14", m.group(1)
    return None


def _api_results(path, variant, artifact):
    known = _load("api-tests/known-bugs.json")
    with open(path, encoding="utf-8") as fh:
        report = json.load(fh)
    merged = {}
    for ex in report.get("run", {}).get("executions", []):
        request = ex.get("item", {}).get("name", "?")
        item_id = ex.get("item", {}).get("id", request)
        for a in ex.get("assertions") or []:
            test = a.get("assertion", "?")
            error = a.get("error")
            hit = next((k for k in known
                        if (not k.get("request") or request.startswith(k["request"]))
                        and (not k.get("assertion") or test.startswith(k["assertion"]))), None)
            bug = hit["bug"] if hit else None
            if a.get("skipped"):
                status = "skipped"
            else:
                status = "failed" if error else "passed"
            res = Result("api", variant, "volledig", request, test, status,
                         _first_line(error.get("message")) if error else "", bug, 0.0, artifact)
            key = (item_id, test)
            # Een request kan meer dan eens lopen: één fout volstaat om de assertion als gefaald te tellen.
            if key not in merged or STATUS_ORDER[res.status] < STATUS_ORDER[merged[key].status]:
                merged[key] = res
    return list(merged.values())


def _cucumber_features(root):
    """Featurenamen uit alle cucumber.json-bestanden onder `root` (een ronde kent enkel zijn eigen features)."""
    names = set()
    for path in glob.glob(os.path.join(root, "**", "cucumber-reports", "*.json"), recursive=True):
        try:
            with open(path, encoding="utf-8") as fh:
                names |= {f.get("name", "") for f in json.load(fh) if f.get("name")}
        except (OSError, ValueError):
            pass
    return sorted(names, key=len, reverse=True)


def _surefire_results(directory, level, variant, group, artifact, features=()):
    known_file = {"web": "web-tests/known-bugs.json", "mobiel": "mobile-tests/known-bugs.json"}[level]
    known = _load(known_file) if group == "bekende-bugs" else []
    results = []
    for path in sorted(glob.glob(os.path.join(directory, "TEST-*.xml"))):
        root = ET.parse(path).getroot()
        for case in root.iter("testcase"):
            classname = case.get("classname", "")
            name = case.get("name", "?")
            if level == "mobiel":
                # Cucumber via JUnit: "<feature> - <scenario>" (de klasse is altijd RunCucumberTest). Featurenamen
                # bevatten zelf " - ", dus we splitsen op de langste bekende featurenaam uit cucumber.json.
                feature = next((f for f in features if name.startswith(f + " - ")), None)
                suite, name = (feature, name[len(feature) + 3:]) if feature else ("Cucumber", name)
            else:
                suite = classname.rsplit(".", 1)[-1]
            problem = case.find("failure") if case.find("failure") is not None else case.find("error")
            if problem is not None:
                status = "failed"
                message = _first_line(problem.get("message") or problem.get("type") or problem.text)
            elif case.find("skipped") is not None:
                status, message = "skipped", _first_line(case.find("skipped").get("message"))
            elif case.find("flakyFailure") is not None or case.find("flakyError") is not None:
                flaky = case.find("flakyFailure") if case.find("flakyFailure") is not None else case.find("flakyError")
                status, message = "flaky", _first_line(flaky.get("message") or flaky.get("type"))
            else:
                status, message = "passed", ""
            raw = f"{classname} {case.get('name', '')}"
            bug = next((e["bug"] for e in known if any(m in raw for m in e["match"])), None)
            results.append(Result(level, variant, group, suite, name, status, message, bug,
                                  float(case.get("time") or 0), artifact))
    return results


def collect(root):
    """Alle resultaten onder `root`. Een test die in een ronde overgeslagen en in een andere uitgevoerd werd
    (mobiel: stabiel en bekende-bugs), telt één keer, met de uitgevoerde status."""
    results = []
    features = _cucumber_features(root)
    for artifact in sorted(os.listdir(root)) if os.path.isdir(root) else []:
        meta = _artifact_meta(artifact)
        if not meta:
            continue
        level, variant, group = meta
        base = os.path.join(root, artifact)
        if level == "api":
            for path in glob.glob(os.path.join(base, "**", "newman-report.json"), recursive=True):
                results += _api_results(path, variant, artifact)
        else:
            for directory in glob.glob(os.path.join(base, "**", "surefire-reports"), recursive=True):
                results += _surefire_results(directory, level, variant, group, artifact, features)
    best = {}
    for r in results:
        if r.key not in best or STATUS_ORDER[r.status] < STATUS_ORDER[best[r.key].status]:
            best[r.key] = r
    return sorted(best.values(), key=lambda r: (LEVELS.index(r.level), r.variant, r.suite, r.name))


def bug_reports():
    """{id: {"file": ..., "title": ..., "severity": ...}} voor alle bugrapporten in bug-reports/."""
    reports = {}
    for path in sorted(glob.glob(os.path.join(REPO_ROOT, "bug-reports", "*-*.md"))):
        file = os.path.basename(path)
        m = re.match(r"((?:WEB-|MOB-)?BUG-\d+)-", file)
        if not m:
            continue
        with open(path, encoding="utf-8") as fh:
            text = fh.read()
        title = re.search(r"^#\s+[^:\n]+:\s*(.+)$", text, re.M)
        severity = re.search(r"^\|\s*Ernst\s*\|\s*([^|]+?)\s*\|", text, re.M)
        reports[m.group(1)] = {"file": file, "title": title.group(1).strip() if title else "",
                               "severity": severity.group(1) if severity else ""}
    return reports


def known_bug_ids(level):
    path = {"api": "api-tests/known-bugs.json", "web": "web-tests/known-bugs.json",
            "mobiel": "mobile-tests/known-bugs.json"}[level]
    return sorted({e["bug"] for e in _load(path)})


def repo_url(path=""):
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    repo = os.environ.get("GITHUB_REPOSITORY", "Milan-Hermans/automated_software_testing_team1")
    return f"{server}/{repo}{path}"


def bug_url(bug_id, reports=None):
    reports = reports if reports is not None else bug_reports()
    info = reports.get(bug_id)
    return repo_url(f"/blob/main/bug-reports/{info['file']}") if info else None
