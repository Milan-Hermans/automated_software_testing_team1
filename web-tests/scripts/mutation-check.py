#!/usr/bin/env python3
"""Mutatiecontrole: laat elke stabiele web-test bewust falen om te bewijzen dat zijn assertie iets aantoont.

De opdracht (PE 2, "Gebruik van AI"): "Laat tests altijd eens bewust falen (bv. door een verwachte waarde aan te
passen) om te zien dat ze iets aantonen." Dit script doet dat automatisch en herhaalbaar, voor elke testmethode:

1. Het zoekt de laatste assertie van de methode (of, als de methode enkel een hulpmethode oproept zoals
   AccessAssertions.assertAccessDenied, de laatste assertie van die hulpmethode).
2. Het past die aan, op dezelfde regel (de regelnummers blijven gelijk):
   - een letterlijke verwachte waarde verandert: tekst krijgt "#mutant" erbij, een aantal of statuscode +1;
   - anders wordt de assertie omgekeerd: .not() erbij of eraf, assertTrue <-> assertFalse, assertEquals -> assertNotEquals.
3. Het voert enkel die test uit (alle invocaties bij een geparametriseerde test), zonder retry.
4. De mutant is "gedood" als elke invocatie faalt op precies de gemuteerde regel (stacktrace). Faalt de test elders
   (bv. een time-out), dan telt dat niet als bewijs. Overleeft de mutant (bv. de assertie staat in een if), dan
   probeert het script de vorige assertie. Een test is bewezen als elke invocatie door minstens één mutant gedood
   is (bv. een switch met een assertie per rol).

Resultaat: Markdown-tabel (per methode: assertie, mutatie, uitkomst) op stdout en in --out als JSON.
Exitcode 1 als een test geen enkele gedode mutant heeft: die test toont dan niets aan.

Gebruik (vanuit web-tests/, met QACADEMY_PASSWORD gezet):
  python3 scripts/mutation-check.py [--package auth] [--test CatalogBrowseTest#freeCourseShowsFree] [--list]
         [--out target/mutation-report.json] [-- extra Maven-argumenten, bv. -Dbrowser.type=chromium]
Met --list worden enkel de mutaties getoond (geen Maven), om ze na te kijken.
"""
import argparse
import glob
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET  # invoer is ons eigen Surefire-rapport

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEST_DIR = os.path.join(ROOT, "src", "test", "java")
TESTS_PKG = os.path.join(TEST_DIR, "be", "pxl", "qacademy", "tests")
RUN_TIMEOUT = int(os.environ.get("MUTATION_RUN_TIMEOUT", "600"))
ASSERT_START = re.compile(r"(?:(?:org\.junit\.jupiter\.api\.)?Assertions\.)?\b(assertThat|assertEquals|assertTrue|assertFalse|assertNotNull|assertNull)\(")
JUNIT_FQN = "org.junit.jupiter.api.Assertions."


# ---------------------------------------------------------------- Java-bron lezen

def skip_literal(src, i):
    """Index net na een string- of char-literal die begint op i."""
    quote = src[i]
    if src.startswith('"""', i):
        end = src.index('"""', i + 3)
        return end + 3
    i += 1
    while src[i] != quote:
        i += 2 if src[i] == "\\" else 1
    return i + 1


def skip_comment(src, i):
    if src.startswith("//", i):
        end = src.find("\n", i)
        return len(src) if end < 0 else end
    if src.startswith("/*", i):
        return src.index("*/", i + 2) + 2
    return i


def match_close(src, i, open_ch, close_ch):
    """Index van het sluitteken dat hoort bij het openteken op i (strings en commentaar overgeslagen)."""
    depth = 0
    while i < len(src):
        c = src[i]
        if c in "\"'":
            i = skip_literal(src, i)
            continue
        j = skip_comment(src, i)
        if j != i:
            i = j
            continue
        if c == open_ch:
            depth += 1
        elif c == close_ch:
            depth -= 1
            if depth == 0:
                return i
        i += 1
    raise ValueError("geen sluitteken gevonden")


def statement_end(src, i):
    """Index van de ';' die de statement vanaf i afsluit (op diepte 0)."""
    depth = 0
    while i < len(src):
        c = src[i]
        if c in "\"'":
            i = skip_literal(src, i)
            continue
        j = skip_comment(src, i)
        if j != i:
            i = j
            continue
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        elif c == ";" and depth == 0:
            return i
        i += 1
    raise ValueError("geen einde van de statement")


def method_body(src, name):
    """(start, einde) van de body van methode `name` (de eerste definitie), of None."""
    m = re.search(r"\bvoid\s+" + re.escape(name) + r"\s*\(", src)
    if not m:
        return None
    close_params = match_close(src, m.end() - 1, "(", ")")
    brace = src.index("{", close_params)
    return brace, match_close(src, brace, "{", "}")


