#!/usr/bin/env python3
"""Zet de Surefire-rapporten (target/surefire-reports/TEST-*.xml) om naar een Markdown-samenvatting.

Gebruik: python scripts/test-summary.py [titel] [--bugs known-bugs.json] >> "$GITHUB_STEP_SUMMARY"

Toont totalen, de falende tests en de flaky tests (geslaagd na een retry; die moeten onderzocht worden).
Met --bugs worden falende tests die bij een bekend bugrapport horen (bug-reports/) apart getoond, met een link:
die zijn verwacht rood. De rest is onverwacht (een fout in onze test of een nieuwe bug).
"""
import glob
import json
import os
import sys
import xml.etree.ElementTree as ET  # invoer is ons eigen Surefire-rapport, geen onbetrouwbare XML

args = sys.argv[1:]
bugs_file = None
if "--bugs" in args:
    i = args.index("--bugs")
    bugs_file = args[i + 1]
    del args[i:i + 2]
title = args[0] if args else "Resultaten mobile-tests"
known = json.load(open(bugs_file, encoding="utf-8")) if bugs_file and os.path.exists(bugs_file) else []


def bug_link(bug_id):
    """Link naar het bugrapport op GitHub (enkel de id buiten GitHub Actions)."""
    files = sorted(glob.glob(os.path.join("..", "bug-reports", f"{bug_id}-*.md")))
    repo = os.environ.get("GITHUB_REPOSITORY")
    if not files or not repo:
        return bug_id
    server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    return f"[{bug_id}]({server}/{repo}/blob/main/bug-reports/{os.path.basename(files[0])})"


def bug_for(name):
    for entry in known:
        if any(m in name for m in entry["match"]):
            return entry["bug"]
    return None


totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
failed, flaky = [], []

for path in sorted(glob.glob("target/surefire-reports/TEST-*.xml")):
    suite = ET.parse(path).getroot()
    for key in totals:
        totals[key] += int(suite.get(key, 0))
    for case in suite.iter("testcase"):
        raw = f"{case.get('classname', '')} {case.get('name')}"
        name = f"{case.get('classname', '').rsplit('.', 1)[-1]} / {case.get('name')}"
        problem = case.find("failure") if case.find("failure") is not None else case.find("error")
        if problem is not None:
            failed.append((name, (problem.get("message") or problem.get("type") or "").strip().splitlines()[:1], bug_for(raw)))
        elif case.find("flakyFailure") is not None or case.find("flakyError") is not None:
            flaky.append(name)

passed = totals["tests"] - totals["failures"] - totals["errors"] - totals["skipped"]
print(f"## {title}\n")
if totals["tests"] == 0:
    print("**Geen testresultaten gevonden.** Is de build vóór het uitvoeren van de tests mislukt?")
    sys.exit(0)
print("| Tests | Geslaagd | Gefaald | Fouten | Overgeslagen | Flaky |")
print("|---:|---:|---:|---:|---:|---:|")
print(f"| {totals['tests']} | {passed} | {totals['failures']} | {totals['errors']} | {totals['skipped']} | {len(flaky)} |\n")


def reason_of(reason):
    return (reason[0] if reason else "").replace("|", "\\|")[:200]


known_failed = [f for f in failed if f[2]]
other_failed = [f for f in failed if not f[2]]
if other_failed:
    print("### Falende tests" + (" (onverwacht: onze test of een nieuwe bug)" if known else "") + "\n")
    print("| Test | Reden |")
    print("|---|---|")
    for name, reason, _ in other_failed:
        print(f"| {name} | {reason_of(reason)} |")
    print()
if known_failed:
    print("### Bekende bugs (verwacht rood, de app is fout)\n")
    print("| Bugrapport | Test | Reden |")
    print("|---|---|---|")
    for name, reason, bug in known_failed:
        print(f"| {bug_link(bug)} | {name} | {reason_of(reason)} |")
    print()
if flaky:
    print("### Flaky tests (geslaagd na een retry, onderzoeken!)\n")
    for name in flaky:
        print(f"- {name}")
    print()
if known:
    seen = {f[2] for f in known_failed}
    missing = sorted({e["bug"] for e in known} - seen)
    if missing:
        print("Geen falende test gezien voor " + ", ".join(bug_link(b) for b in missing) + ": mogelijk opgelost (of niet in deze run uitgevoerd).\n")
if not failed and not flaky:
    print("Alle tests zijn geslaagd, zonder retries.")
