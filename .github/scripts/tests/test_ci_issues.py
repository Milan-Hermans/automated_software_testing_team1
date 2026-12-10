"""Tests voor ci-issues.py en testresults.py, tegen een nagebootste GitHub-API (geen echte issues).

Uitvoeren: python3 -m unittest discover -s .github/scripts/tests -v
"""
import json
import os
import shutil
import subprocess
import sys
import tempfile
import threading
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

SCRIPTS = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, SCRIPTS)
import testresults  # noqa: E402


class FakeGitHub:
    """Genoeg van de REST-API voor ci-issues.py: issues lijsten, maken, wijzigen, reacties en labels."""

    def __init__(self):
        self.issues, self.comments, self.labels = {}, [], set()
        fake = self

        class Handler(BaseHTTPRequestHandler):
            def log_message(self, *args):
                pass

            def _send(self, code, body):
                raw = json.dumps(body).encode()
                self.send_response(code)
                self.send_header("Content-Type", "application/json")
                self.send_header("Content-Length", str(len(raw)))
                self.end_headers()
                self.wfile.write(raw)

            def _body(self):
                return json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))) or b"{}")

            def do_GET(self):
                url = urlparse(self.path)
                q = parse_qs(url.query)
                label = q.get("labels", [None])[0]
                page, per_page = int(q.get("page", ["1"])[0]), int(q.get("per_page", ["30"])[0])
                items = [i for i in fake.issues.values() if not label or label in i["labels"]]
                items = sorted(items, key=lambda i: -i["number"])[(page - 1) * per_page:page * per_page]
                self._send(200, [{**i, "labels": [{"name": n} for n in i["labels"]]} for i in items])

            def do_POST(self):
                path, body = urlparse(self.path).path, self._body()
                if path.endswith("/labels"):
                    if body["name"] in fake.labels:
                        return self._send(422, {"message": "already_exists"})
                    fake.labels.add(body["name"])
                    return self._send(201, body)
                if path.endswith("/comments"):
                    number = int(path.split("/")[-2])
                    fake.comments.append((number, body["body"]))
                    return self._send(201, {})
                number = len(fake.issues) + 1
                fake.issues[number] = {"number": number, "title": body["title"], "body": body["body"],
                                       "labels": body["labels"], "state": "open", "state_reason": None}
                self._send(201, fake.issues[number])

            def do_PATCH(self):
                number = int(urlparse(self.path).path.split("/")[-1])
                fake.issues[number].update(self._body())
                if fake.issues[number]["state"] == "open":
                    fake.issues[number]["state_reason"] = None
                self._send(200, fake.issues[number])

        self.server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        threading.Thread(target=self.server.serve_forever, daemon=True).start()
        self.url = f"http://127.0.0.1:{self.server.server_port}"

    def open_issues(self):
        return sorted(i["title"] for i in self.issues.values() if i["state"] == "open")


def write_web_run(root, browser, outcomes):
    """Nagebootste artifact van een web-shard: {testnaam: 'passed' | 'failed' | 'flaky'}."""
    directory = os.path.join(root, f"stable-tests-{browser}-shard", "surefire-reports")
    os.makedirs(directory, exist_ok=True)
    cases = []
    for name, outcome in outcomes.items():
        inner = {"failed": '<failure message="expected 3 but was 2"/>',
                 "flaky": '<flakyFailure message="timeout"/>'}.get(outcome, "")
        cases.append(f'<testcase name="{name}(Page)" classname="be.pxl.qacademy.tests.catalog.CatalogTest" time="1.0">{inner}</testcase>')
    with open(os.path.join(directory, "TEST-be.pxl.qacademy.tests.catalog.CatalogTest.xml"), "w") as fh:
        fh.write(f'<testsuite name="CatalogTest" tests="{len(cases)}">{"".join(cases)}</testsuite>')


