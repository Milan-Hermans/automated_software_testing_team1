# web-tests: QAcademy met Playwright for Java

End-to-end tests van de QAcademy-webinterface (Angular) van team 1, via de browser, tegen de echte backend, database en Keycloak. Geschreven in Java 21 met Playwright for Java en JUnit 6, gebouwd met Maven.

## Vereisten

- Java 21 en Maven 3.9
- Eenmalig de Playwright-browser installeren (vanuit deze map):

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.classpathScope=test -Dexec.args="install chromium"
```

## Tests draaien

Het wachtwoord van de testaccounts staat nooit in de repository. Zet het als omgevingsvariabele (of geef het mee met `-Dqacademy.password=...`):

```bash
# bash
export QACADEMY_PASSWORD='...'        # zie de opdrachtbeschrijving
# PowerShell
$env:QACADEMY_PASSWORD = '...'

mvn test                              # alle tests, headless, Chromium
mvn test -DexcludedGroups=known-bug   # alleen de stabiele tests (wat de pipeline verplicht groen houdt)
mvn test -Dgroups=known-bug           # enkel de tests die een bekende bug aantonen (rood = bug nog aanwezig)
mvn test -Dtest=CatalogFilterTest     # één klasse
mvn test -Dheadless=false             # de browser zien
mvn test -Dbrowser.type=firefox       # chromium (standaard), firefox, webkit of chrome
mvn test -Dtrace=on                   # trace voor elke test bewaren (standaard: enkel bij falen)
```

| Property | Standaard | Betekenis |
|---|---|---|
| `base.url` | `https://qacademya.duckdns.org` | frontend en API van team 1 |
| `keycloak.url` | `https://qacademy-auth.duckdns.org/realms/qacademy` | Keycloak-realm |
| `browser.type` | `chromium` | `chromium`, `chrome`, `firefox`, `webkit` |
| `headless` | `true` | `false` om de browser te zien |
| `trace` | `retain-on-failure` | `on`, `off` of `retain-on-failure` |
| `groups` / `excludedGroups` | leeg | JUnit-tags, bv. `known-bug`, `e2e`, `story-C2` |
| `qacademy.password` of env `QACADEMY_PASSWORD` | geen | wachtwoord van de testaccounts |

De code is lokaal en in CI dezelfde; enkel deze properties verschillen. In CI komen `base.url` en `keycloak.url` uit de repository variables `BASE_URL` en `KEYCLOAK_URL` (Settings > Secrets and variables > Actions > Variables), het wachtwoord uit de secret `QACADEMY_PASSWORD`.

## Rapporten

Na `mvn test`:

| Wat | Waar |
|---|---|
| JUnit-XML | `target/surefire-reports/TEST-*.xml` |
| HTML-rapport | `mvn surefire-report:report-only` maakt `target/reports/surefire.html` |
| Trace, screenshot (enkel bij falen) | `target/playwright/<klasse>/<test>/` |
| Samenvatting in Markdown | `python3 scripts/test-summary.py` |

Een trace openen: `mvn org.codehaus.mojo:exec-maven-plugin:3.6.4:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.classpathScope=test -Dexec.args="show-trace target/playwright/.../ADMIN-trace.zip"`.

In CI haalt [`redact-secrets.py`](../.github/scripts/redact-secrets.py) het wachtwoord en alle tokens (ook in de netwerkdata van de Playwright-traces) uit de rapporten, vóór ze als artifact bewaard worden.

Met het profiel `ci` (`mvn -Pci test`) wordt een falende test 1× herhaald. Slaagt hij dan, dan staat hij als **flaky** in de samenvatting en moeten we hem onderzoeken.

## Structuur en ontwerp

```text
src/test/java/be/pxl/qacademy/
├── config/      TestConfig (alle instellingen), Role (de testaccounts)
├── api/         QAcademyApi: tokens en REST-setup/cleanup (cursus, modules, gebruikers, inschrijving, resultaat)
├── factories/   CourseBuilder (Builder), CourseFactory (veelgebruikte varianten), RunId (unieke id per test)
├── fixtures/    QAcademyExtension, @WebTest, @LoginAs, @Author, Sessions, TestData, BrowserHolder
├── pages/       Page objects: BasePage + één klasse per scherm
├── pdf/         CertificatePdf (PDFBox): tekst van het certificaat
└── tests/       catalog/, auth/, admin/, student/, instructor/, e2e/
```

