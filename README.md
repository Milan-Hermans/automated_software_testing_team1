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
│   └── mobile-tests.yml          # PE 3: Appium + Cucumber op een Android-emulator
├── api-tests/                    # PE 1: Node-project (package.json), eigen README
│   ├── postman/                  # collectie en environments (zonder wachtwoord)
│   ├── tools/                    # run-newman.mjs, newman-summary.mjs
│   └── reports/                  # Newman-rapporten (niet in git)
├── web-tests/                    # PE 2: Maven-project (pom.xml), eigen README
├── mobile-tests/                 # PE 3: Maven-project, Appium + Cucumber, eigen README
│   └── src/test/java/be/pxl/qacademy/
│       ├── config/ api/ factories/ fixtures/ pages/ pdf/
│       └── tests/                # catalog/ auth/ admin/ student/ instructor/ e2e/
├── bug-reports/                  # alle bugrapporten: BUG-xxx (API) en WEB-BUG-xxx (web)
└── docs/
    ├── opdracht-1/               # opdracht, rubric, user stories, testplan, logboek
    ├── opdracht-2/               # opdracht, rubric, stappenplan, logboek
    └── opdracht-3/               # opdracht, rubric, user stories, voorbereiding, logboek
```

`api-tests/`, `web-tests/` en `mobile-tests/` zijn drie onafhankelijke projecten, elk met hun eigen build-bestand, dependencies en pipeline. Een trage browsertest blokkeert de API-tests dus niet.

## Lokaal draaien

Het wachtwoord van de testaccounts staat **nooit** in de repository. Beide projecten lezen het uit de omgevingsvariabele `QACADEMY_PASSWORD`:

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

## Continuous Integration

| Workflow | Starten | Wat |
|---|---|---|
| [`api-tests.yml`](.github/workflows/api-tests.yml) | Actions > **API tests (Newman)** > Run workflow | Newman tegen team 1 of team 2, HTML/JUnit/JSON-rapport als artifact, samenvatting in de Summary |
| [`web-tests.yml`](.github/workflows/web-tests.yml) | Actions > **Web tests (Playwright)** > Run workflow, ook bij PR/push op `web-tests/` en elke nacht | Job *Stabiele tests* (moet groen zijn, 1 retry, flaky tests zichtbaar in de samenvatting) en job *Bekende bugs* (niet-blokkerend). HTML-rapport, JUnit-XML, traces en screenshots als artifact |
| [`mobile-tests.yml`](.github/workflows/mobile-tests.yml) | Actions > **Mobile tests (Appium)** > Run workflow (optioneel Cucumber-tags, bv. `@smoke`), ook bij PR/push op `mobile-tests/` en elke nacht om 04:00 | Android 14-emulator (API 34) met KVM, Appium 3 + UiAutomator2, `mvn test`. Faalt bij een falend scenario. Cucumber-HTML/JSON/XML, Surefire-XML, screenshots + page source van falende scenario's en de Appium-log als artifact |

Het wachtwoord komt in alle pipelines uit de repository secret `QACADEMY_PASSWORD` (Settings > Secrets and variables > Actions). Ontbreekt het secret, dan stopt de workflow met een duidelijke fout.

## Bugrapporten

Alle bugs (API en web) staan in [`bug-reports/`](bug-reports/), met een overzichtstabel in [`bug-reports/README.md`](bug-reports/README.md).

## Documentatie per opdracht

| Opdracht | Onderwerp | Code | Documenten |
|---|---|---|---|
| PE 1 | API-tests met Postman en Newman | [`api-tests/`](api-tests/) | [`docs/opdracht-1/`](docs/opdracht-1/): [testplan](docs/opdracht-1/testplan.md), [logboek](docs/opdracht-1/logboek.md) |
| PE 2 | Web testing met Playwright for Java | [`web-tests/`](web-tests/) | [`docs/opdracht-2/`](docs/opdracht-2/): [stappenplan](docs/opdracht-2/stappenplan.md), [logboek](docs/opdracht-2/logboek.md) |
| PE 3 | Mobile testing met Appium en Cucumber | [`mobile-tests/`](mobile-tests/) | [`docs/opdracht-3/`](docs/opdracht-3/): [opdracht](docs/opdracht-3/assignment.md), [voorbereiding](docs/opdracht-3/voorbereiding.md), [logboek](docs/opdracht-3/logboek.md) |

## Wie schreef wat

Elke web-testklasse heeft een `@Author`-annotatie. Het overzicht per user story staat in [`web-tests/README.md`](web-tests/README.md#wie-schreef-wat). `git log --follow <bestand>` toont wie welke commit deed.

## Afspraken

- We werken op branches en mergen via pull requests.
- Geen wachtwoorden, tokens of server-IP's in git. `.gitignore` sluit `target/`, rapporten, traces, screenshots en `.env` uit.
- Elke test maakt zijn eigen data aan met een unieke run-id en ruimt die op. Demo-cursussen gebruiken we enkel om de catalogus te lezen.
- Tests die een bekende SUT-bug aantonen, hebben `@Tag("known-bug")` en draaien in een aparte, niet-blokkerende job.
- Het logboek van een opdracht vullen we aan na elke werksessie: datum, wie, wat.
