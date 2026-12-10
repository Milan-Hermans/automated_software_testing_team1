# Mobile tests (PE 3)

End-to-end tests van de QAcademy Android-app met Appium (UiAutomator2) en Cucumber op het JUnit Platform. De app draait op een emulator, tegen de echte backend en Keycloak van team 1. Opdracht, rubric en user stories staan in [`docs/opdracht-3/`](../docs/opdracht-3/).

## Vereisten

- Java 21, Maven 3.9
- Android SDK met een emulator (bij ons: AVD `qacademy-api34`, Pixel 6, Android 14)
- Appium 3 met de `uiautomator2`-driver: `npm i -g appium@3.9.1` en `appium driver install uiautomator2@8.7.3`
- Env `QACADEMY_PASSWORD` met het wachtwoord van de testaccounts

## Draaien

```powershell
emulator -avd qacademy-api34 -no-snapshot-save -no-boot-anim   # terminal 1
appium                                                          # terminal 2
cd mobile-tests
mvn test                                    # alle scenario's
mvn test "-Dcucumber.filter.tags=@smoke"    # enkel de smoketest
```

Opties (system properties): `-Dappium.url=...` (standaard `http://127.0.0.1:4723`), `-Ddevice.udid=...` (standaard `emulator-5554`), `-Dapp.path=...` (standaard `apk/qacademy-team1.apk`).

Rapporten: `target/cucumber-reports/cucumber.html`, met `.json` en JUnit-`.xml` ernaast. Bij een falend scenario hangen een screenshot en de page source in het HTML-rapport.

## CI

[`.github/workflows/mobile-tests.yml`](../.github/workflows/mobile-tests.yml) start een Android 14-emulator (API 34, Pixel 6, KVM) op `ubuntu-latest`, installeert Appium 3.9.1 + UiAutomator2 8.7.3 en draait `mvn test`.

- **Triggers:** manueel (met een optionele tag-filter), bij een PR of push op `mobile-tests/`, en elke nacht om 04:00.
- **Twee rondes** na elkaar op dezelfde emulatorconfiguratie: *stabiel* (alles behalve `@known-bug`) is de poort en moet groen zijn; *bekende-bugs* (`@known-bug`) draait apart en blokkeert niet: rood is daar verwacht. De Summary toont per falend `@known-bug`-scenario een link naar het bugrapport (koppeling in [`known-bugs.json`](known-bugs.json)). Met een eigen tag-invoer (bv. `@smoke`) draait enkel die ene, blokkerende ronde.
- **Falen:** een falend scenario in de stabiele ronde laat de job falen.
- **Artifacts `mobile-tests-report-stabiel` en `mobile-tests-report-bekende-bugs`:** het Cucumber-rapport, de Surefire-XML, screenshots en page source van falende scenario's, en de Appium-log. Het Appium-log bevat alles wat getypt wordt; vóór het bewaren vervangt [`redact-secrets.py`](../.github/scripts/redact-secrets.py) het wachtwoord en tokens door `***`.
- **URL's:** de API-setup gebruikt `vars.BASE_URL` en `vars.KEYCLOAK_URL` (repository variables), met de server van team 1 als terugvalwaarde.
- **Wachtwoord:** komt uit de secret `QACADEMY_PASSWORD`.

## Opbouw

```text
mobile-tests/
├── apk/qacademy-team1.apk
└── src/test/
    ├── java/be/pxl/qacademy/mobile/
    │   ├── RunCucumberTest.java   # JUnit Platform-suite die de features start
    │   ├── config/                # TestConfig (properties, wachtwoord uit env), Role
    │   ├── api/                   # QAcademyApi: setup en opruimen via de REST API (uit web-tests)
    │   ├── factories/             # CourseBuilder, CourseFactory, CourseSpec, RunId
    │   ├── support/               # DriverFactory, Hooks, TestData, Waits, Gestures, Network
    │   ├── screens/               # page objects per scherm (LoginScreen, BottomNav, ...)
    │   └── steps/                 # CommonSteps (gedeeld) + step-klassen per domein
    └── resources/
        ├── junit-platform.properties
        └── features/              # .feature-bestanden per domein
```

