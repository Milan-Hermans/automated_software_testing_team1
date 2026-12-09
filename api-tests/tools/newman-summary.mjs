// Zet een Newman JSON-rapport om naar Markdown voor de samenvatting van een GitHub Actions-run.
// Gebruik: node tools/newman-summary.mjs reports/<rapport>.json "Titel" >> "$GITHUB_STEP_SUMMARY"
import fs from 'node:fs';
import { classify, bugLink } from './classify.mjs';

const [file, title = 'Newman'] = process.argv.slice(2);
if (!file || !fs.existsSync(file)) {
  console.log(`## ${title}\n\nGeen rapport gevonden (${file}). Is de Newman-stap wel uitgevoerd?\n`);
  process.exit(0);
}

const report = JSON.parse(fs.readFileSync(file, 'utf8'));
const { run } = report;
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

const { known, unexpected, maybeFixed } = classify(report);
const out = [
  `## ${title}`,
  '',
  `**${requests.total} requests - ${assertions.total} assertions - ${assertions.failed} gefaald** (${known.length} door bekende bugs, ${unexpected.length} onverwacht)`,
  '',
];

if (unexpected.length) {
  out.push('### Onverwachte fouten (pipeline rood: fout in onze test of een nieuwe bug)', '');
  out.push('| Request | Test | Detail |', '|---|---|---|');
  unexpected.forEach((r) => out.push(`| ${esc(r.request)} | ${esc(r.test)} | ${esc(r.error)} |`));
  out.push('');
} else {
  out.push('Geen onverwachte fouten: de pipeline is groen.', '');
}
if (known.length) {
  out.push('### Bekende bugs (verwacht rood, de app is fout)', '');
  out.push('| Bugrapport | Request | Test | Verwacht / werkelijk |', '|---|---|---|---|');
  known.forEach((r) => out.push(`| ${bugLink(r.bug)} | ${esc(r.request)} | ${esc(r.test)} | ${esc(r.error)} |`));
  out.push('');
}
if (maybeFixed.length) {
  out.push(`Geen fout gezien voor ${maybeFixed.map(bugLink).join(', ')}: mogelijk opgelost (of niet in deze run uitgevoerd).`, '');
}

// Responstijden (TC-20, performance): per endpoint min/mediaan/gemiddelde/max, zodat een traag
// endpoint opvalt ook als het in deze run net onder de grens bleef.
const limitVar = (report.environment?.values || []).find((v) => v.key === 'maxResponseTimeMs');
const limit = Number(limitVar?.value || 2000);
const timed = new Map();
for (const ex of run.executions) {
  if (!ex.response || timed.has(ex.item.id)) continue;
  const req = ex.item.request;
  // Het pad zoals in de collectie, met {{variabelen}} als {id}: zo vallen alle calls naar
  // hetzelfde endpoint samen. Requests naar Keycloak (tokenUrl) hebben geen pad.
  const segments = typeof req.url === 'string' ? req.url.split('?')[0].split('/').slice(1) : req.url.path || [];
  const path = segments.length ? '/' + segments.join('/').replace(/\{\{\w+\}\}/g, '{id}') : '(Keycloak token)';
  timed.set(ex.item.id, { endpoint: `${req.method} ${path}`, request: ex.item.name, ms: ex.response.responseTime });
}
const byEndpoint = new Map();
for (const t of timed.values()) {
  if (!byEndpoint.has(t.endpoint)) byEndpoint.set(t.endpoint, []);
  byEndpoint.get(t.endpoint).push(t.ms);
}
const stats = [...byEndpoint].map(([endpoint, ms]) => {
  ms.sort((a, b) => a - b);
  const mid = Math.floor(ms.length / 2);
  const median = ms.length % 2 ? ms[mid] : Math.round((ms[mid - 1] + ms[mid]) / 2);
  const avg = Math.round(ms.reduce((s, x) => s + x, 0) / ms.length);
  return { endpoint, n: ms.length, min: ms[0], median, avg, max: ms[ms.length - 1] };
}).sort((a, b) => b.max - a.max);
const over = [...timed.values()].filter((t) => t.ms >= limit);

out.push('', `### Responstijden (grens ${limit} ms)`, '');
out.push(over.length
  ? `${over.length} request(s) boven de grens: ${over.map((t) => `${esc(t.request)} (${t.ms} ms)`).join(', ')}.`
  : 'Alle requests bleven onder de grens.');
out.push('', '| Endpoint | Aantal | Min | Mediaan | Gemiddelde | Max |', '|---|---|---|---|---|---|');
stats.slice(0, 10).forEach((s) => out.push(`| \`${esc(s.endpoint)}\` | ${s.n} | ${s.min} ms | ${s.median} ms | ${s.avg} ms | ${s.max} ms |`));
out.push('', '_De 10 endpoints met de hoogste maximale responstijd in deze run._');

out.push('', '<details><summary>Alle tests</summary>', '', '| Request | Test | Resultaat |', '|---|---|---|');
rows.forEach((r) => out.push(`| ${esc(r.request)} | ${esc(r.test)} | ${r.error ? 'FAIL' : 'ok'} |`));
out.push('', '</details>', '');

console.log(out.join('\n'));
