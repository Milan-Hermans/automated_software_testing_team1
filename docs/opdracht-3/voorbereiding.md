# PE 3: voorbereiding

Werkdocument voor de start van PE 3 (Appium + Cucumber op de QAcademy Android-app). De opdracht staat in [`assignment.md`](assignment.md), de rubric en de user stories staan in [`rubrics/`](rubrics/).

**Deadline: maandag 14 december 2026, 16:00** (Blackboard, zelfde moment als PE 4).

## Wat moet er minstens in

| Eis | Waar het vandaan komt |
|---|---|
| Java + Appium (UiAutomator2) + Cucumber op JUnit Platform, `mvn test` | opdracht › Vereisten |
| Page Object Model; Factory/Builder; driver-/sessiefixture met bekende begintoestand; eigen wait- en scroll-helpers; screenshot + page source bij falen | rubric › Design patterns (uitstekend) |
| ≥ 12 verschillende testen voor het team, **elk teamlid ≥ 5 eigen stories**, auteurschap zichtbaar (tags, `git blame`, PR's) | rubric › Test implementation |
| Netwerktest: wifi **en** mobiele data uit, duidelijke foutmelding, Retry na herstel; netwerk altijd terug aan (ook bij falen) | opdracht › Mobiele testaspecten A, story M13 |
| Gebaren: scrollen tot element **en** pull-to-refresh (de rubric vraagt "de twee gebaren" voor goed) | opdracht › B, rubric, story M19 |
| Een end-to-end scenario (vereist voor "goed") | rubric, voetnoot |
| Tests onafhankelijk; eigen data of unieke data; setup mag via de API | opdracht › Vereisten |
| Geen `Thread.sleep`, enkel expliciete waits; test-id's via `AppiumBy.id` | opdracht › Vereisten |
| `.github/workflows/mobile-tests.yml` met emulator; faalt bij falende tests; bewaart altijd XML/HTML-rapport + screenshots; secrets voor wachtwoord | rubric › Test execution, CI and Reporting |
| Bugrapport per falende test, met toestel/emulator, Android-versie en app-versie | opdracht, rubric |

## De app

| | |
|---|---|
| APK | `qacademy-team1.apk` (Blackboard-bijlage bij PE3, 12,3 MB) |
| Package / activity | `be.qacademy.mobile` / `.MainActivity` |
| UI | Jetpack Compose: capability `appium:disableIdLocatorAutocompletion=true` is verplicht, ook in Appium Inspector |
| Backend | `https://qacademya.duckdns.org/api`, Keycloak `https://qacademy-auth.duckdns.org` (client `qacademy-test-tools`), vast in de APK |
| Rollen | student, instructor (app); admin krijgt een melding; gast ziet de catalogus |

### Test-id's in de APK

Uit de dex-bestanden van de APK gehaald. Id's van lijstitems (per cursus of per student) worden waarschijnlijk dynamisch opgebouwd: die zoeken we met Appium Inspector op.

| Scherm | Test-id's |
|---|---|
| Login | `login-title`, `login-username`, `login-password`, `login-password-toggle`, `login-submit`, `login-error`, `login-info`, `login-loading`, `login-guest`, `login-version` |
| Navigatie | `nav-catalog`, `nav-subscriptions`, `nav-progress`, `nav-profile`, `nav-instructor-courses`, `topbar-title`, `topbar-back`, `guest-login`, `offline-banner` |
| Catalogus | `catalog-search`, `catalog-search-button`, `catalog-filter-toggle`, `catalog-list`, `catalog-result-count`, `catalog-load-more`, `catalog-end`, `catalog-empty`, `catalog-loading`, `catalog-error`, `catalog-more-error` |
| Filters | `filter-free`, `filter-upcoming`, `filter-max-price`, `filter-age`, `filter-apply`, `filter-reset` |
| Cursusdetail | `detail-title`, `detail-price`, `detail-dates`, `detail-location`, `detail-capacity`, `detail-min-age`, `detail-description`, `detail-modules-empty`, `detail-subscribe`, `detail-pay`, `detail-subscription-status`, `detail-login-to-subscribe`, `detail-not-student`, `detail-remind-me`, `detail-remind-status`, `detail-loading`, `detail-error`, `subscribe-result`, `subscribe-error` |
| Betalen | `pay-course-title`, `pay-amount`, `pay-method-wallet`, `pay-method-external`, `pay-confirm`, `pay-result`, `pay-error`, `pay-done` |
| My courses (student) | `subscriptions-list`, `subscriptions-empty`, `subscriptions-loading`, `subscriptions-error`, `subscriptions-message`, `cancel-dialog`, `cancel-dialog-text`, `cancel-dialog-confirm`, `cancel-dialog-dismiss` |
| Progress | `progress-tab-attendance`, `progress-tab-results`, `progress-tab-certificates`, `attendance-list`, `attendance-empty`, `attendance-error`, `results-list`, `results-empty`, `certificates-list`, `certificates-empty` |
| Profile | `profile-name`, `profile-username`, `profile-role`, `profile-server`, `profile-token-expiry`, `profile-version`, `profile-logout`, `unsupported-role-message`, `unsupported-logout` |
| Instructor | `instructor-courses`, `instructor-courses-list`, `instructor-courses-count`, `instructor-courses-empty`, `manage-tab-roster`, `manage-tab-attendance`, `manage-tab-results`, `roster-list`, `roster-count`, `roster-empty`, `attendance-mark-list`, `attendance-mark-empty`, `attendance-save`, `attendance-message`, `results-mark-list`, `results-mark-empty` |

## Wat we kunnen hergebruiken

- **Uit `web-tests/`:** `api/QAcademyApi`, `factories/` (CourseBuilder/CourseFactory/RunId) en `config/Role` + `TestConfig` voor setup via de API. Zelfde aanpak: unieke run-id, opruimen na de test.
- **Uit de labs van week 6-7 (VenueCalculator):** `pom.xml` (Appium java-client 10.1.1, Cucumber 7.20.1, JUnit 5.11.3, surefire 3.5.2), `DriverFactory` (één sessie per run, app herstarten per scenario) en het page-object-patroon. Staat in de OneDrive-cursusmap onder `Labs/Week 6 - Appium` en `Labs/Week 7 - Appium`.

## Voorstel structuur `mobile-tests/`

```text
mobile-tests/
├── README.md
├── pom.xml
├── apk/qacademy-team1.apk
└── src/test/
    ├── java/be/pxl/qacademy/mobile/
    │   ├── support/    # DriverFactory, Hooks (herstart, screenshot + page source bij falen, netwerk terug aan), Waits, Gestures, Network
    │   ├── api/        # API-client voor setup en opruimen (uit web-tests)
    │   ├── factories/  # CourseBuilder, testdata
    │   ├── screens/    # LoginScreen, CatalogScreen, CourseDetailScreen, PaymentScreen, ...
    │   ├── steps/      # step definitions per domein
    │   └── RunCucumberTest.java
    └── resources/
        ├── features/   # auth/, catalog/, student/, instructor/, mobile/ (netwerk, gebaren), e2e/
        └── junit-platform.properties
```

Auteurschap: elke `.feature` krijgt een tag `@author-milan` of `@author-niek`, plus een tag per story (`@M15`).

## Voorstel verdeling (≥ 5 stories per persoon)

Nog af te spreken. Een mogelijke verdeling die beide verplichte mobiele aspecten verdeelt:

| Milan | Niek |
|---|---|
| M1, M2, M4 (aanmelden) | M8, M9, M10 (catalogus) |
| M15, M16, M20 (inschrijven, betalen, annuleren) | M13 (netwerk) + M19 (pull-to-refresh) |
| M25, M27 (instructor) | M5, M11 (gast, detail; scrollen tot element) |
| | E2E: inschrijven (student) → aanwezigheid registreren (instructor) → zichtbaar bij student (M21) |

## Toolchain (Windows)

Geïnstalleerd op de laptop van Niek op 30 nov 2026. `JAVA_HOME`, `ANDROID_HOME` en `PATH` staan op gebruikersniveau.

| Onderdeel | Versie | Plaats |
|---|---|---|
| JDK | 21.0.1 | `~/.jdks/openjdk-21.0.1` (`JAVA_HOME`) |
| Maven | 3.9.16 | `~/tools/apache-maven-3.9.16` |
| Node.js | 22.14.0 | |
| Android SDK | cmdline-tools 23.0.0, platform-tools 37.0.3, build-tools 34.0.0, emulator 37.3.10, platform android-34 | `%LOCALAPPDATA%\Android\Sdk` (`ANDROID_HOME`) |
| Emulator (AVD) | `qacademy-api34`: Pixel 6, Android 14 (API 34), google_apis x86_64, WHPX-versnelling | |
| Appium | 3.9.1 met driver `uiautomator2@8.7.3` | `npm i -g` |
| Appium Inspector | 2026.11.6 | `~/tools/appium-inspector` (snelkoppeling in het Startmenu) |

Appium 4 vraagt Node 22.22+. Met Node 22.14 blijven we daarom op Appium 3.

Getest: de APK installeert via Appium. `login-title` ("QAcademy") en `login-version` ("Version 1.0.0") zijn te vinden met `AppiumBy.id` en `disableIdLocatorAutocompletion=true`.

**Let op:** de emulator stond bij de eerste start in vliegtuigmodus. De `Before`-hook zet dus best altijd vliegtuigmodus uit en wifi en data aan (`adb shell cmd connectivity airplane-mode disable`, `svc wifi enable`, `svc data enable`).

### Lokaal starten

```powershell
emulator -avd qacademy-api34 -no-snapshot-save -no-boot-anim   # terminal 1
appium                                                          # terminal 2
```

Appium Inspector: Remote Host `127.0.0.1`, poort `4723`, en deze capabilities:

```json
{
  "platformName": "Android",
  "appium:automationName": "UiAutomator2",
  "appium:udid": "emulator-5554",
  "appium:app": "C:/Users/snorr/IdeaProjects/automated_software_testing_team1/mobile-tests/apk/qacademy-team1.apk",
  "appium:appPackage": "be.qacademy.mobile",
  "appium:appActivity": ".MainActivity",
  "appium:disableIdLocatorAutocompletion": true
}
```

In CI gebruiken we `reactivecircus/android-emulator-runner` op `ubuntu-latest` (met KVM), Appium via npm.