- **Eén sessie per run** (`DriverFactory`). Vóór elk scenario zet `Hooks` het netwerk aan, wist de app-data (uitgelogd, geen toestemmingen) en start de app opnieuw. Elk scenario begint dus op het loginscherm.
- **Na elk scenario** staat het netwerk weer aan, ook als het scenario faalde.
- **Test-id's** zoeken we met `AppiumBy.id("login-submit")`. De app is gemaakt met Jetpack Compose, daarom staat `appium:disableIdLocatorAutocompletion` aan.
- **Geen `Thread.sleep`:** enkel expliciete waits via `Waits`.
- **Testdata per scenario:** `TestData` maakt cursussen en gebruikers aan via de API (titel met unieke run-id, `M ...`; nieuwe gebruikers met een unieke gebruikersnaam en een realistische naam van Datafaker) en ruimt ze na het scenario op, ook als het faalt. PicoContainer geeft per scenario dezelfde `TestData` aan `Hooks` en aan elke step-klasse die ze in haar constructor vraagt.
- **Gebaren (`Gestures`):** `scrollDownTo(container, target)` scrolt tot een element zichtbaar is, `pullToRefresh(container)` sleept de lijst vanaf bovenaan naar beneden. Ze gebruiken `mobile: scrollGesture` en `mobile: dragGesture`, die werken met Compose-lijsten.
- **Systeemdialogen:** op een trage emulator kan Android "... isn't responding" tonen. De `Before`-hook klikt dan op "Wait", en de pipeline zet `hide_error_dialogs` aan.

### Gedeelde stappen (`CommonSteps`)

| Stap | Wat |
|---|---|
| `Given I am logged in as student` | Inloggen via de UI. Rollen: `student`, `second student`, `third student`, `instructor`, `admin`. Wacht op het startscherm van die rol. |
| `Given I browse the catalog as a guest` | Via "Browse catalog as guest" naar de catalogus. |
| `Given a published free course exists` | Cursus via de API, opgeruimd na het scenario. Types: `free`, `paid`, `hard-cap` (1 plaats), `waitlist` (1 plaats). |
| `When I open the My courses tab` | Tabs: `Catalog`, `My courses`, `Progress`, `Profile`. |
| `When the device loses its connection` / `When the connection is restored` | Wifi en data uit / aan (vliegtuigmodus uit). |

Een eigen step-klasse die testdata nodig heeft, vraagt `TestData` in de constructor; `testData.lastCourse()` geeft de cursus van de stap hierboven.

## Afspraken

- Elke `.feature` krijgt een auteurstag (`@author-milan` of `@author-niek`) en een tag per user story (bv. `@M15`).
- Elk scenario maakt zijn eigen testdata aan (via de API) en ruimt die op.

## Wie schreef wat

Elke `.feature` heeft een auteurstag; `mvn test "-Dcucumber.filter.tags=@author-niek"` draait de scenario's van één persoon. Instructies om een story toe te voegen: [`docs/opdracht-3/instructies-milan.md`](../docs/opdracht-3/instructies-milan.md).

| Story | Feature | Auteur |
|---|---|---|
| M1 inloggen | `features/auth/login.feature` | Milan |
| M2 foutmeldingen bij inloggen | `features/auth/login-errors.feature` | Milan |
| M3 wachtwoord tonen | `features/auth/login-show-hide.feature` | Milan |
| M4 uitloggen | `features/auth/logout.feature` | Milan |
| M6 melding voor admin | `features/auth/admin.feature` | Milan |
| M24 student ziet enkel de studenten-tabs | `features/auth/role-student.feature` | Milan |
| M29 instructor binnen zijn rol: enkel My courses en Profile, op een cursusdetail "Only students can subscribe to courses." (andermans cursus: op API-niveau, TC-14) | `features/auth/role-instructor.feature` | Milan |
| M14 cursus openen via een link `qacademy://course/<id>`, ook als gast; onbestaand id → "Course not found" met Retry | `features/catalog/deep-link.feature` | Milan |
| End-to-end: examenresultaat registreren met validatie (M28), resultaat bekijken (M21), certificaat met modules en instructor, PDF downloaden (M22), geen certificaat zonder geslaagd examen | `features/e2e/result-certificate-flow.feature` | Milan |
| M5 catalogus als gast | `features/catalog/guest.feature` | Niek |
| M8 bladeren | `features/catalog/browse.feature` | Niek |
| M9 zoeken | `features/catalog/search.feature` | Niek |
| M11 cursusdetail, scrollen tot een module (gebaar) | `features/catalog/course-detail.feature` | Niek |
| M13 offline: foutmelding en herstel (netwerktest) | `features/mobile/offline.feature` | Niek |
| M19 My courses, pull-to-refresh (gebaar) | `features/student/my-courses-refresh.feature` | Niek |
| End-to-end: inschrijven (M15), aanwezigheid registreren (M27), zichtbaar bij de student (M21) | `features/e2e/attendance-flow.feature` | Niek |
| Smoketest: app start, scrollen als gast | `features/smoke/app-start.feature` | Niek |
