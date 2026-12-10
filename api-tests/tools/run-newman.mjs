// Draait de Postman-collectie met Newman tegen team1 of team2.
// Het wachtwoord komt uit de omgevingsvariabele QACADEMY_PASSWORD, nooit uit een bestand in de repo.
// Gebruik: node tools/run-newman.mjs [team1|team2]
import newman from 'newman';
import { execFileSync } from 'node:child_process';
import { classify } from './classify.mjs';

const team = process.argv[2] || 'team1';
const password = process.env.QACADEMY_PASSWORD;
if (!password) {
  console.error('QACADEMY_PASSWORD ontbreekt. Zet de omgevingsvariabele met het wachtwoord van de testaccounts.');
  process.exit(1);
}

const suffix = team === 'team1' ? '' : `-${team}`;
newman.run({
  collection: 'postman/collections/qacademy-api.postman_collection.json',
  environment: `postman/environments/qacademy-${team}.postman_environment.json`,
  envVar: [{ key: 'password', value: password }],
  reporters: ['cli', 'htmlextra', 'junit', 'json'],
  reporter: {
    htmlextra: { export: `reports/newman-report${suffix}.html` },
    junit: { export: `reports/newman-report${suffix}.xml` },
    json: { export: `reports/newman-report${suffix}.json` },
  },
}, (err, summary) => {
  if (err) { console.error(err); process.exit(1); }
  // Zelfde opschoning als in GitHub Actions: geen wachtwoord of tokens in de rapporten (vereist python3).
  try {
    execFileSync('python3', ['../.github/scripts/redact-secrets.py', 'reports/'], { stdio: 'inherit' });
  } catch {
    console.warn('Let op: rapporten niet opgeschoond (python3 ontbreekt?). Deel ze niet.');
  }
  // Enkel onverwachte fouten (niet gekoppeld aan een bugrapport in known-bugs.json) maken de run rood.
  const { known, unexpected } = classify({ run: summary.run });
  console.log(`Bekende bugs (verwacht rood): ${known.length}. Onverwachte fouten: ${unexpected.length}.`);
  process.exit(unexpected.length ? 1 : 0);
});