def line_of(src, index):
    return src.count("\n", 0, index) + 1


def assertions_in(src, start, end):
    """Alle asserties (begin, einde incl. ';') tussen start en end, buiten commentaar."""
    found, i = [], start
    while i < end:
        c = src[i]
        if c in "\"'":
            i = skip_literal(src, i)
            continue
        j = skip_comment(src, i)
        if j != i:
            i = j
            continue
        m = ASSERT_START.match(src, i)
        if m and (i == 0 or not (src[i - 1].isalnum() or src[i - 1] in "_.")):
            stop = statement_end(src, i)
            found.append((i, stop + 1))
            i = stop + 1
            continue
        i += 1
    return found


def split_args(text):
    """Splits de argumenten van een oproep op komma's op diepte 0."""
    args, depth, cur, i = [], 0, "", 0
    while i < len(text):
        c = text[i]
        if c in "\"'":
            j = skip_literal(text, i)
            cur += text[i:j]
            i = j
            continue
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        if c == "," and depth == 0:
            args.append(cur.strip())
            cur = ""
        else:
            cur += c
        i += 1
    if cur.strip():
        args.append(cur.strip())
    return args


# ---------------------------------------------------------------- mutaties

STRING_LIT = re.compile(r'^"(?:[^"\\]|\\.)*"$')
INT_LIT = re.compile(r"^-?\d+$")


def mutate(stmt):
    """(gemuteerde statement, uitleg) of None. Blijft op dezelfde regels (geen nieuwe regeleinden)."""
    m = ASSERT_START.match(stmt)
    kind = m.group(1)
    if kind == "assertThat":
        open_paren = m.end() - 1
        close = match_close(stmt, open_paren, "(", ")")
        rest = stmt[close + 1:]
        call = re.match(r"(\s*\.not\(\))?\s*\.(\w+)\(", rest)
        if not call:
            return None
        negated = bool(call.group(1))
        method = call.group(2)
        args_open = close + 1 + call.end() - 1
        args_close = match_close(stmt, args_open, "(", ")")
        args = split_args(stmt[args_open + 1:args_close])
        if not negated and len(args) >= 1 and STRING_LIT.match(args[0]) and method in ("hasText", "containsText", "hasValue", "hasAttribute", "hasTitle"):
            new_arg = args[0][:-1] + '#mutant"'
            mutated = stmt[:args_open + 1] + stmt[args_open + 1:args_close].replace(args[0], new_arg, 1) + stmt[args_close:]
            return mutated, f"verwachte tekst {args[0]} -> {new_arg}"
        if not negated and method == "hasCount" and len(args) == 1:
            mutated = stmt[:args_open + 1] + f"({args[0]}) + 1" + stmt[args_close:]
            return mutated, f"verwacht aantal {args[0]} -> {args[0]} + 1"
        if negated:
            not_start = close + 1 + rest.index(".not()")
            return stmt[:not_start] + stmt[not_start + len(".not()"):], f".not() weggehaald: {method} moet nu wel gelden"
        return stmt[:close + 1] + ".not()" + stmt[close + 1:], f".not() toegevoegd: {method} mag nu niet gelden"
    prefix_end = m.start(1)
    args_open = m.end() - 1
    args_close = match_close(stmt, args_open, "(", ")")
    args = split_args(stmt[args_open + 1:args_close])
    if kind == "assertEquals":
        if args and INT_LIT.match(args[0]):
            new = str(int(args[0]) + 1)
            mutated = stmt[:args_open + 1] + stmt[args_open + 1:args_close].replace(args[0], new, 1) + stmt[args_close:]
            return mutated, f"verwachte waarde {args[0]} -> {new}"
        if args and STRING_LIT.match(args[0]):
            new = args[0][:-1] + '#mutant"'
            mutated = stmt[:args_open + 1] + stmt[args_open + 1:args_close].replace(args[0], new, 1) + stmt[args_close:]
            return mutated, f"verwachte waarde {args[0]} -> {new}"
        return JUNIT_FQN + "assertNotEquals" + stmt[m.end(1):], "assertEquals -> assertNotEquals"
    swap = {"assertTrue": "assertFalse", "assertFalse": "assertTrue", "assertNotNull": "assertNull", "assertNull": "assertNotNull"}[kind]
    return JUNIT_FQN + swap + stmt[m.end(1):], f"{kind} -> {swap}"


# ---------------------------------------------------------------- tests zoeken

