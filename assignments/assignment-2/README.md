# Opdracht 2 - Web testing met Playwright

Team 1: Milan Hermans, Niek Herrebout. Deadline: 19 november 2026.

We testen de webinterface van QAcademy (server van team 1: https://qacademya.duckdns.org) end-to-end met Playwright for Java: via de browser, tegen de echte backend, database en Keycloak.

## Waar staat wat

| Wat | Waar |
|---|---|
| Opdrachtbeschrijving | [`docs/assignment.md`](docs/assignment.md) |
| Rubric | [`rubrics/web-testing.md`](rubrics/web-testing.md) |
| Stappenplan | [`docs/stappenplan.md`](docs/stappenplan.md) |
| Logboek | [`docs/logboek.md`](docs/logboek.md) |
| Tests (Maven-project) | [`web-tests/`](web-tests/), met eigen [README](web-tests/README.md) |
| Bugrapporten en template | [`bug-reports/`](bug-reports/) |
| GitHub Actions-workflow | [`../../.github/workflows/assignment-2-web-tests.yml`](../../.github/workflows/assignment-2-web-tests.yml) |

```text
assignment-2/
├── README.md
├── docs/            # opdracht, stappenplan, logboek
├── rubrics/
├── web-tests/       # pom.xml, src/test/java/be/pxl/qacademy/{config,api,factories,fixtures,pages,pdf,tests}, scripts/
├── bug-reports/     # WEB-BUG-xxx + template, screenshots in images/
└── course_material/ # lesmateriaal (niet in git)
```

## Tests uitvoeren

### Lokaal

Vanuit `web-tests/`, met het wachtwoord van de testaccounts in de omgevingsvariabele `QACADEMY_PASSWORD`:

```bash
mvn test                              # alle tests
mvn test -DexcludedGroups=known-bug   # enkel de stabiele tests
```

Uitleg over properties, rapporten en structuur: [`web-tests/README.md`](web-tests/README.md).

### In GitHub Actions

Actions > **Assignment 2 - Web tests (Playwright)** > **Run workflow** (kies eventueel een browser). De pipeline draait ook bij een pull request of push naar `main` die `web-tests/` raakt, en elke nacht.

- Job **Stabiele tests**: alle tests behalve de bekende bugs. Deze job moet groen zijn. Een falende test wordt 1× herhaald; slaagt hij dan, dan staat hij als *flaky* in de samenvatting.
- Job **Bekende bugs**: de tests met `@Tag("known-bug")`. Rood betekent dat de bug nog aanwezig is; de job blokkeert niets (`continue-on-error`).
- Per job staat in de *Summary* een tabel met de resultaten, en onder *Artifacts* het HTML-rapport, de JUnit-XML en de traces en screenshots van falende tests. Ook als de build rood is.
- Het wachtwoord komt uit de repository secret `QACADEMY_PASSWORD` (het secret van opdracht 1). Er staat niets in de repository.

## Dekking

17 user stories, verdeeld over Milan (9) en Niek (8), plus het gezamenlijke end-to-end scenario: zie de tabel in [`web-tests/README.md`](web-tests/README.md#wie-schreef-wat). Het scenario (`CourseLifecycleTest`) doorloopt: cursus met 2 modules aanmaken en publiceren, twee studenten schrijven in en betalen, een derde krijgt geen bevestigde plaats, aanwezigheid en eindresultaat door de instructor, certificaat-PDF van de geslaagde student, en geen certificaat voor de gezakte student.
