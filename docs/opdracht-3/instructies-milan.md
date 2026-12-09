# PE 3: instructies voor Milan

Alles wat je nodig hebt om je eigen user stories voor PE 3 (mobile testing) te schrijven, van installatie tot pull request. De opzet (Maven-project, driver, hooks, API-setup, CI-pipeline) staat al in `mobile-tests/`; jij voegt enkel je eigen stories toe.

**Deadline: maandag 14 december 2026, 16:00** (samen met PE 4).

## Wat moet jij doen (checklist)

- [ ] Toolchain installeren (stap 1) en de smoketest lokaal groen krijgen (stap 3)
- [ ] Minstens **5 eigen user stories** kiezen die nog vrij zijn (stap 4)
- [ ] Per story een `.feature` met `@author-milan` en de story-tag, plus je eigen step-klasse(n) en page objects (stap 5)
- [ ] Je scenario's lokaal groen, of `@known-bug` met een bugrapport als de app fout is (stap 6 en 7)
- [ ] Eigen branch, eigen commits, eigen PR naar `mobile-testing`; CI groen (stap 8)
- [ ] Je regels in [`logboek.md`](logboek.md) en je stories in het overzicht "wie schreef wat" van [`mobile-tests/README.md`](../../mobile-tests/README.md)

Waarom dit belangrijk is: de rubric (tab "Mobile Testing", zie [`rubrics/mobile-testing.md`](rubrics/mobile-testing.md)) geeft het cijfer voor Test implementation (60%) **per teamlid**, op basis van auteurschap (`@author`-tags, `git blame`, PR's) en de verdediging. Voor "goed": samen minstens 12 verschillende tests, elk teamlid minstens 5 eigen stories, netwerktest en twee gebaren stabiel, en een end-to-end scenario. Netwerktest, gebaren en het end-to-end scenario heeft Niek al; jouw 5 stories zijn wat nog ontbreekt.

## Stap 1: installeren (Windows)

| Wat | Hoe |
|---|---|
| Java 21 | Bv. via IntelliJ (File > Project Structure > SDKs > Download JDK, versie 21) of `winget install EclipseAdoptium.Temurin.21.JDK`. Zet `JAVA_HOME` op die map. |
| Maven 3.9 | Download `apache-maven-3.9.x-bin.zip` van maven.apache.org, uitpakken, de `bin`-map in je `PATH`. |
| Node.js 22 | nodejs.org (LTS 22). Nodig voor Appium. |
| Android SDK | Android Studio installeren, of enkel de "command line tools" van developer.android.com. Zet `ANDROID_HOME` op de SDK-map en zet `platform-tools`, `emulator` en `cmdline-tools\latest\bin` in je `PATH`. |
| SDK-pakketten | `sdkmanager "platform-tools" "emulator" "platforms;android-34" "build-tools;34.0.0" "system-images;android-34;google_apis;x86_64"` (aanvaard de licenties met `sdkmanager --licenses`). `build-tools` is nodig: zonder `apksigner` start Appium niet. |
| Emulator | `avdmanager create avd -n qacademy-api34 -k "system-images;android-34;google_apis;x86_64" -d pixel_6`. Zelfde toestel als bij Niek en in CI. |
| Appium | `npm i -g appium@3.9.1` en `appium driver install uiautomator2@8.7.3`. Niet Appium 4: dat vraagt Node 22.22 of nieuwer. |
| Appium Inspector | Download "Appium-Inspector-...-win-x64.zip" van github.com/appium/appium-inspector/releases. |
| Wachtwoord | Env `QACADEMY_PASSWORD` met het wachtwoord van de testaccounts (staat in de PE1-opdracht). Het staat **nooit** in de repository. |

Wachtwoord zetten zonder het te tonen (PowerShell):

```powershell
$p = Read-Host 'Wachtwoord testaccounts' -AsSecureString; [Environment]::SetEnvironmentVariable('QACADEMY_PASSWORD', [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($p)), 'User')
```

Controle: `emulator -accel-check` moet zeggen dat WHPX (of HAXM) bruikbaar is; zonder versnelling is de emulator te traag.

## Stap 2: branch maken

```powershell
git fetch
git switch mobile-testing
git pull
git switch -c mobile-stories-milan
```

Zolang PR #6 (`mobile-testing`) niet in `main` zit, maak je je PR naar `mobile-testing`. Werk met kleine commits per story, onder je eigen naam (`git config user.name` / `user.email`).

## Stap 3: lokaal draaien

```powershell
emulator -avd qacademy-api34 -no-snapshot-save -no-boot-anim   # terminal 1, wacht tot het toestel opgestart is
appium                                                          # terminal 2
cd mobile-tests
mvn test "-Dcucumber.filter.tags=@smoke"                        # smoketest: moet groen zijn
mvn test "-Dcucumber.filter.tags=@author-milan"                 # enkel jouw scenario's
```

Rapport: `mobile-tests/target/cucumber-reports/cucumber.html`. Bij een falend scenario staan daar een screenshot en de page source, en ook in `target/screenshots/`.

## Stap 4: stories kiezen

Alle stories: [`rubrics/user-stories-mobile.md`](rubrics/user-stories-mobile.md). Al bezet:

| Story | Wie | Feature |
|---|---|---|
| M5 gast | Niek | `features/catalog/guest.feature` |
| M8 bladeren | Niek | `features/catalog/browse.feature` |
| M9 zoeken | Niek | `features/catalog/search.feature` |
| M11 detail (+ scrollen) | Niek | `features/catalog/course-detail.feature` |
| M13 offline (netwerktest) | Niek | `features/mobile/offline.feature` |
| M19 My courses (+ pull-to-refresh) | Niek | `features/student/my-courses-refresh.feature` |
| End-to-end: inschrijven → aanwezigheid → student ziet het | Niek | `features/e2e/` |

Nog vrij: M1-M4, M6, M7, M10, M12, M14-M18, M20-M29. Een voorstel dat goed aansluit bij wat er al bestaat:

| Story | Wat je nodig hebt |
|---|---|
| M1 inloggen, M2 foutmeldingen bij inloggen | `LoginScreen` bestaat al (`enterCredentials`, `submit`, `error()`) |
| M4 uitloggen | Nieuw page object `ProfileScreen` (`profile-name`, `profile-logout`, ...) |
| M6 admin ziet een melding | `I am logged in as admin` bestaat; id's `unsupported-role-message`, `unsupported-logout` |
| M15 gratis inschrijven, M16 betalen, M20 annuleren | Cursus via de API; detail-id's `detail-subscribe`, `subscribe-result`, `pay-*`, `subscription-cancel-<slug>`, `cancel-dialog-*` |
| M24 student ziet enkel zijn tabs, M29 instructor blijft binnen zijn rol | `BottomNav.visibleTabs()` bestaat al; detail-id `detail-not-student` |
| M25 eigen cursussen, M28 examenresultaat | Instructor-schermen; een cursus via de API krijgt standaard `instructor.test` als docent |

Spreek met Niek af welke je neemt, zodat jullie niet hetzelfde testen. Elke story moet echt iets anders testen dan de bestaande scenario's.

## Stap 5: een story schrijven

Kijk als voorbeeld naar `features/catalog/guest.feature` met `steps/CatalogSteps.java` en `screens/CatalogScreen.java`. Per story:

1. **Feature** onder `mobile-tests/src/test/resources/features/<domein>/`, bv. `features/student/subscribe-free.feature`. Bovenaan de tags `@author-milan @M15`, dan `Feature: M15 - ...` met de acceptatiecriteria uit de story als korte beschrijving. Schrijf de scenario's in het Engels (zoals de bestaande), titels mogen Nederlands.
2. **Stappen**: eerst de bestaande stappen hergebruiken (tabel hieronder). Nieuwe stappen in een eigen klasse per domein in `steps/`, bv. `SubscriptionSteps`, met `Auteur: Milan` in de Javadoc. Geen locators in de stappen: die horen in een page object.
3. **Page object** per scherm in `screens/`, met test-id's als constanten en methodes zoals `subscribe()` of `status()`. Wachten via `Waits`, scrollen via `Gestures`.
4. **Testdata** via de API: `Given a published free course exists`. Nooit een bestaande demo-cursus gebruiken om in te schrijven of te wijzigen, en nooit rekenen op een positie in een lijst.
5. **Assertions** op de exacte teksten uit de story (bv. "You are subscribed.", "Course has reached capacity").

Een step-klasse die testdata nodig heeft:

```java
/** Inschrijven als student (M15, M16, M20). Auteur: Milan. */
public class SubscriptionSteps {

	private final TestData testData;

	public SubscriptionSteps(TestData testData) {   // PicoContainer: dezelfde TestData als de andere stappen van dit scenario
		this.testData = testData;
	}

	// testData.lastCourse()      -> id, titel, slug, modules van de cursus uit "a published ... course exists"
	// testData.lastCourseSpec()  -> prijs, datums, omschrijving
	// testData.api()             -> QAcademyApi: subscribe, subscriptionsOf, markAttendance, recordExamResult, ...
}
```

## Stap 6: falende scenario's

- **Fout in je test** (verkeerde id, timing): oplossen. Bekijk het screenshot en de page source in het rapport, of verken het scherm met Appium Inspector.
- **Fout in de app** (de app doet niet wat de story zegt): het scenario blijft de story volgen en krijgt `@known-bug`, met een comment `# MOB-BUG-00x (bug-reports/): ...`. De pipeline slaat `@known-bug` standaard over.

## Stap 7: bugrapport

Per bug een bestand `bug-reports/MOB-BUG-00x-<korte-titel>.md` volgens [`MOB-BUG-template.md`](../../bug-reports/MOB-BUG-template.md): stappen, verwacht vs. werkelijk, ernst, bewijs (screenshot in `bug-reports/images/`), toestel (Pixel 6-emulator), Android 14 (API 34) en app-versie 1.0.0. Voeg een rij toe aan de tabel "Mobiel" in [`bug-reports/README.md`](../../bug-reports/README.md). Voorbeeld: [`MOB-BUG-001`](../../bug-reports/MOB-BUG-001-retry-na-offline-zoeken-toont-geen-resultaat.md). Kijk eerst of de bug al bestaat (ook bij de API- en web-bugs).

## Stap 8: pull request

```powershell
git add mobile-tests docs bug-reports
git commit -m "PE 3: M15 gratis inschrijven"
git push -u origin mobile-stories-milan
```

Open een PR van `mobile-stories-milan` naar `mobile-testing`. De pipeline "Mobile tests (Appium)" draait automatisch (± 10 minuten). Is ze rood, download dan het artifact `mobile-tests-report`: daarin zitten het Cucumber-rapport, screenshots, page source en de Appium-log. Vul daarna [`logboek.md`](logboek.md) aan (datum, Milan, wat je deed).

## Naslag: wat er al bestaat

### Gedeelde stappen (`steps/CommonSteps.java`)

| Stap | Wat |
|---|---|
| `Given I am logged in as student` | Inloggen via de UI. Rollen: `student`, `second student`, `third student`, `instructor`, `admin`. Wacht op het startscherm van die rol. |
| `Given I browse the catalog as a guest` | Naar de catalogus als gast. |
| `Given a published free course exists` | Cursus via de API, opgeruimd na het scenario. Types: `free`, `paid`, `hard-cap` (1 plaats), `waitlist` (1 plaats). |
| `Given the student is subscribed to this course` | Inschrijving via de API (betaalde cursus: meteen betaald). Werkt met elke rol hierboven. |
| `When I open the My courses tab` | Tabs: `Catalog`, `My courses`, `Progress`, `Profile` (My courses kiest zelf de student- of instructorvariant). |
| `When the device loses its connection` / `When the connection is restored` | Wifi en data uit / aan. |

Ook herbruikbaar uit Niek's stappen: `When I search the catalog for this course` en `When I open this course` (opent het detail van de laatst aangemaakte cursus).

### Page objects (`screens/`)

| Klasse | Belangrijkste methodes |
|---|---|
| `LoginScreen` | `enterCredentials`, `submit`, `loginAs(Role)`, `browseAsGuest`, `error()` |
| `BottomNav` | `open(Tab)`, `visibleTabs()` |
| `TopBar` | `title()`, `hasLoginButton()`, `offlineBanner()` |
| `CatalogScreen` | `search`, `openCourse(slug)`, `totalCount()`, `visibleTitles()`, `errorMessage()`, `retry()` |
| `CourseDetailScreen` | `title()`, `price()`, `capacity()`, `module(n)`, `hasSubscribeButton()`, `back()` |
| `MyCoursesScreen` | `contains(slug)`, `status(slug)`, `pullToRefresh()` |

### Helpers (`support/`)

- `Waits`: `visible(id)`, `clickable(id)`, `gone(id)`, `anyVisible(ids...)`, `isPresent(id)`. Nooit `Thread.sleep` (de rubric straft vaste sleeps af).
- `Gestures`: `scrollDownTo(lijst, id)`, `scrollScreenDownTo(id)` (schermen zonder lijst-id, zoals het detail), `pullToRefresh(lijst)`.
- `Hooks`: vóór elk scenario netwerk aan, app-data wissen en de app herstarten tot het loginscherm er staat (elk scenario begint uitgelogd). Na elk scenario screenshot + page source bij falen, netwerk terug aan, testdata opruimen.

### Test-id's

De volledige lijst per scherm staat in [`voorbereiding.md`](voorbereiding.md#test-ids-in-de-apk). Id's van lijstitems bevatten de slug of het id van het item:

| Scherm | Id's per item |
|---|---|
| Catalogus | `course-card-<slug>`, `course-title-<slug>`, `course-price-<slug>`, `course-open-<slug>` |
| Detail | `module-item-1`, `module-item-2`, ... |
| My courses (student) | `subscription-item-<slug>`, `subscription-status-<slug>`, `subscription-open-<slug>`, `subscription-pay-<slug>`, `subscription-cancel-<slug>` |
| Progress › Attendance | `attendance-row-<id>`, `attendance-title-<id>`, `attendance-status-<id>` |

Andere item-id's (bv. instructorschermen) kijk je na met Appium Inspector: Remote Host `127.0.0.1`, poort `4723`, capabilities in [`voorbereiding.md`](voorbereiding.md#lokaal-starten). Vergeet `appium:disableIdLocatorAutocompletion: true` niet.

Teksten die de app toont: "Catalog (guest)", "Log in to subscribe", "No courses match your search.", "End of list", "You are offline", "No connection. Check your network and try again.", statussen "Confirmed", "Payment pending", "On waitlist", "Cancelled".

## Valkuilen die we al tegenkwamen

- **Jetpack Compose:** `AppiumBy.id("login-submit")`, zonder pakketnaam. Dat werkt dankzij `appium:disableIdLocatorAutocompletion` (staat al in `DriverFactory`).
- **Scrollen:** de returnwaarde van `mobile: scrollGesture` ("kan nog verder") is onbetrouwbaar bij Compose-lijsten. Gebruik `Gestures`, die kijkt of het scherm nog verandert.
- **Lijsten laden enkel wat in beeld is:** een item onderaan bestaat pas in de UI-boom na scrollen. Gebruik `Gestures.scrollDownTo`.
- **Gedeelde server:** andere tests en pipelines maken tegelijk cursussen aan. Test nooit op "de eerste cursus in de lijst" of op het totaal van de hele catalogus; zoek op je eigen, unieke cursus (zie `browse.feature`, dat een eigen reeks cursussen gebruikt).
- **student.fresh heeft veel oude inschrijvingen** van de web-tests. Zoek je eigen inschrijving op slug, niet op positie.
- **Emulator:** start hem vóór Appium en wacht tot hij volledig opgestart is. Een koude emulator heeft soms meer tijd nodig; de timeouts in `DriverFactory` en `Hooks` vangen dat op.
