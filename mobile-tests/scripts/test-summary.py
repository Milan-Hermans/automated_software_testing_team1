#!/usr/bin/env python3
"""Zet de Surefire-rapporten (target/surefire-reports/TEST-*.xml) om naar een Markdown-samenvatting.

Gebruik: python scripts/test-summary.py [titel] >> "$GITHUB_STEP_SUMMARY"

Toont totalen, de falende tests en de flaky tests (geslaagd na een retry; die moeten onderzocht worden).
"""
import glob
import sys
import xml.etree.ElementTree as ET  # invoer is ons eigen Surefire-rapport, geen onbetrouwbare XML

title = sys.argv[1] if len(sys.argv) > 1 else "Resultaten mobile-tests"
totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
failed, flaky = [], []

for path in sorted(glob.glob("target/surefire-reports/TEST-*.xml")):
    suite = ET.parse(path).getroot()
    for key in totals:
        totals[key] += int(suite.get(key, 0))
    for case in suite.iter("testcase"):
        name = f"{case.get('classname', '').rsplit('.', 1)[-1]} / {case.get('name')}"
        problem = case.find("failure") if case.find("failure") is not None else case.find("error")
        if problem is not None:
            failed.append((name, (problem.get("message") or problem.get("type") or "").strip().splitlines()[:1]))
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

if failed:
    print("### Falende tests\n")
    print("| Test | Reden |")
    print("|---|---|")
    for name, reason in failed:
        text = (reason[0] if reason else "").replace("|", "\\|")[:200]
        print(f"| {name} | {text} |")
    print()
if flaky:
    print("### Flaky tests (geslaagd na een retry, onderzoeken!)\n")
    for name in flaky:
        print(f"- {name}")
    print()
if not failed and not flaky:
    print("Alle tests zijn geslaagd, zonder retries.")
