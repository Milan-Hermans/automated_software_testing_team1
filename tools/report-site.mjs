// Werkt de GitHub Pages-site met testrapporten bij (branch gh-pages).
// Schrijft runs/<run-map>/meta.json voor de nieuwe run en bouwt index.html opnieuw op met alle runs.
// Het HTML-rapport zelf kopieert de workflow vooraf naar runs/<run-map>/index.html.
// Gebruik: node tools/report-site.mjs <site-map> <run-map> <newman-report.json> <omgeving> <run-url> <run-nummer>
import fs from 'node:fs';
import path from 'node:path';

const [siteDir, runDir, reportFile, environment, runUrl, runNumber] = process.argv.slice(2);
if (!siteDir || !runDir || !reportFile) {
  console.error('Gebruik: node tools/report-site.mjs <site-map> <run-map> <newman-report.json> <omgeving> <run-url> <run-nummer>');
  process.exit(1);
}

const runsDir = path.join(siteDir, 'runs');
const { run } = JSON.parse(fs.readFileSync(reportFile, 'utf8'));
const meta = {
  runDir,
  runNumber: Number(runNumber) || null,
  environment,
  runUrl,
  started: new Date(run.timings?.started || Date.now()).toISOString(),
  requests: run.stats.requests.total,
  assertions: run.stats.assertions.total,
  failed: run.stats.assertions.failed,
};
fs.mkdirSync(path.join(runsDir, runDir), { recursive: true });
fs.writeFileSync(path.join(runsDir, runDir, 'meta.json'), JSON.stringify(meta, null, 2));

const runs = fs
  .readdirSync(runsDir)
  .map((d) => path.join(runsDir, d, 'meta.json'))
  .filter((f) => fs.existsSync(f))
  .map((f) => JSON.parse(fs.readFileSync(f, 'utf8')))
  .sort((a, b) => b.started.localeCompare(a.started));

const esc = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);
const fmtDate = (iso) =>
  new Date(iso).toLocaleString('nl-BE', { timeZone: 'Europe/Brussels', dateStyle: 'short', timeStyle: 'short' });

const rows = runs
  .map((r) => {
    const ok = r.failed === 0;
    return `      <tr>
        <td>#${esc(r.runNumber ?? r.runDir)}</td>
        <td>${esc(r.environment)}</td>
        <td>${esc(fmtDate(r.started))}</td>
        <td><span class="badge ${ok ? 'ok' : 'fail'}">${ok ? 'geslaagd' : `${esc(r.failed)} gefaald`}</span></td>
        <td>${esc(r.requests)} requests, ${esc(r.assertions)} assertions</td>
        <td><a href="runs/${encodeURIComponent(r.runDir)}/">Rapport bekijken</a></td>
        <td><a href="${esc(r.runUrl)}">Actions-run</a></td>
      </tr>`;
  })
  .join('\n');

fs.writeFileSync(
  path.join(siteDir, 'index.html'),
  `<!doctype html>
<html lang="nl">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Testrapporten - QAcademy API</title>
  <style>
    body { font-family: system-ui, sans-serif; margin: 2rem auto; max-width: 70rem; padding: 0 1rem; color: #1f2328; }
    table { border-collapse: collapse; width: 100%; }
    th, td { text-align: left; padding: .5rem .75rem; border-bottom: 1px solid #d0d7de; }
    th { background: #f6f8fa; }
    .badge { padding: .15rem .5rem; border-radius: 1rem; font-size: .85rem; font-weight: 600; }
    .ok { background: #dafbe1; color: #116329; }
    .fail { background: #ffebe9; color: #a40e26; }
  </style>
</head>
<body>
  <h1>Testrapporten - QAcademy API</h1>
  <p>Alle Newman-runs uit GitHub Actions, nieuwste eerst. Headers en request/response-bodies zijn
  weggelaten uit de publieke rapporten; de volledige data staat in het artifact van de Actions-run.</p>
  <table>
    <thead>
      <tr><th>Run</th><th>Omgeving</th><th>Datum</th><th>Resultaat</th><th>Omvang</th><th>Rapport</th><th>Pipeline</th></tr>
    </thead>
    <tbody>
${rows}
    </tbody>
  </table>
</body>
</html>
`,
);

// Zonder .nojekyll negeert GitHub Pages bestanden en mappen die met _ beginnen.
fs.writeFileSync(path.join(siteDir, '.nojekyll'), '');
console.log(`Site bijgewerkt: ${runs.length} run(s) in ${siteDir}/index.html`);
