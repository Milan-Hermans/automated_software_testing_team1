# Opdracht 1 - Automated API Testing (PE 1)

Team 1: Milan Hermans, Niek Herrebout. Deadline: maandag 26 oktober 2026, 23:59.

We testen de REST API van QAcademy (server van team 1: https://qacademya.duckdns.org) met Postman. De collectie draait via Newman, lokaal en in GitHub Actions, en maakt een testrapport. Elke test die faalt, is een afwijking van de user stories en heeft een bug report.

## Waar staat wat

| Wat | Waar |
|---|---|
| Opdrachtbeschrijving | [`../docs/opdracht-1/assignment.md`](../docs/opdracht-1/assignment.md) |
| Rubric en user stories van de SUT | [`../docs/opdracht-1/rubrics/`](../docs/opdracht-1/rubrics/) |
| Testplan (20 testcases, waarvan 3 scenario's en 1 performance-test) | [`../docs/opdracht-1/testplan.md`](../docs/opdracht-1/testplan.md) |
| Logboek | [`../docs/opdracht-1/logboek.md`](../docs/opdracht-1/logboek.md) |
| Postman-collectie | [`postman/collections/qacademy-api.postman_collection.json`](postman/collections/qacademy-api.postman_collection.json) |
| Postman-environments | [`postman/environments/`](postman/environments/) |
| Bug reports (API en web) | [`../bug-reports/`](../bug-reports/) |
| Newman-rapporten (lokaal, niet in git) | `reports/` |
| Samenvatting voor GitHub Actions (gefaalde tests, responstijden) | [`tools/newman-summary.mjs`](tools/newman-summary.mjs) |
| GitHub Actions-workflow | [`../.github/workflows/api-tests.yml`](../.github/workflows/api-tests.yml) |

```text
api-tests/
├── README.md                  # Dit bestand
├── package.json               # Newman + htmlextra, npm-scripts
├── package-lock.json
├── postman/
│   ├── collections/           # Postman-collectie
│   └── environments/          # Postman-environments (zonder wachtwoord)
├── tools/
│   ├── run-newman.mjs         # Draait de collectie met het wachtwoord uit QACADEMY_PASSWORD
│   ├── classify.mjs           # Deelt falende assertions in: bekende bug (known-bugs.json) of onverwacht
│   ├── newman-gate.mjs        # Poort van de pipeline: rood enkel bij onverwachte fouten
│   └── newman-summary.mjs     # JSON-rapport naar een samenvatting voor GitHub Actions
└── reports/                   # Newman-rapporten (HTML, JUnit, JSON), genegeerd door git
```

## Tests uitvoeren

### Lokaal met Newman

Vanuit `api-tests/`, met het wachtwoord van de testaccounts in de omgevingsvariabele `QACADEMY_PASSWORD`:

```bash
npm ci               # eenmalig: Newman en de htmlextra-reporter installeren
npm test             # hele collectie tegen de server van team 1
npm run test:team2   # tegen de server van team 2
```

Het HTML-rapport komt in `reports/newman-report.html`, samen met een JUnit- en een JSON-rapport. Dezelfde samenvatting als in GitHub Actions (gefaalde tests en responstijden per endpoint) krijg je met `node tools/newman-summary.mjs reports/newman-report.json`.

### In Postman

1. Importeer de collectie en `qacademy-team1.postman_environment.json`.
2. Kies de environment "QAcademy - team 1" en vul bij `password` het wachtwoord in (current value, wordt niet geëxporteerd).
3. Run de hele collectie. Latere folders gebruiken data uit eerdere folders, dus losse folders runnen werkt niet.

### In GitHub Actions

Actions > **API tests (Newman)** > **Run workflow**. Het testrapport (HTML, JUnit en JSON) staat daarna bij de run onder *Artifacts*, ook als de build rood is. Een samenvatting met de gefaalde tests en de responstijden per endpoint staat in de *Summary* van de run. De pipeline heeft een **poort**: enkel een fout die niet bij een bekend bugrapport hoort, maakt hem rood (zie [`known-bugs.json`](known-bugs.json): per bug de request of assertion). De bekende bugs (BUG-001 t/m BUG-006) staan apart in de Summary, met een link naar het bugrapport. Een nieuwe bug of een fout in onze test is dus altijd zichtbaar als rood. Een nieuwe bug melden we dus in `bug-reports/` en voegen we toe aan `known-bugs.json`.

Met de invoer `suite = smoke` draait enkel een snelle selectie (de folders Setup, Autorisatie, Publieke catalogus en Opruimen), bv. voor een snelle check; `full` draait alles.

De pipeline haalt het wachtwoord uit de repository secret `QACADEMY_PASSWORD` (Settings > Secrets and variables > Actions). Ontbreekt de secret, dan stopt de workflow meteen met een duidelijke foutmelding. Newman schrijft de environment (met het wachtwoord) en de Authorization-headers in zijn rapporten; [`redact-secrets.py`](../.github/scripts/redact-secrets.py) vervangt het wachtwoord en alle tokens door `***` voor de rapporten als artifact bewaard worden. `npm test` doet lokaal hetzelfde (met `python3`).

## Opbouw van de collectie

| Folder | Inhoud |
|---|---|
| 00 Setup - testdata | Reset van de testdata, eigen locatie, instructor en cursussen voor deze run |
| 01 Autorisatie | TC-01: zonder token, met een verkeerde rol |
| 02 Publieke catalogus (US-01 - US-02) | TC-02 tot TC-05: enkel gepubliceerde cursussen, leeftijdsfilter, paginagrootte, detail van een DRAFT-cursus |
| 03 Student - inschrijven en betalen (US-04 - US-07) | TC-06 tot TC-08: inschrijven, eigenaarschap bij betalen, betalen enkel vanuit PENDING_PAYMENT |
| 04 Admin - cursussen (US-09 - US-20) | TC-09 tot TC-12: validatie, publiceren, unpublish met roster, verwijderen |
| 05 Admin - locaties (US-25) | TC-13: een locatie in gebruik of ongebruikt verwijderen |
| 06 Aanwezigheden en examenresultaten (US-26 - US-28) | TC-14 en TC-15: toegewezen en niet-toegewezen instructor, aanwezigheid enkel voor CONFIRMED |
| 07 Admin - accounts (US-33 - US-34) | TC-16: account uit- en weer inschakelen |
| 08 Scenario's | Drie langere flows over meerdere user stories (TC-17 tot TC-19) |
| 99 Opruimen | Eigen data verwijderen of uitschakelen |

Requests die met `Fixture -` beginnen, zijn geen testcases: ze zetten data klaar voor een latere testcase (bv. een betaling of een annulering) en controleren enkel hun statuscode.

Elke testnaam begint met zijn testcasenummer (TC-xx), zodat je vanuit het rapport meteen in het testplan terechtkomt. Heeft een testcase meerdere requests, dan krijgen die een letter (TC-04a, TC-04b, ...). De responstijd-test TC-20 hangt niet aan een folder maar aan de collectie zelf, zie [Performance testen](#performance-testen). Elke run krijgt een eigen `runId` (bv. `t1-mvdjnrav`) in titels, slugs en gebruikersnamen, zodat runs elkaar niet storen. Het token per rol haalt het pre-request-script van de collectie automatisch op.

## Performance testen

De opdracht (opmerking 3) meldt dat één endpoint opvallend trage en wisselende responstijden kan hebben. Daarom meten we naast de functionele tests ook de responstijd van **elke** request. De volledige aanpak staat in [het testplan, 4.5](../docs/opdracht-1/testplan.md#45-performance-niet-functioneel).

| Wat | Hoe |
|---|---|
| Testcase | **TC-20** - elke response komt binnen `maxResponseTimeMs` |
| Waar | Test-script op collectieniveau (collectie > *Scripts* > *Post-response*), dus automatisch op alle 98 requests. Geen aparte requests nodig |
| Grens | `maxResponseTimeMs` in de environment, standaard **2000 ms**. Per server aan te passen zonder de collectie te wijzigen, bv. `--env-var "maxResponseTimeMs=1000"` met Newman |
| Meting | Newman bewaart de responstijd per request in `reports/newman-report.json` (`response.responseTime`) en toont ze in het HTML-rapport |
| Rapport in GitHub Actions | De *Summary* van elke run heeft een tabel **Responstijden**: per endpoint het aantal calls, min, mediaan, gemiddelde en max, en welke requests boven de grens gingen ([`tools/newman-summary.mjs`](tools/newman-summary.mjs)) |
| Bevinding | [BUG-006](../bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md): `POST /api/payments/{id}/checkout` met EXTERNAL duurt 76-2122 ms, de andere endpoints 30-100 ms |

Zo lees je een rode TC-20:

- TC-20 staat los van de functionele assertions. Een trage response maakt een functionele test niet rood, en omgekeerd.
- Een wisselend endpoint is de ene run groen en de andere rood. Een traag endpoint rapporteren we daarom pas na metingen over meerdere runs (lokaal en in GitHub Actions), en de tabel in de Summary toont ook trage requests die net onder de grens bleven.
- Zit enkel de checkout boven de grens, dan is dat BUG-006. Zijn plots alle requests traag, dan is de server of het netwerk het probleem: run opnieuw.

Bewust **buiten scope**: load- en stresstests (veel gelijktijdige gebruikers, bv. met k6 of JMeter). De server en Keycloak zijn gedeeld met team 2, en de opdracht vraagt een observatie van één traag endpoint, geen belastingtest.

## Selectie van de testcases

Het testplan telde eerder 54 testcases. Veel daarvan controleerden dezelfde regel op een andere plek, of een eenvoudige lees- of CRUD-functie met weinig risico. We hebben ze teruggebracht tot **20 testcases**: elke testcase controleert een eigen regel, geen enkele regel wordt twee keer getest, en een regel die al in een scenario zit, krijgt geen aparte testcase. We kozen op risico (geld, toegang en capaciteit eerst) en op de hints in de user stories. Alle testcases die een bug vinden, zijn behouden. De collectie gaat zo van 172 naar 98 requests.

De criteria, wat er verdween en waarom, en de omzetting van de vorige nummers staan in [het testplan, 4.2](../docs/opdracht-1/testplan.md#42-selectie-van-de-testcases). De 14 user stories zonder eigen testcase en de reden staan in [11.2](../docs/opdracht-1/testplan.md#112-bewust-niet-getest).

## Bug reports

Laatste run (26/10/2026, GitHub Actions-run [#12](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/40353737954), tegen team 1): 104 requests (de 98 requests van de collectie en 6 token-aanvragen), 223 assertions, 11 gefaald. Alle fails komen door een bug in de SUT: TC-05 (BUG-005), TC-14b (BUG-001), TC-14c (BUG-002), TC-18 stap 7 (BUG-003) en TC-19 stap 6 en 7, met de vervolgfouten in stap 9 en 10 (BUG-004). Setup, fixtures en opruimen zijn groen. TC-20 bleef in deze run groen: de traagste checkout duurde 1997 ms, net onder de grens. Soms is er dus één fail meer: dat hangt af van TC-20 op de checkout (BUG-006), want dat endpoint gaat soms over de 2000 ms en soms niet.

| Bug | Testcase | User story | Ernst | Samenvatting |
|---|---|---|---|---|
| [BUG-001](../bug-reports/BUG-001-niet-toegewezen-instructor-leest-aanwezigheden.md) | TC-14b | US-26 | Kritiek | Niet-toegewezen instructor kan aanwezigheden lezen (200 in plaats van 403) |
| [BUG-002](../bug-reports/BUG-002-niet-toegewezen-instructor-registreert-examenresultaat.md) | TC-14c | US-28 | Kritiek | Niet-toegewezen instructor kan een examenresultaat registreren (201 in plaats van 403) |
| [BUG-003](../bug-reports/BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md) | TC-18 | US-04 | Hoog | Volle HARD_CAP-cursus zet een student op de wachtlijst in plaats van 409 |
| [BUG-004](../bug-reports/BUG-004-waitlist-cursus-weigert-in-plaats-van-wachtlijst.md) | TC-19 | US-04, US-06 | Hoog | Volle WAITLIST-cursus geeft 409 in plaats van WAITLISTED |
| [BUG-005](../bug-reports/BUG-005-draft-cursus-niet-opvraagbaar-via-publiek-detail.md) | TC-05 | US-02 | Midden | Publiek detail geeft 404 voor een bestaande DRAFT-cursus |
| [BUG-006](../bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md) | TC-20 | US-07 | Midden | Performance: checkout met EXTERNAL is traag en wisselend (tot 2122 ms) |

Vervolgfouten (een test die faalt omdat een eerdere stap al faalde) krijgen geen eigen report, maar staan vermeld in het report van de oorzaak. BUG-006 is een niet-functionele bevinding: TC-20 is voor de checkout afwisselend groen en rood, en de metingen over meerdere runs tonen dat dit endpoint duidelijk afwijkt (zie [Performance testen](#performance-testen)).

De screenshots in de bug reports komen uit de run van 18/10 en tonen nog de oude testnamen. Elk report vermeldt het oude en het nieuwe nummer.

Nieuwe bug reports volgen [`bug-reports/BUG-template.md`](../bug-reports/BUG-template.md) en heten `BUG-xxx-korte-omschrijving.md`. Screenshots komen in `bug-reports/images/` als `BUG-xxx-*.png` en worden gelinkt in het report.

## Collectie of environment opnieuw exporteren uit Postman

Controleer daarna altijd:

- `password` in de environment is leeg (type *secret*). Het wachtwoord hoort nooit in een geëxporteerd bestand.
- Er staan geen tokens in de environment (bv. `adminToken`). De tokens horen in de collection-variabelen. Een environment-variabele met dezelfde naam wint en geeft dan overal 401.
- `npm test` geeft nog steeds enkel de rode tests waarvoor een bug report bestaat.
