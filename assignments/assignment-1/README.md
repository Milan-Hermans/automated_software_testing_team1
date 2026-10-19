# Opdracht 1 - Automated API Testing (PE 1)

Team 1: Milan Hermans, Niek Herrebout. Deadline: maandag 26 oktober 2026, 23:59.

We testen de REST API van QAcademy (server van team 1: https://qacademya.duckdns.org) met Postman. De collectie draait via Newman, lokaal en in GitHub Actions, en maakt een testrapport. Elke test die faalt, is een afwijking van de user stories en heeft een bug report.

## Waar staat wat

| Wat | Waar |
|---|---|
| Opdrachtbeschrijving | [`assignment.md`](assignment.md) |
| Rubric en user stories van de SUT | [`rubrics/rubric-api-testing.md`](rubrics/rubric-api-testing.md), [`rubrics/user-stories-sut.md`](rubrics/user-stories-sut.md) |
| Testplan (51 testcases, waarvan 4 scenario's; alle 34 endpoints gedekt) | [`docs/test-plan/testplan.md`](docs/test-plan/testplan.md) |
| Logboek | [`docs/logboek.md`](docs/logboek.md) |
| Postman-collectie | [`postman/collections/qacademy-api.postman_collection.json`](postman/collections/qacademy-api.postman_collection.json) |
| Postman-environment team 1 | [`postman/environments/qacademy-team1.postman_environment.json`](postman/environments/qacademy-team1.postman_environment.json) |
| Bug reports | [`bug-reports/`](bug-reports/), screenshots in [`bug-reports/images/`](bug-reports/images/) |
| Template voor bug reports | [`bug-reports/BUG-template.md`](bug-reports/BUG-template.md) |
| Newman-rapporten (lokaal, niet in git) | `reports/` |
| GitHub Actions-workflow | [`../../.github/workflows/assignment-1-api-tests.yml`](../../.github/workflows/assignment-1-api-tests.yml) |

```text
assignment-1/
├── README.md                  # Dit bestand
├── assignment.md              # Opdrachtbeschrijving
├── rubrics/                   # Rubric en user stories van de SUT
├── docs/
│   ├── logboek.md             # Wie deed wat en wanneer
│   └── test-plan/testplan.md  # Testplan met alle testcases
├── postman/
│   ├── collections/           # Postman-collectie
│   ├── environments/          # Postman-environments
│   └── data/                  # Voorzien voor data-driven runs (nu leeg)
├── bug-reports/               # Eén bestand per bug + template
│   └── images/                # Screenshots bij de bug reports
└── reports/                   # Newman-rapporten (HTML, JUnit, JSON), genegeerd door git
```

## Tests uitvoeren

### Lokaal met Newman

Vanuit de root van de repository:

```bash
npm ci            # eenmalig: Newman en de htmlextra-reporter installeren
npm run test:a1   # hele collectie tegen de server van team 1
```

Het wachtwoord van de testaccounts staat al in de environment, je hoeft niets mee te geven. Het HTML-rapport komt in `reports/newman-report.html`, samen met een JUnit- en een JSON-rapport.

### In Postman

1. Importeer de collectie en `qacademy-team1.postman_environment.json`.
2. Kies de environment "QAcademy - team 1".
3. Run de hele collectie. Latere folders gebruiken data uit eerdere folders, dus losse folders runnen werkt niet.

### In GitHub Actions

Actions > **Assignment 1 - API tests (Newman)** > **Run workflow**. Het testrapport (HTML, JUnit en JSON) staat daarna bij de run onder *Artifacts*, ook als de build rood is. Een samenvatting met de gefaalde tests staat in de *Summary* van de run. Een rode build is hier normaal: de tests vangen bugs in de SUT op.

De pipeline haalt het wachtwoord enkel uit de repository secret `QACADEMY_PASSWORD` (Settings > Secrets and variables > Actions), niet uit de environment-file. Ontbreekt de secret, dan stopt de workflow meteen met een duidelijke foutmelding. De environment-file met het wachtwoord staat in git voor wie lokaal of in Postman test.

## Opbouw van de collectie

| Folder | Inhoud |
|---|---|
| 00 Setup - testdata | Reset van de testdata, eigen locatie, instructor, student en cursussen voor deze run |
| 01 Autorisatie | Zonder token, met een verkeerde rol |
| 02 Publieke catalogus (US-01 - US-03) | Zoeken, filteren, sorteren, pagineren, detail en modules |
| 03 Student - inschrijven en betalen (US-04 - US-07) | Inschrijven, annuleren, betalen |
| 04 Admin - cursussen en modules (US-09 - US-20) | Aanmaken, bijwerken, publiceren, annuleren, verwijderen, modules, roster |
| 05 Admin - locaties (US-21 - US-25) | Locaties lezen, bijwerken, valideren en verwijderen (aanmaken gebeurt in de setup) |
| 06 Aanwezigheden en examenresultaten (US-26 - US-28, US-08) | Admin, toegewezen en niet-toegewezen instructor |
| 07 Admin - accounts (US-29 - US-34) | Accounts aanmaken, bijwerken, in- en uitschakelen |
| 08 Scenario's | Vier langere flows over meerdere user stories (TC-47 tot TC-50) |
| 99 Opruimen | Eigen data verwijderen of uitschakelen |

Elke testnaam begint met zijn testcasenummer (TC-xx), zodat je vanuit het rapport meteen in het testplan terechtkomt. Elke run krijgt een eigen `runId` (bv. `t1-mvdjnrav`) in titels, slugs en gebruikersnamen, zodat runs elkaar niet storen. Het token per rol haalt het pre-request-script van de collectie automatisch op.

## Bug reports

Laatste run (19/10/2026, testplan v1.1): 163 requests, 388 assertions, 14 gefaald. Alle fails komen door een bug in de SUT. Soms faalt er een 15e: TC-51 op de checkout (BUG-006). Dat endpoint gaat soms over de 2000 ms en soms niet.

| Bug | Testcase | User story | Ernst | Samenvatting |
|---|---|---|---|---|
| [BUG-001](bug-reports/BUG-001-niet-toegewezen-instructor-leest-aanwezigheden.md) | TC-38 | US-26 | Kritiek | Niet-toegewezen instructor kan aanwezigheden lezen (200 in plaats van 403) |
| [BUG-002](bug-reports/BUG-002-niet-toegewezen-instructor-registreert-examenresultaat.md) | TC-41 | US-28 | Kritiek | Niet-toegewezen instructor kan een examenresultaat registreren (201 in plaats van 403) |
| [BUG-003](bug-reports/BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md) | TC-48 | US-04 | Hoog | Volle HARD_CAP-cursus zet een student op de wachtlijst in plaats van 409 |
| [BUG-004](bug-reports/BUG-004-waitlist-cursus-weigert-in-plaats-van-wachtlijst.md) | TC-49, TC-50 | US-04, US-06 | Hoog | Volle WAITLIST-cursus geeft 409 in plaats van WAITLISTED |
| [BUG-005](bug-reports/BUG-005-draft-cursus-niet-opvraagbaar-via-publiek-detail.md) | TC-09 | US-02 | Midden | Publiek detail geeft 404 voor een bestaande DRAFT-cursus |
| [BUG-006](bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md) | TC-51 | US-07 | Midden | Performance: checkout met EXTERNAL is traag en wisselend (tot 2122 ms) |

Vervolgfouten (een test die faalt omdat een eerdere stap al faalde) krijgen geen eigen report, maar staan vermeld in het report van de oorzaak. BUG-006 is een niet-functionele bevinding: TC-51 is voor de checkout afwisselend groen en rood, en de metingen over meerdere runs tonen dat dit endpoint duidelijk afwijkt.

Nieuwe bug reports volgen [`bug-reports/BUG-template.md`](bug-reports/BUG-template.md) en heten `BUG-xxx-korte-omschrijving.md`. Screenshots komen in `bug-reports/images/` als `BUG-xxx-*.png` en worden gelinkt in het report.

## Collectie of environment opnieuw exporteren uit Postman

Controleer daarna altijd:

- `password` in de environment heeft type *default* en de waarde staat bij *initial value*. Een variabele van type *secret* exporteert Postman nooit, dan is het wachtwoord leeg na het exporteren.
- Er staan geen tokens in de environment (bv. `adminToken`). De tokens horen in de collection-variabelen. Een environment-variabele met dezelfde naam wint en geeft dan overal 401.
- `npm run test:a1` geeft nog steeds enkel de rode tests waarvoor een bug report bestaat.
