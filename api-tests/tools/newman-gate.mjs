// Poort van de API-pipeline: exit 1 enkel bij fouten die niet bij een bekend bugrapport horen.
// Gebruik: node tools/newman-gate.mjs reports/newman-report.json
import fs from 'node:fs';
import { classify } from './classify.mjs';

const file = process.argv[2];
if (!file || !fs.existsSync(file)) {
  console.error(`Geen Newman-rapport gevonden (${file}).`);
  process.exit(1);
}
const { known, unexpected } = classify(JSON.parse(fs.readFileSync(file, 'utf8')));
console.log(`Bekende bugs (verwacht rood): ${known.length} assertions. Onverwachte fouten: ${unexpected.length}.`);
unexpected.forEach((r) => console.error(`ONVERWACHT: ${r.request} / ${r.test}: ${r.error}`));
process.exit(unexpected.length ? 1 : 0);