def test_methods(path):
    """Stabiele testmethoden in een bestand: @Test of @ParameterizedTest, zonder @Tag("known-bug").

    Leest de annotaties vooruit in: een annotatie kan haakjes, accolades en strings bevatten (@CsvSource({...})).
    """
    with open(path, encoding="utf-8") as fh:
        src = fh.read()
    found, pending, i = [], [], 0
    while i < len(src):
        c = src[i]
        if c in "\"'":
            i = skip_literal(src, i)
            continue
        j = skip_comment(src, i)
        if j != i:
            i = j
            continue
        if c == "@" and re.match(r"@[A-Za-z_][\w.]*", src[i:]):
            m = re.match(r"@[A-Za-z_][\w.]*\s*", src[i:])
            k = i + m.end()
            if k < len(src) and src[k] == "(":
                k = match_close(src, k, "(", ")") + 1
            pending.append(src[i:k])
            i = k
            continue
        if not c.isspace():
            if pending:
                decl = re.match(r"[^;{=(]*?\bvoid\s+(\w+)\s*\(", src[i:])
                annotations = " ".join(pending)
                is_test = re.search(r"(?:^|\s)@(?:Test|ParameterizedTest)\b", annotations)
                if decl and is_test and '@Tag("known-bug")' not in annotations:
                    found.append(decl.group(1))
                pending = []
        i += 1
    return found


def helper_files(test_path):
    return [test_path] + sorted(p for p in glob.glob(os.path.join(os.path.dirname(test_path), "*.java")) if p != test_path)


def candidates(test_path, method):
    """Asserties om te muteren, de belangrijkste eerst: [(bestand, begin, einde)]."""
    with open(test_path, encoding="utf-8") as fh:
        src = fh.read()
    start, end = method_body(src, method)
    own = [(test_path, s, e) for s, e in assertions_in(src, start, end)]
    if own:
        return list(reversed(own))
    # Geen eigen asserties: de hulpmethoden die de test oproept (zelfde klasse of zelfde package).
    result = []
    for name in re.findall(r"\b(\w+)\s*\(", src[start:end]):
        for path in helper_files(test_path):
            with open(path, encoding="utf-8") as fh:
                hsrc = fh.read()
            body = method_body(hsrc, name)
            if body and re.search(r"\bstatic\b[^;{]*\bvoid\s+" + re.escape(name) + r"\s*\(", hsrc):
                result += [(path, s, e) for s, e in reversed(assertions_in(hsrc, *body))]
                break
    seen, unique = set(), []
    for c in result:
        if c not in seen:
            seen.add(c)
            unique.append(c)
    return unique


# ---------------------------------------------------------------- uitvoeren

def run_test(cls, method, maven_args):
    fqcn_glob = f"**/{cls}"
    cmd = ["mvn", "-B", "-q", "test", f"-Dtest={fqcn_glob}#{method}", "-DexcludedGroups=known-bug",
           "-Dsurefire.rerunFailingTestsCount=0", "-Dmaven.test.failure.ignore=true",
           "-Dsurefire.failIfNoSpecifiedTests=false"] + maven_args
    try:
        proc = subprocess.run(cmd, check=False, cwd=ROOT, capture_output=True, text=True, timeout=RUN_TIMEOUT)
    except subprocess.TimeoutExpired as exc:
        out = exc.stdout.decode(errors="replace") if isinstance(exc.stdout, bytes) else (exc.stdout or "")
        proc = subprocess.CompletedProcess(cmd, -1, out, f"\nafgebroken na {RUN_TIMEOUT} s")
        return proc, []
    reports = glob.glob(os.path.join(ROOT, "target", "surefire-reports", f"TEST-*.{cls}.xml"))
    return proc, reports