class CiIssuesTest(unittest.TestCase):
    def setUp(self):
        self.gh = FakeGitHub()
        self.tmp = tempfile.mkdtemp()
        self.run_no = 100

    def tearDown(self):
        self.gh.server.shutdown()
        self.gh.server.server_close()
        shutil.rmtree(self.tmp)

    def run_sync(self, outcomes, job_result="", attempt="1", same_run=False, browser="chromium", threshold=5):
        if not same_run:
            self.run_no += 1
        root = os.path.join(self.tmp, f"run{self.run_no}-{attempt}-{browser}")
        if outcomes is not None:
            write_web_run(root, browser, outcomes)
        else:
            os.makedirs(root, exist_ok=True)
        env = {**os.environ, "GITHUB_API_URL": self.gh.url, "GITHUB_REPOSITORY": "team/repo", "GITHUB_TOKEN": "x",
               "GITHUB_RUN_ID": str(self.run_no), "GITHUB_RUN_ATTEMPT": attempt, "GITHUB_SHA": "abcdef1234"}
        env.pop("GITHUB_STEP_SUMMARY", None)
        out = subprocess.run([sys.executable, os.path.join(SCRIPTS, "ci-issues.py"), root, "--level", "web",
                              "--job-result", job_result, "--threshold", str(threshold)],
                             env=env, capture_output=True, text=True, check=True)
        return out.stdout

    def test_one_issue_per_failing_test_and_no_duplicates_over_runs(self):
        self.run_sync({"a": "failed", "b": "failed", "c": "passed"})
        self.assertEqual(2, len(self.gh.issues))
        self.assertEqual({"ci-fout", "web"}, self.gh.labels)
        self.run_sync({"a": "failed", "b": "failed", "c": "passed"})
        self.run_sync({"a": "failed", "b": "failed", "c": "passed"})
        self.assertEqual(2, len(self.gh.issues), "zelfde fout in volgende runs mag geen nieuw issue geven")
        body = self.gh.issues[1]["body"]
        self.assertIn("| Aantal runs met deze fout | 3 |", body)
        self.assertIn("expected 3 but was 2", body)
        self.assertIn("mvn test -Dtest='CatalogTest#a'", body)
        self.assertEqual([], self.gh.comments, "bijwerken gebeurt stil, zonder reactie per run")

    def test_rerun_of_the_same_run_counts_once(self):
        self.run_sync({"a": "failed"})
        self.run_sync({"a": "failed"}, same_run=True)
        self.assertIn("| Aantal runs met deze fout | 1 |", self.gh.issues[1]["body"])
        self.run_sync({"a": "failed"}, attempt="2", same_run=True)
        self.assertIn("| Aantal runs met deze fout | 2 |", self.gh.issues[1]["body"], "een nieuwe poging is een nieuwe run")

    def test_closes_when_test_passes_and_reopens_when_it_fails_again(self):
        self.run_sync({"a": "failed"})
        self.run_sync({"a": "passed"})
        self.assertEqual("closed", self.gh.issues[1]["state"])
        self.assertIn("slaagt opnieuw", self.gh.comments[-1][1])
        self.run_sync({"a": "failed"})
        self.assertEqual(1, len(self.gh.issues), "heropenen, geen nieuw issue")
        self.assertEqual("open", self.gh.issues[1]["state"])
        self.assertIn("Faalt opnieuw", self.gh.comments[-1][1])

    def test_flaky_pass_does_not_close(self):
        self.run_sync({"a": "failed"})
        self.run_sync({"a": "flaky"})
        self.assertEqual("open", self.gh.issues[1]["state"])

    def test_not_planned_stays_closed(self):
        self.run_sync({"a": "failed"})
        self.gh.issues[1].update(state="closed", state_reason="not_planned")
        self.run_sync({"a": "failed"})
        self.assertEqual("closed", self.gh.issues[1]["state"])
        self.assertEqual(1, len(self.gh.issues))

    def test_mass_failure_gives_one_issue_and_closes_when_recovered(self):
        self.run_sync({"a": "failed"})
        self.run_sync({n: "failed" for n in "abcdefgh"})
        titles = [i["title"] for i in self.gh.issues.values()]
        self.assertEqual(2, len(titles), "één issue voor a (bestond al) en één verzamel-issue")
        self.assertTrue(any("8 tests falen tegelijk" in t for t in titles))
        self.run_sync({n: "passed" for n in "abcdefgh"})
        self.assertEqual([], self.gh.open_issues())

    def test_browsers_are_separate(self):
        self.run_sync({"a": "failed"}, browser="webkit")
        self.run_sync({"a": "passed"}, browser="chromium")
        self.assertEqual(["[CI web/webkit] CatalogTest / a(Page)"], self.gh.open_issues(),
                         "slagen op chromium sluit de webkit-fout niet")

    def test_pipeline_failure_without_results(self):
        self.run_sync(None, job_result="failure")
        self.run_sync(None, job_result="failure")
        self.assertEqual(["[CI web] De pipeline faalt zonder falende test"], self.gh.open_issues())
        self.run_sync({"a": "passed"}, job_result="success")
        self.assertEqual([], self.gh.open_issues())

    def test_known_bug_failures_never_create_issues(self):
        root = os.path.join(self.tmp, "known")
        directory = os.path.join(root, "known-bug-tests-chromium", "surefire-reports")
        os.makedirs(directory)
        with open(os.path.join(testresults.REPO_ROOT, "web-tests", "known-bugs.json"), encoding="utf-8") as fh:
            known = json.load(fh)
        method = known[0]["match"][0]
        with open(os.path.join(directory, "TEST-x.xml"), "w") as fh:
            fh.write(f'<testsuite><testcase name="{method}(Page)" classname="x.CapacityTest"><failure message="bug"/></testcase></testsuite>')
        results = testresults.collect(root)
        self.assertEqual(known[0]["bug"], results[0].bug)
        self.assertFalse(results[0].unexpected)


if __name__ == "__main__":
    unittest.main()
