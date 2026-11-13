// Draait de Postman-collectie met Newman tegen team1 of team2.
// Het wachtwoord komt uit de omgevingsvariabele QACADEMY_PASSWORD, nooit uit een bestand in de repo.
// Gebruik: node tools/run-newman.mjs [team1|team2]
import newman from 'newman';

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
  process.exit(summary.run.failures.length ? 1 : 0);
});