def outcome(reports, method, file, line):
    """{invocatie: "regel" | "elders" | "geslaagd"}: faalt elke invocatie op de gemuteerde regel?"""
    result = {}
    needle = f"({os.path.basename(file)}:{line})"
    for path in reports:
        for case in ET.parse(path).getroot().iter("testcase"):
            name = case.get("name", "")
            if name.split("(", 1)[0] != method:
                continue
            problem = case.find("failure") if case.find("failure") is not None else case.find("error")
            if problem is None:
                result[name] = "geslaagd"
            else:
                trace = (problem.text or "") + (case.findtext("system-err") or "")
                result[name] = "regel" if needle in trace else "elders"
    return result


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--package", help="enkel dit package onder tests/ (bv. auth)")
    ap.add_argument("--test", help="enkel deze test: Klasse#methode")
    ap.add_argument("--list", action="store_true", help="enkel de mutaties tonen")
    ap.add_argument("--out", default=os.path.join(ROOT, "target", "mutation-report.json"))
    ap.add_argument("--max-tries", type=int, default=5, help="aantal asserties om te proberen per test")
    args, maven_args = ap.parse_known_args()
    maven_args = [a for a in maven_args if a != "--"]

    files = sorted(glob.glob(os.path.join(TESTS_PKG, args.package or "*", "*Test.java")))
    rows, exit_code = [], 0
    for path in files:
        cls = os.path.basename(path)[:-5]
        for method in test_methods(path):
            if args.test and args.test != f"{cls}#{method}":
                continue
            row = {"test": f"{cls}#{method}", "pogingen": []}
            invocations, killed = set(), set()
            for file, start, end in candidates(path, method)[:args.max_tries]:
                with open(file, encoding="utf-8") as fh:
                    original = fh.read()
                stmt = original[start:end]
                mutation = mutate(stmt)
                if mutation is None:
                    continue
                mutated_stmt, explanation = mutation
                assert mutated_stmt.count("\n") == stmt.count("\n")
                line = line_of(original, start) + stmt[:stmt.find("(")].count("\n")
                attempt = {"bestand": os.path.relpath(file, ROOT), "regel": line, "assertie": " ".join(stmt.split()),
                           "mutatie": explanation}
                row["pogingen"].append(attempt)
                if args.list:
                    continue
                try:
                    with open(file, "w", encoding="utf-8") as fh:
                        fh.write(original[:start] + mutated_stmt + original[end:])
                    proc, reports = run_test(cls, method, maven_args)
                finally:
                    with open(file, "w", encoding="utf-8") as fh:
                        fh.write(original)
                result = outcome(reports, method, file, line)
                total = len(result)
                at_line = sum(1 for v in result.values() if v == "regel")
                elsewhere = sum(1 for v in result.values() if v == "elders")
                invocations |= set(result)
                killed |= {k for k, v in result.items() if v == "regel"}
                if total == 0:
                    attempt["uitkomst"] = "niet uitgevoerd (compileerfout of geen test gevonden)"
                    attempt["log"] = (proc.stdout + proc.stderr)[-1500:]
                elif at_line == total:
                    attempt["uitkomst"] = f"gedood: {at_line} van {total} invocaties falen op de gemuteerde regel"
                else:
                    attempt["uitkomst"] = (f"{at_line} van {total} invocaties falen op de gemuteerde regel"
                                           + (f", {total - at_line - elsewhere} slagen nog" if total - at_line - elsewhere else "")
                                           + (f", {elsewhere} falen elders" if elsewhere else ""))
                # Bewezen als elke invocatie door minstens één mutant gedood is (bv. een switch per rol: elke
                # case-assertie doodt de invocatie van zijn eigen rol).
                if invocations and killed == invocations:
                    row["gedood"] = True
                    if at_line != total:
                        attempt["uitkomst"] += "; samen met de vorige poging(en) faalt nu elke invocatie"
                    break
            if not args.list and not row.get("gedood"):
                exit_code = 1
            rows.append(row)
            last = row["pogingen"][-1] if row["pogingen"] else {}
            status = "lijst" if args.list else ("GEDOOD" if row.get("gedood") else "NIET BEWEZEN")
            print(f"{status:12} {row['test']}: {last.get('mutatie', 'geen assertie gevonden')} "
                  f"({last.get('bestand', '-')}:{last.get('regel', '-')}) {last.get('uitkomst', '')}", flush=True)
            if not row["pogingen"]:
                exit_code = 1

    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    with open(args.out, "w", encoding="utf-8") as fh:
        json.dump(rows, fh, ensure_ascii=False, indent=2)
    if not args.list:
        killed = sum(1 for r in rows if r.get("gedood"))
        md = [f"## Mutatiecontrole web-tests{' (' + args.package + ')' if args.package else ''}", "",
              f"**{killed} van {len(rows)} tests** falen aantoonbaar als hun verwachte waarde verandert.", "",
              "| Test | Gemuteerde assertie | Mutatie | Uitkomst |", "|---|---|---|---|"]
        for r in rows:
            for a in r["pogingen"]:
                md.append(f"| {r['test']} | `{a['bestand'].split('/')[-1]}:{a['regel']}` | {a['mutatie'].replace('|', '/')} | "
                          f"{'✅ ' if a.get('uitkomst', '').startswith('gedood') or 'samen met' in a.get('uitkomst', '') else '➖ '}{a.get('uitkomst', '')} |")
            if not r["pogingen"]:
                md.append(f"| {r['test']} | - | geen assertie gevonden | ❌ |")
        with open(os.path.splitext(args.out)[0] + ".md", "w", encoding="utf-8") as fh:
            fh.write("\n".join(md) + "\n")
    sys.exit(exit_code)


if __name__ == "__main__":
    main()
