# QAcademy test automation (team 1)

[![API tests](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/api-tests.yml/badge.svg)](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/api-tests.yml)
[![Web tests](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/web-tests.yml/badge.svg)](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/web-tests.yml)
[![Mobile tests](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/mobile-tests.yml/badge.svg)](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/mobile-tests.yml)

Test automation suite (TAS) van team 1 (Milan Hermans, Niek Herrebout) voor het vak Automated Software Testing (PXL, 43SWM3230). We testen QAcademy, een opleidingsplatform: Angular-frontend, Spring Boot REST API, PostgreSQL en Keycloak.

| Onderdeel | Team 1 |
|---|---|
| Frontend | https://qacademya.duckdns.org |
| API | https://qacademya.duckdns.org/api |
| Swagger | https://qacademya.duckdns.org/swagger-ui.html |
| Keycloak | https://qacademy-auth.duckdns.org |

## Mappenstructuur

```text
.
├── README.md                     # dit bestand
├── .github/workflows/
│   ├── api-tests.yml             # PE 1: Postman-collectie via Newman
│   ├── web-tests.yml             # PE 2: Playwright-tests (stabiel + bekende bugs)
│   ├── mobile-tests.yml          # PE 3: Appium + Cucumber op een Android-emulator
│   └── full-suite.yml            # PE 4: roept de drie pipelines na elkaar aan, met één overzicht
├── api-tests/                    # PE 1: Node-project (package.json), eigen README
│   ├── postman/                  # collectie en environments (zonder wachtwoord)
│   ├── tools/                    # run-newman.mjs, newman-summary.mjs
│   └── reports/                  # Newman-rapporten (niet in git)
├── web-tests/                    # PE 2: Maven-project (pom.xml), Playwright, eigen README
│   └── src/test/java/be/pxl/qacademy/
│       ├── config/ api/ factories/ fixtures/ pages/ pdf/
│       └── tests/                # catalog/ auth/ admin/ student/ instructor/ e2e/
├── mobile-tests/                 # PE 3: Maven-project, Appium + Cucumber, eigen README
│   ├── apk/                      # de APK van team 1
│   └── src/test/
│       ├── java/be/pxl/qacademy/mobile/   # screens/ steps/ support/ factories/ api/ config/
│       └── resources/features/            # Gherkin per domein (auth, catalog, student, e2e, mobile, smoke)
├── bug-reports/                  # alle bugrapporten: BUG-xxx (API), WEB-BUG-xxx (web), MOB-BUG-xxx (mobiel)
└── docs/
    ├── opdracht-1/               # opdracht, rubric, user stories, testplan, logboek
    ├── opdracht-2/               # opdracht, rubric, stappenplan, logboek
    ├── opdracht-3/               # opdracht, rubric, user stories, voorbereiding, logboek
    ├── opdracht-4/               # eindopdracht: opdracht, checklist en releaseadvies
    └── teststrategie.md          # opbouw van de testsuite
```

`api-tests/`, `web-tests/` en `mobile-tests/` zijn drie onafhankelijke projecten, elk met hun eigen build-bestand, dependencies en pipeline. Een trage browsertest blokkeert de API-tests dus niet.

De opbouw en de keuzes van de testsuite (testpiramide, lagen volgens de gTAA, testware, beleid voor flaky tests) staan in [`docs/teststrategie.md`](docs/teststrategie.md).

## Lokaal draaien

Het wachtwoord van de testaccounts staat **nooit** in de repository. Alle drie de projecten lezen het uit de omgevingsvariabele `QACADEMY_PASSWORD`:

```bash
export QACADEMY_PASSWORD='...'      # bash
$env:QACADEMY_PASSWORD = '...'      # PowerShell
```

### API-tests (Node.js 22)

```bash
cd api-tests
npm ci
npm test              # tegen team 1, rapport in api-tests/reports/
```

### Web-tests (Java 21, Maven 3.9)

```bash
cd web-tests
mvn org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.classpathScope=test -Dexec.args="install chromium"
mvn test                                # alle tests, headless
mvn test -DexcludedGroups=known-bug     # enkel de stabiele tests
```

Meer opties (browser, headed, traces): [`web-tests/README.md`](web-tests/README.md).