- **Page Object Model**: locators en acties staan in `pages/`, nooit in een test. Page objects geven `Locator`s terug; de assertions staan in de tests. Alle locators gebruiken de `data-testid`'s van de app.
- **Builder en Factory**: `CourseBuilder.aCourse().label("x").price(50).waitlist(5)` bouwt een `CourseSpec`; `CourseFactory.paid()`, `.free()`, `.fullAfter(2)` enzovoort geven vooraf ingestelde builders. Titel en slug bevatten een unieke run-id. Gebruikers die een test zelf aanmaakt, krijgen een unieke gebruikersnaam en een realistische naam van [Datafaker](https://www.datafaker.net/) (`QAcademyApi.createUser`).
- **Fixtures**: `@WebTest` activeert de extension. Een testmethode vraagt `Page` (ingelogd als de rol uit `@LoginAs`, standaard anoniem), `Sessions` (meerdere rollen in één test), `TestData` (cursussen en gebruikers die na de test worden opgeruimd) en/of `QAcademyApi`.
- **Ingelogde sessie per rol**: elke rol logt één keer in via de echte Keycloak-loginpagina; de `storageState` wordt hergebruikt door elke test (een nieuwe `BrowserContext` per test). Zo zijn tests onafhankelijk en snel.
- **Onafhankelijk en herhaalbaar**: elke test maakt zijn eigen cursussen aan (via de API, met een unieke run-id), wijst `instructor.test` toe, publiceert en ruimt op: verwijderen, of annuleren als er inschrijvingen zijn. De demo-cursussen worden enkel gelezen (catalogustests). `Reset test data` gebruiken we niet, want dat wist ook de data van de rest van het team.
- **Tijdzone en taal**: elke browsercontext draait in `Europe/Brussels` en `en-US`, zodat uren lokaal en in CI hetzelfde zijn.

## Wie schreef wat

Elke testklasse (of methode) heeft `@Author`. De historiek (`git log --follow`) toont wie de commit deed.

> **Let op bij `git blame`:** de klassen van Niek (`tests/student/` en `tests/instructor/`) kwamen in de repository via één commit van Milan, *"Opdracht 2: tests voor student, certificaat en instructor (Niek)"*, omdat Niek ze toen nog niet zelf kon pushen. `git blame` toont daarom Milan voor die regels. Niek schreef ze (zie het [logboek van PE 2](../docs/opdracht-2/logboek.md), 12-14/11) en de latere wijzigingen eraan staan op zijn naam, bv. *"fix: student-tests geannuleerde cursus en annuleren van onbetaalde inschrijving"* en *"Web-tests: pipeline weer groen na wijzigingen in de SUT"*. `@Author` is dus de bron voor het auteurschap per test.

| Story | Klasse | Auteur |
|---|---|---|
| C1 Catalogus bekijken | `CatalogBrowseTest` | Milan |
| C2 Filteren | `CatalogFilterTest` | Milan |
| C3 Pagineren | `CatalogPaginationTest` | Milan |
| C4 Cursusdetail en modules | `CourseDetailTest` | Milan |
| A1 Inloggen en uitloggen | `LoginLogoutTest` | Milan |
| A2 Student: geen admin/instructor (toegang geweigerd: stabiele `...DenyAccess`-tests; doorverwijzing naar de catalogus: WEB-BUG-007) | `StudentAuthorizationTest`, `VisitorAuthorizationTest` | Milan |
| A3 Instructor: geen admin (idem) | `InstructorAuthorizationTest` | Milan |
| AD1 Cursussen en modules beheren | `AdminCourseManagementTest` | Milan |
| AD2 Locaties en gebruikers beheren | `AdminLocationsAndUsersTest` | Milan |
| S1 Inschrijven (betaald en gratis) | `StudentEnrollmentTest` | Niek |
| S2 Mijn inschrijvingen, aanwezigheid, resultaten | `StudentOverviewTest` | Niek |
| S3 HARD_CAP en WAITLIST | `CapacityPolicyTest` | Niek |
| S4 Annuleren en wachtlijst | `CancelSubscriptionTest` | Niek |
| CE1 Certificaat | `CertificateTest` | Niek |
| I1 My courses | `InstructorMyCoursesTest` | Niek |
| I2 Inschrijvingen zonder e-mail | `InstructorSubscribersTest` | Niek |
| I3 Aanwezigheid en resultaten, eigen vs. andermans cursus | `InstructorAttendanceAndResultsTest` | Niek |
| E2E Levenscyclus van een cursus | `CourseLifecycleTest` | Milan en Niek samen |

Dat zijn 17 verschillende stories; Milan dekt er 9 en Niek 8, plus het gezamenlijke end-to-end scenario.

## Browsers (browser-matrix)

Lokaal kies je de browser met `-Dbrowser.type` (`chromium`, `firefox`, `webkit`). In CI lopen de stabiele tests en de smoketests per browser in een matrix:

| Run | Browsers |
|---|---|
| Elke nacht (03:00) | Chromium, Firefox en WebKit naast elkaar (12 jobs: 4 shards per browser) |
| Manueel met `browser = alle` (ook in de Full suite) | Chromium, Firefox en WebKit |
| Manueel met één browser | die browser |
| Pull request en push | Chromium (dat zijn ook de verplichte checks voor `main`) |

De job *Bekende bugs* draait in één browser (Chromium bij `alle`): een bug van de app hangt niet af van de browser. Elke browser heeft zijn eigen artifacts (`stable-tests-<browser>-<shard>`) en samenvatting.

### WebKit

In WebKit valt het Playwright-driverproces in CI soms weg ("Failed to read message from driver, pipe closed"). `BrowserHolder` start de browser dan opnieuw, zodat enkel de test die bezig was faalt en de rest van de shard doorloopt.

Bij twee tests gebeurt het telkens, ook in de herkansing: `LoginLogoutTest.privatePageIsClosedAfterLogout` en `StudentOverviewTest.emptyStates`. Beide loggen eerst via het loginformulier van Keycloak in en openen daarna `/my-subscriptions`. Dan valt de driver weg, nog voor er een assertie loopt. Wachten tot de redirect afgerond is, hielp niet ([run 48737471732](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/48737471732)). In Chromium en Firefox slagen beide tests, dus het gaat om de combinatie WebKit en CI, niet om een bug van de app.

Daarom slaan we die twee tests in WebKit over (`assumeFalse(TestConfig.isWebKit(), ...)`); de reden staat in het rapport bij de overgeslagen test. In Chromium en Firefox blijven ze lopen, ook in de verplichte checks.

## Elke test bewust laten falen (mutatiecontrole)

[`scripts/mutation-check.py`](scripts/mutation-check.py) bewijst voor elke stabiele testmethode dat ze iets aantoont: het past de laatste assertie aan (verwachte tekst + `#mutant`, aantal of statuscode + 1, of de assertie omgekeerd), draait enkel die test zonder retry, en eist dat hij faalt op precies die regel. Overleeft de mutant, dan probeert het de vorige assertie. Uitleg en voorbeelden: [root-README](../README.md#elke-test-bewust-laten-falen). In CI: Actions > **Mutatiecontrole web-tests**.

## Smoketests

Een kleine selectie met `@Tag("smoke")` (inloggen per rol, de publieke catalogus). Lokaal: `mvn test -Dgroups=smoke`. In CI: Actions > **Web tests (Playwright)** > Run workflow > `suite = smoke`.

## Bekende bugs

Tests met `@Tag("known-bug")` tonen een bug in de SUT aan en zijn rood zolang de bug bestaat. Ze staan in de aparte, niet-blokkerende job "Bekende bugs" van de pipeline. Zie [`../bug-reports/`](../bug-reports/).

## Een test schrijven

1. Maak of hergebruik een page object in `pages/` (enkel locators en acties).
2. Vraag testdata aan via `TestData` en `CourseFactory`/`CourseBuilder`; nooit een vaste cursus uit de database, behalve om de catalogus te lezen.
3. Gebruik `@WebTest`, `@Author("...")`, een `@Tag("story-XX")` en eventueel `@LoginAs(Role.X)`.
4. Laat de test bewust falen (pas een verwachte waarde aan) en kijk of de assertie echt iets toont: `python3 scripts/mutation-check.py --test Klasse#methode` doet dat voor je.
