// Zet een Newman JSON-rapport om naar Markdown voor de samenvatting van een GitHub Actions-run.
// Gebruik: node tools/newman-summary.mjs reports/<rapport>.json "Titel" >> "$GITHUB_STEP_SUMMARY"
import fs from 'node:fs';

const [file, title = 'Newman'] = process.argv.slice(2);
if (!file || !fs.existsSync(file)) {
  console.log(`## ${title}\n\nGeen rapport gevonden (${file}). Is de Newman-stap wel uitgevoerd?\n`);
  process.exit(0);
}

const { run } = JSON.parse(fs.readFileSync(file, 'utf8'));
const { requests, assertions } = run.stats;
const esc = (s) => String(s).replace(/\|/g, '\\|').replace(/\s+/g, ' ').trim();

// Eén rij per (request, assertion). Een pm.sendRequest in een script kan dezelfde request
// twee keer in run.executions doen verschijnen, vandaar de deduplicatie.
const seen = new Set();
const rows = [];
for (const ex of run.executions) {
  for (const a of ex.assertions || []) {
    const key = `${ex.item.id}|${a.assertion}`;
    if (seen.has(key)) continue;
    seen.add(key);
    rows.push({ request: ex.item.name, test: a.assertion, error: a.error && a.error.message });
  }
}

const failed = rows.filter((r) => r.error);
const out = [
  `## ${title}`,
  '',
  `**${requests.total} requests - ${assertions.total} assertions - ${assertions.failed} gefaald**`,
  '',
];

if (failed.length) {
  out.push('Gefaalde tests (= gevonden bugs of afwijkingen van de acceptatiecriteria):', '');
  out.push('| Request | Test | Detail |', '|---|---|---|');
  failed.forEach((r) => out.push(`| ${esc(r.request)} | ${esc(r.test)} | ${esc(r.error)} |`));
} else {
  out.push('Alle tests geslaagd.');
}

out.push('', '<details><summary>Alle tests</summary>', '', '| Request | Test | Resultaat |', '|---|---|---|');
rows.forEach((r) => out.push(`| ${esc(r.request)} | ${esc(r.test)} | ${r.error ? 'FAIL' : 'ok'} |`));
out.push('', '</details>', '');

console.log(out.join('\n'));