### Mobile tests (Java 21, Maven 3.9, Appium 3, Android-emulator)

Vereist een Android 14-emulator (AVD `qacademy-api34`, Pixel 6) en een draaiende Appium-server met de UiAutomator2-driver.

```bash
emulator -avd qacademy-api34 -no-snapshot-save -no-boot-anim   # terminal 1
appium                                                          # terminal 2
cd mobile-tests
mvn test                                    # alle scenario's, ook @known-bug (die falen zolang de bug bestaat)
mvn test "-Dcucumber.filter.tags=@smoke"    # enkel de smoketest
```

Toolchain, versies, tags en rapporten: [`mobile-tests/README.md`](mobile-tests/README.md).

## Continuous Integration

| Workflow | Starten | Wat |
|---|---|---|
| [`api-tests.yml`](.github/workflows/api-tests.yml) | Actions > **API tests (Newman)** > Run workflow (`suite` = full of smoke) | Newman tegen team 1 of team 2, HTML/JUnit/JSON-rapport als artifact, samenvatting in de Summary. Poort: enkel fouten zonder bugrapport maken de run rood; bekende bugs staan apart met link |
| [`web-tests.yml`](.github/workflows/web-tests.yml) | Actions > **Web tests (Playwright)** > Run workflow, ook bij PR/push op `web-tests/` en elke nacht | Job *Stabiele tests* (moet groen zijn, 1 retry, flaky tests zichtbaar in de samenvatting), job *Bekende bugs* (niet-blokkerend, met link naar het bugrapport) en bij `suite = smoke` enkel de job *Smoketests*. HTML-rapport, JUnit-XML, traces en screenshots als artifact |
| [`mobile-tests.yml`](.github/workflows/mobile-tests.yml) | Actions > **Mobile tests (Appium)** > Run workflow (optioneel Cucumber-tags, bv. `@smoke`), ook bij PR/push op `mobile-tests/` en elke nacht om 04:00 | Android 14-emulator (API 34) met KVM, Appium 3 + UiAutomator2, `mvn test`. Twee rondes: *stabiel* (poort, moet groen zijn) en *bekende-bugs* (`@known-bug`, niet-blokkerend). Cucumber-HTML/JSON/XML, Surefire-XML, screenshots + page source van falende scenario's en de Appium-log als artifact |

