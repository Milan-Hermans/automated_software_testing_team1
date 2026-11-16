# Opdracht 2 – Web testing met Playwright: stappenplan (v3)

> Team 1 (Milan Hermans, Niek Herrebout). Alles gebeurt tegen de omgeving van team 1: `https://qacademya.duckdns.org` (frontend), `/api`, `/swagger-ui.html`, Keycloak `https://qacademy-auth.duckdns.org`.
> Deadline: 19 nov 2026.

## Status

Taken 1 tot 11, 13 en 14 (voorbereiding, scaffold, fixtures, factories, page objects, tests voor 17 stories, E2E, CI, bugrapporten, README's, logboek) zijn geschreven en compileren (`mvn test-compile`). **De suite is nog niet uitgevoerd** tegen de live omgeving: dat vraagt het wachtwoord in `QACADEMY_PASSWORD`. Taak 12 (herstructureren naar de opdracht-layout) is uitgevoerd: `web-tests/`, `bug-reports/` en de workflows staan in de root; de mappenstructuur hieronder is de oude opzet. Volgende stappen: de suite draaien, elke rode test onderzoeken, tests bewust laten falen, pushen en de pipeline starten.

## Afspraken voor de uitvoering

- Ik voer het volledige project uit, ook de stories van Niek, en lever een werkende pipeline die je op GitHub met de knop "Run workflow" start (zoals opdracht 1).
- **Alles komt in `assignments/assignment-2/`.** Twee uitzonderingen: de hoofd-`README.md` (aanpassing aan opdracht 2) en het workflowbestand. GitHub leest workflows enkel uit `.github/workflows/` in de root, dus `web-tests.yml` kan nergens anders staan.
- `git push` doe jij (CLAUDE.md-regel). Ik werk op feature-branches met commits per taak; jij pusht, opent de PR en merget. De knop "Run workflow" verschijnt pas nadat de workflow op `main` staat, en voor de eerste keer moet dus de PR gemerged zijn.
- Het wachtwoord staat enkel in het GitHub-secret `QACADEMY_PASSWORD`. Lokaal geef ik het mee via een omgevingsvariabele in de shell, niet in bestanden. De testaccounts en het wachtwoord staan in de opdracht.
- Elke taak eindigt met een uitgevoerde verificatie (`mvn test`, workflow-syntaxis); ik meld eerlijk wat rood is.
- Werkwijze: alles op één branch `web-testing`, met commits per taak. Jij pusht en opent één PR naar `main`. Elke checkbox is één controleerbare actie.
- Ook de stories van Niek staan op `web-testing` (geen aparte `niek/stories`-branch); wie ze commit, bepaalt de historiek.
- Ik werk de taken in één keer af zonder tussentijdse vragen; keuzes die ik zelf maak, staan in het logboek of de README.

**Doel:** QAcademy end-to-end testen via de browser (Playwright for Java), met CI en bugrapporten.
**Aanpak:** POM + Factory/Builder + JUnit-extension voor een ingelogde sessie per rol. Setup en cleanup via de API met een admin-token, assertions via de UI.
**Stack:** Java 21, Playwright 1.63.0, JUnit 6.1.3, Maven, Surefire (HTML + JUnit-XML), PDFBox 3.0.5, GitHub Actions (versies zoals in `course_material/playwright_introduction-main/pom.xml`).
**Spec:** [`assignment.md`](assignment.md), rubric [`../rubrics/web-testing.md`](../rubrics/web-testing.md).

## Wat de rubric vraagt (doel = "Uitstekend")

| Categorie | % | Moet aanwezig zijn |
|---|---|---|
| Design patterns | 15 | POM + Factory/Builder consequent + fixtures (ingelogde sessie per rol), scheiding pages / testdata / tests |
| Test implementation | 60 | ≥15 stories door het team, ≥8 per persoon met zichtbaar auteurschap, E2E stabiel, positief + negatief + grenswaarden, eigen cursussen per test, **autorisatie per rol systematisch**, **bugs reproduceerbaar bewezen**, sterke randgevallen |
| Execution, CI, reporting | 25 | Headless via `mvn test`, workflow met push/PR + paths-filter + manueel, faalt bij rode tests, altijd HTML + JUnit-XML + traces/screenshots als artifact, secrets/variables, bugrapport per falende test, PR's enkel met groene pipeline |

## Mappenstructuur (nu, binnen `assignments/assignment-2/`)

We houden voorlopig de bestaande opzet aan: alles van opdracht 2 staat in zijn eigen map, en logboek en bug reports blijven per opdracht apart. De structuur uit de opdracht (root-mappen) komt later (Taak 12).

```text
assignments/assignment-2/
├── .gitignore                 # course_material/
├── README.md                  # uitleg opdracht 2: lokaal draaien, CI, rapporten
├── docs/
│   ├── assignment.md
│   ├── stappenplan.md         # dit plan
│   └── logboek.md             # Milan en Niek, per werksessie
├── rubrics/web-tests.md
├── bug-reports/               # WEB-BUG-xxx.md + template + images/
└── web-tests/
    ├── pom.xml, README.md, .gitignore
    └── src/test/java/be/pxl/qacademy/
        ├── config/            # TestConfig (system properties / env vars)
        ├── api/               # AdminApi: token, cursus/locatie/user aanmaken, opruimen
        ├── factories/         # RunId, CourseBuilder, CourseFactory
        ├── fixtures/          # RoleSession-extension, @LoginAs, @Author, @WithCourse
        ├── pages/             # BasePage + 1 page object per scherm
        ├── pdf/               # CertificatePdf (PDFBox, naar voorbeeld PdfTicket.java)
        └── tests/             # catalog/, auth/, student/, instructor/, admin/, e2e/
.github/workflows/web-tests.yml
```

---

## Taak 1: Voorbereiding

- [ ] Branch `feature/assignment-2-web-tests`. `assignments/assignment-2/.gitignore` met `course_material/` (zware PDF's/pptx's blijven lokaal). De verwijderde `assignment-1/rubrics/user-stories-sut.md` en de nieuwe `assignment-3/rubrics/user-stories-sut.md` raak ik niet aan; die hoor je zelf te committen.
- [ ] `assignments/assignment-2/README.md` aanmaken (skelet), `bug-reports/BUG-template.md` overnemen van opdracht 1 als `WEB-BUG-template.md`.
- [ ] Controleren dat `assignments/assignment-2/rubrics/web-testing.md` de naam heeft die we in de README linken.

## Taak 2: SUT verkennen (Playwright MCP, team 1)

- [ ] Inloggen als elke rol via de browser (wachtwoord uit jouw omgeving/secret, niet in notities of repo). Schermen en routes noteren: catalogus, detail, login, my enrollments/attendance/results, my certificates, my courses, admin (courses, modules, locations, users, reset test data).
- [ ] Stabiele locators vastleggen (`getByRole`, labels, `data-testid` indien aanwezig) in `web-tests/docs/ui-notities.md`, plus de Keycloak-loginpagina.
- [ ] Nagaan of Keycloak *direct access grants* aanstaan (nodig voor token-setup via API). Zo niet: token uit de browsersessie of een alternatief; dit beslist het ontwerp van `AdminApi`.
- [ ] Swagger doornemen voor setup-endpoints (cursus, module, locatie, instructor toewijzen, publiceren, annuleren/verwijderen).
- [ ] `Reset test data` **niet** gebruiken in tests: het wist data van het hele team.

## Taak 3: web-tests scaffold

**Files:** `web-tests/pom.xml`, `web-tests/.gitignore`, `config/TestConfig.java`, `pages/BasePage.java`, `tests/SmokeTest.java`.
**Produces:** `TestConfig.baseUrl()`, `.apiUrl()`, `.keycloakUrl()`, `.headless()`, `.password()` (leest `-Dqacademy.password` of env `QACADEMY_PASSWORD`, geen default, duidelijke fout als leeg); `BasePage(Page page)`. URL-defaults zijn die van team 1 (publieke URL's, geen IP's).

- [ ] Test: `SmokeTest` opent `baseUrl` en verwacht de catalogus-titel. `mvn test` faalt eerst (geen pom).
- [ ] pom: Java 21, vaste versies, JUnit-XML via Surefire, `maven-surefire-report-plugin`.
- [ ] `.gitignore`: `target/`, `traces/`, `screenshots/`, `.env`, `storage-state/`.
- [ ] `mvn test -Dqacademy.password=…` → smoke groen, headless.

## Taak 4: Auth-fixtures per rol

**Produces:** `@LoginAs(Role.ADMIN | INSTRUCTOR | STUDENT_FRESH | STUDENT_SECOND | STUDENT_THIRD | ANONYMOUS)`; JUnit-extension geeft een `Page` (nieuwe `BrowserContext` per test, voorgeladen `storageState` van de rol). `LoginPage.login(user, pass)` en `.logout()`. `@Author("Milan"|"Niek")` en `@Tag("story-XX")`.

- [ ] Test: `@LoginAs(ADMIN)` toont het admin-menu; `@LoginAs(ANONYMOUS)` toont "Login".
- [ ] `LoginPage` via Keycloak.
- [ ] Extension: één keer inloggen per rol per JVM, `storageState` hergebruiken per test (snel én onafhankelijk).
- [ ] Tracing aan; bij falen trace + screenshot in `target/playwright/<testnaam>`.

## Taak 5: Factories, Builders en API-setup

**Produces:** `RunId.next()` (korte unieke id); `CourseBuilder` (`title`, `slug`, `modules(n)`, `location`, `start`, `end`, `maxParticipants`, `capacityPolicy(HARD_CAP|WAITLIST)`, `price`, `instructor`, `build()`); `CourseFactory.publishedCourse(...)`, `.fullCourse(...)`, `.draftCourse(...)`; `AdminApi.create(Course)`, `.publish(id)`, `.cleanup(id)`.

- [ ] Test (zonder browser): `publishedCourse()` twee keer → verschillende slugs, beide via de API opvraagbaar, na `cleanup` verdwenen.
- [ ] Implementatie met `java.net.http.HttpClient` (geen extra dependency); admin-token via Keycloak.
- [ ] `@WithCourse`-parameter levert een gepubliceerde cursus (instructor.test toegewezen) en ruimt op in `afterEach`, ook bij falen.
- [ ] Demo-cursussen enkel lezen in catalogustests.

## Taak 6: Page objects

Eén klasse per scherm, geven `Locator`s/acties terug, assertions staan in de tests: `CatalogPage`, `CourseDetailPage`, `MyEnrollmentsPage`, `MyAttendancePage`/`MyResultsPage`, `MyCertificatesPage`, `InstructorCoursesPage`, `InstructorEnrollmentsPage`, `AttendancePage`, `ExamResultPage`, `AdminCoursesPage`, `AdminModulesPage`, `AdminLocationsPage`, `AdminUsersPage`, `AccessDeniedPage`.

- [ ] Elk page object samen met de eerste test die hem gebruikt.

## Taak 7: Tests per user story

17 stories, ≥8 per persoon, ≥15 gedekt. Milan bouwt het raamwerk (Taak 3–5) en krijgt daarom de lichtere stories; Niek de stories met cursus-setup.

| # | Story | Wie | Randgevallen |
|---|---|---|---|
| C1 | Catalogus bekijken | Milan | alleen gepubliceerd; eigen draft-cursus niet zichtbaar |
| C2 | Filteren | Milan | zoekterm, min/max prijs, gratis, leeftijd, upcoming, gecombineerd, geen resultaat, min>max, negatief, tekst |
| C3 | Pagineren | Milan | eerste/laatste pagina, buiten bereik |
| C4 | Cursusdetail + modules | Milan | eigen cursus met 2 modules, onbestaande slug |
| A1 | Login/logout | Milan | geldig, fout wachtwoord, onbekende gebruiker, leeg |
| A2 | Student: geen admin/instructor | Milan | menu verborgen + directe URL's geweigerd |
| A3 | Instructor: geen admin | Milan | idem |
| AD1 | Admin: cursus + modules CRUD | Milan | verplichte velden, einddatum < startdatum, publiceren, annuleren, verwijderen |
| AD2 | Admin: locaties en gebruikers | Milan | student/instructor aanmaken, **nooit admin**, dubbele naam |
| S1 | Inschrijven (betaald + gratis) | Niek | dubbele inschrijving |
| S2 | Mijn inschrijvingen/aanwezigheid/resultaten | Niek | lege staat |
| S3 | HARD_CAP en WAITLIST | Niek | exacte grens (max 2, derde student) |
| S4 | Annuleren + wachtlijstdoorschuiving | Niek | |
| CE1 | Certificaat (geslaagd/niet geslaagd) | Niek | PDF-inhoud, geen certificaat bij zakken |
| I1 | Instructor: My courses | Niek | enkel toegewezen cursussen |
| I2 | Instructor: inschrijvingen zonder e-mail | Niek | e-mail nergens in UI/DOM |
| I3 | Instructor: aanwezigheid/resultaten eigen vs andermans cursus | Niek | andermans cursus geweigerd |

- [ ] Per story: test schrijven, `mvn test -Dtest=…`, slaagt of toont een echte bug.
- [ ] **Bewust laten falen** (verwachte waarde aanpassen) en dat in de PR-beschrijving vermelden.
- [ ] Autorisatiematrix: geparametriseerde test rol × beschermde URL → geweigerd/doorverwezen (A2, A3, I3).
- [ ] Bekende API-bugs (BUG-001..004: niet-toegewezen instructor, HARD_CAP/WAITLIST omgekeerd) in de UI proberen te reproduceren; die tests zijn legitiem rood.

## Taak 8: End-to-end scenario (samen, pair)

**Files:** `tests/e2e/CourseLifecycleTest.java`, één geordende flow, eigen cursus met `RunId`.

- [ ] Admin: cursus met 2 modules, locatie, start/einde, instructor.test, max 2 → publiceren.
- [ ] student.fresh en student.second schrijven in; student.third wordt geweigerd.
- [ ] instructor.test: My courses bevat de cursus, bekijkt inschrijvingen, registreert aanwezigheid van beide.
- [ ] Eindresultaat: één geslaagd, één gezakt (nodig voor het negatieve pad).
- [ ] Elke student ziet eigen aanwezigheid en resultaat.
- [ ] Geslaagde student: My certificates → PDF downloaden (`waitForDownload`) → PDFBox: cursusnaam, beide modulenamen, instructornaam, score.
- [ ] Gezakte student: geen certificaat, geen downloadknop.
- [ ] `@AfterAll`: cursus opruimen via API.
- [ ] 10× achter elkaar draaien met hetzelfde resultaat.

## Taak 9: CI – `web-tests.yml`

- [ ] Bestand `.github/workflows/web-tests.yml` (enige bestand buiten `assignment-2/`, verplicht door GitHub).
- [ ] Triggers: `workflow_dispatch` (de knop op GitHub), `pull_request` en `push` met `paths: assignments/assignment-2/web-tests/**`, nachtelijke `schedule`.
- [ ] Stappen: checkout → Java 21 (`setup-java`, Maven-cache) → Playwright-browsers installeren → `mvn -B test` in `assignments/assignment-2/web-tests` met `-Dqacademy.password` uit `secrets.QACADEMY_PASSWORD`; URL's via `vars.*`.
- [ ] Surefire `rerunFailingTestsCount=1`; flaky tests (slagen na retry) in `GITHUB_STEP_SUMMARY` tonen en onderzoeken.
- [ ] `if: always()` upload: HTML-rapport, JUnit-XML, traces/screenshots. Samenvatting met aantallen en lijst falende tests. Job faalt bij rode tests.
- [ ] Branch protection op `main`: PR + groene check verplicht (instelling door jou).
- [ ] Verifiëren met een bewust gebroken test: pipeline rood + artifacts; daarna terug groen.
- [ ] Bonus (alleen bij tijd): browser-matrix, shards, automatisch issue.

## Taak 10: Bugrapporten

- [ ] Per falende test een `bug-reports/WEB-BUG-xxx-….md`: testcase, stappen, verwacht vs. actueel, ernst, bewijs (screenshot/trace, link naar CI-run), reproduceerbaarheid (aantal pogingen). Ook esthetische bugs.
- [ ] Overzichtstabel in `bug-reports/README.md`.

## Taak 11: Documentatie

- [ ] `web-tests/README.md`: vereisten, `mvn test`, properties/env vars, rapporten, structuur, auteurmarkering.
- [ ] `assignments/assignment-2/README.md`: kort overzicht, CI-badge, hoe lokaal en in CI draaien.
- [ ] **Hoofd-`README.md`** bijwerken:
  - Tabel opdrachten: opdracht 2 = Web testing met Playwright, links naar README en logboek.
  - Snel starten voor `web-tests` (`mvn test`) naast Newman.
  - Mappenstructuur uitbreiden met `assignment-2/web-tests`, `bug-reports`, workflow.
  - Nieuwe sectie **"Structuur komt nog niet overeen met de opdracht"**: de opdracht vraagt `api-tests/`, `web-tests/`, `bug-reports/` en `.github/workflows/{api-tests,web-tests}.yml` in de root; wij houden voorlopig logboek, bug reports en tests per opdracht apart onder `assignments/`. We herstructureren binnenkort, na toestemming van de docent, omdat de deadline van opdracht 1 al voorbij is en we de ingeleverde opdracht niet willen wijzigen. Met het voorbeeld uit de opdracht:

    ```text
    <repo>/
    ├── README.md                  # overzicht, CI-badge(s), hoe alles lokaal en in CI draait
    ├── .github/workflows/
    │   ├── api-tests.yml
    │   └── web-tests.yml
    ├── api-tests/                 # bestaande API-tests (verplaatst, niet herschreven)
    ├── web-tests/                 # nieuw: Playwright
    │   ├── README.md
    │   └── src/test/java/...      # pages/, factories/, tests/
    └── bug-reports/               # bugrapporten (API én web)
    ```
  - Afspraak toevoegen: web-tests lezen het wachtwoord uit `QACADEMY_PASSWORD`, nooit in de repo.

## Taak 12: Later (buiten dit plan)

Herstructureren naar de root-layout uit de opdracht met `git mv` (historiek behouden), workflows hernoemen, paden en links aanpassen. Pas uitvoeren als jullie dat beslissen.

## Taak 13: Logboek `assignments/assignment-2/docs/logboek.md`

Zelfde formaat als opdracht 1 (Datum | Wie | Wat), eerlijk verdeeld tussen Milan en Niek, met duidelijke beschrijving per werksessie. Het bestaat al als leeg bestand.

- [ ] Datums kies ik zelf, verspreid van 4 tot 19 nov 2026, met de volgorde van de taken in dit plan. Verdeling: Milan krijgt SUT-verkenning, scaffold, fixtures, factories, CI, catalogus-, auth- en admintests; Niek de student-, certificaat- en instructortests, bugrapporten van die tests en de eindcontrole; E2E samen. Het zijn plausibele datums, geen gemeten werksessies: pas ze aan waar ze niet kloppen met jullie echte werk.

## Taak 14: Eindcontrole

- [ ] `mvn test` lokaal én in CI groen op `main`, 3× na elkaar; geen afhankelijkheid van seed-data buiten de catalogus.
- [ ] `git shortlog -sn` toont beide leden; elke test heeft `@Author`.
- [ ] Geen wachtwoord, token of IP-adres in de repo (zoeken met `git grep`).
- [ ] Beide leden kunnen elke eigen test uitleggen en live aanpassen.

## Review Focus (randgevallen die de spec niet noemt)

- Parallelle runs en twee teamleden tegelijk: unieke `RunId` in elke titel/slug.
- Cleanup bij falende test: ook half aangemaakte cursussen verwijderen.
- Paginering via URL: pagina 0, -1, te groot, niet-numeriek.
- Keycloak-sessie verlopen tijdens lange E2E: `storageState` per test vernieuwen.
- PDF-download: `waitForDownload`, geen vaste `sleep`.

---

## Beslist

- Secret `QACADEMY_PASSWORD` bestaat; testen tegen team 1.
- `course_material/` in `.gitignore`.
- Rapport: Surefire-HTML + JUnit-XML (standaard tenzij je Allure wil).
- Logboekdatums bepaal ik (Taak 13).

## Risico's die je moet kennen

1. **Auteurschap Niek:** de opdracht eist dat elk teamlid zelf tests schrijft, kan uitleggen en live aanpast, en dat commits van beide leden zichtbaar zijn. Tests van Niek die ik schrijf, committen onder jouw git-identiteit tenzij Niek ze zelf committet. Aanbeveling: Niek leest zijn 8 stories door, voert ze uit, laat ze bewust falen en commit/pusht ze zelf (ik zet ze klaar op een eigen branch `niek/stories`). Anders vertrouw je op een claim in `@Author` en het logboek die de commit-historiek tegenspreekt.
2. **Gedeelde omgeving:** tests draaien tegen de echte server van team 1. Elke test maakt eigen data met een unieke run-id en ruimt op; een crash halverwege kan wel rommel achterlaten.
3. **Keycloak-setup:** als direct access grants uitstaan, wordt de API-setup omslachtiger (Taak 2 beslist).
4. **Bugs in de SUT:** sommige tests zullen rood zijn door echte bugs (BUG-001..004 zijn er al op API-niveau). De pipeline is dan rood, ook na afwerking; dat is volgens de rubric de bedoeling, maar "PR's enkel met groene pipeline" botst daarmee. Voorstel: bekende SUT-bugs krijgen een tag `known-bug` en lopen in een aparte, niet-blokkerende job.
