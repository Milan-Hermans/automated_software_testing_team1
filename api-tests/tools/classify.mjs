// Deelt de falende assertions van een Newman JSON-rapport in:
//  - bekende bugs: gevonden in known-bugs.json, dus een gemelde fout van de app (bug-reports/);
//  - onverwacht: niet gekoppeld aan een bugrapport, dus een fout in onze testcode of een nieuwe bug.
// Een rode pipeline betekent enkel "onverwacht"; bekende bugs staan wel in de samenvatting.
import fs from 'node:fs';

const KNOWN = JSON.parse(fs.readFileSync(new URL('../known-bugs.json', import.meta.url), 'utf8'));
const BUG_DIR = new URL('../../bug-reports/', import.meta.url);

/** Link naar het bugrapport op GitHub (of enkel de id als de omgeving ontbreekt). */
export function bugLink(id) {
  const file = fs.existsSync(BUG_DIR) ? fs.readdirSync(BUG_DIR).find((f) => f.startsWith(`${id}-`)) : undefined;
  const repo = process.env.GITHUB_REPOSITORY;
  if (!file || !repo) return id;
  const server = process.env.GITHUB_SERVER_URL || 'https://github.com';
  return `[${id}](${server}/${repo}/blob/main/bug-reports/${file})`;
}

export function classify(report) {
  const seen = new Set();
  const known = [];
  const unexpected = [];
  for (const ex of report.run.executions) {
    for (const a of ex.assertions || []) {
      const key = `${ex.item.id}|${a.assertion}`;
      if (seen.has(key) || !a.error) continue;
      seen.add(key);
      const row = { request: ex.item.name, test: a.assertion, error: a.error.message };
      const hit = KNOWN.find((k) => (!k.request || row.request.startsWith(k.request)) && (!k.assertion || row.test.startsWith(k.assertion)));
      if (hit) known.push({ ...row, bug: hit.bug });
      else unexpected.push(row);
    }
  }
  const stillBroken = new Set(known.map((r) => r.bug));
  const maybeFixed = [...new Set(KNOWN.map((k) => k.bug))].filter((b) => !stillBroken.has(b));
  return { known, unexpected, maybeFixed };
}