| [`full-suite.yml`](.github/workflows/full-suite.yml) | Actions > **Full suite (API + web + mobile)** > Run workflow (`suite` = full of smoke) | Eindopdracht: API, web en mobiel na elkaar in één run (zie [Eindopdracht](#eindopdracht-pe-4)) |

Het wachtwoord komt in alle pipelines uit de repository secret `QACADEMY_PASSWORD` (Settings > Secrets and variables > Actions). Ontbreekt het secret, dan stopt de workflow met een duidelijke fout.

`main` is beschermd: wijzigingen komen er enkel via een pull request, en de stabiele web- en mobiele pipelines moeten groen zijn voor een merge. Een pull request die enkel documentatie wijzigt start die pipelines niet (padfilters); zo een PR merget een beheerder van de repo na nazicht.

## Bugrapporten

Alle bugs staan in [`bug-reports/`](bug-reports/), met een overzichtstabel per niveau in [`bug-reports/README.md`](bug-reports/README.md): 6 API-bugs (`BUG-xxx`), 8 web-bugs (`WEB-BUG-xxx`) en 1 mobiele bug (`MOB-BUG-xxx`). Elke test die faalt door een fout in de app, heeft een bugrapport met stappen, verwacht en werkelijk resultaat, ernst en bewijs (bij mobiel ook toestel, Android-versie en app-versie).

## Eindopdracht (PE 4)

De drie testsuites vormen samen één testsuite. De workflow [`full-suite.yml`](.github/workflows/full-suite.yml) draait ze na elkaar (API, web, mobiel): na elkaar omdat de API-collectie eerst de testdata van de gedeelde testaccounts reset. Een falende suite stopt de volgende niet. De drie pipelines blijven ook los te starten.

- **Runs:** [Actions > Full suite](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/workflows/full-suite.yml). Per run staat een overzicht (resultaat per niveau) in de *Summary*, met per niveau de gefaalde tests en de reden.
- **Rapporten:** onder *Artifacts* van elke run: Newman-HTML/JUnit/JSON (API), surefire-HTML/JUnit-XML met traces en screenshots (web), Cucumber-HTML/JSON/XML met screenshots, page source en Appium-log (mobiel). Ze worden ook bij een rode run bewaard (30 dagen).
- **Groen en bugs:** elk niveau heeft een poort die enkel rood wordt door een fout in onze testcode of een nieuwe, nog niet gemelde bug. Tests die een gemelde bug van de app aantonen draaien wel mee, maar blokkeren niet; ze staan apart in de Summary van het niveau, met een link naar het bugrapport in [`bug-reports/`](bug-reports/README.md) (koppeling per niveau in `known-bugs.json`). Een groene run betekent dus: "onze tests kloppen en er zijn geen onbekende bugs"; de bekende bugs staan er zichtbaar naast.
- **Smoke:** `suite = smoke` draait per niveau een snelle selectie (API: folders Setup, Autorisatie, Publieke catalogus; web: `@Tag("smoke")`; mobiel: `@smoke`).
- **Rapport per run:** de Summary van de run (overzicht per niveau, falende tests met reden en bugrapport) plus de artifacts met de volledige rapporten.
- **Geen geheimen:** het wachtwoord komt enkel uit de secret `QACADEMY_PASSWORD` en staat niet in de repository. Newman-rapporten, Playwright-traces en het Appium-log bevatten van nature wachtwoord en tokens; [`redact-secrets.py`](.github/scripts/redact-secrets.py) vervangt die door `***` vóór iets als artifact bewaard wordt. De URL's van de SUT komen in web en mobiel uit de repository variables `BASE_URL` en `KEYCLOAK_URL`.
- **Opdracht en checklist:** [`docs/opdracht-4/`](docs/opdracht-4/).

## Documentatie per opdracht

| Opdracht | Onderwerp | Code | Documenten |
|---|---|---|---|
| PE 1 | API-tests met Postman en Newman | [`api-tests/`](api-tests/) | [`docs/opdracht-1/`](docs/opdracht-1/): [testplan](docs/opdracht-1/testplan.md), [logboek](docs/opdracht-1/logboek.md) |
| PE 2 | Web testing met Playwright for Java | [`web-tests/`](web-tests/) | [`docs/opdracht-2/`](docs/opdracht-2/): [stappenplan](docs/opdracht-2/stappenplan.md), [logboek](docs/opdracht-2/logboek.md) |
| PE 3 | Mobile testing met Appium en Cucumber | [`mobile-tests/`](mobile-tests/) | [`docs/opdracht-3/`](docs/opdracht-3/): [opdracht](docs/opdracht-3/assignment.md), [voorbereiding](docs/opdracht-3/voorbereiding.md), [logboek](docs/opdracht-3/logboek.md) |
| PE 4 | Eindopdracht: één testsuite, rapport en presentatie | alle drie | [`docs/opdracht-4/`](docs/opdracht-4/) |

## Wie schreef wat

Elke web-testklasse heeft een `@Author`-annotatie (waarom `git blame` bij Nieks web-tests Milan toont: zie [`web-tests/README.md`](web-tests/README.md#wie-schreef-wat)). Het overzicht per user story staat in [`web-tests/README.md`](web-tests/README.md#wie-schreef-wat). Elke mobiele `.feature` heeft een auteurstag (`@author-milan`, `@author-niek`), zie [`mobile-tests/README.md`](mobile-tests/README.md#wie-schreef-wat). `git log --follow <bestand>` en `git blame` tonen wie welke commit deed.

## Afspraken

- We werken op branches en mergen via pull requests.
- Geen wachtwoorden, tokens of server-IP's in git. `.gitignore` sluit `target/`, rapporten, traces, screenshots en `.env` uit.
- Elke test maakt zijn eigen data aan met een unieke run-id en ruimt die op. Demo-cursussen gebruiken we enkel om de catalogus te lezen.
- Tests die een bekende SUT-bug aantonen, hebben `@Tag("known-bug")` (web) of `@known-bug` (mobiel) en draaien apart van de stabiele tests.
- Het logboek van een opdracht vullen we aan na elke werksessie: datum, wie, wat.
