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
mvn test "-Dcucumber.filter.tags=@smoke"    # enkel de rooktest
```

Opties (system properties): `-Dappium.url=...` (standaard `http://127.0.0.1:4723`), `-Ddevice.udid=...` (standaard `emulator-5554`), `-Dapp.path=...` (standaard `apk/qacademy-team1.apk`).

Rapporten: `target/cucumber-reports/cucumber.html`, met `.json` en JUnit-`.xml` ernaast. Bij een falend scenario hangen een screenshot en de page source in het HTML-rapport.

## CI

[`.github/workflows/mobile-tests.yml`](../.github/workflows/mobile-tests.yml) start een Android 14-emulator (API 34, Pixel 6, KVM) op `ubuntu-latest`, installeert Appium 3.9.1 + UiAutomator2 8.7.3 en draait `mvn test`.

- **Triggers:** manueel (met een optionele tag-filter), bij een PR of push op `mobile-tests/`, en elke nacht om 04:00.
- **Falen:** een falend scenario laat de job falen.
- **Artifact `mobile-tests-report`:** het Cucumber-rapport, de Surefire-XML, screenshots en page source van falende scenario's, en de Appium-log.
- **Wachtwoord:** komt uit de secret `QACADEMY_PASSWORD`.

## Opbouw

```text
mobile-tests/
├── apk/qacademy-team1.apk
└── src/test/
    ├── java/be/pxl/qacademy/mobile/
    │   ├── RunCucumberTest.java   # JUnit Platform-suite die de features start
    │   ├── config/                # TestConfig (properties, wachtwoord uit env), Role
    │   ├── support/               # DriverFactory, Hooks, Waits, Network
    │   ├── screens/               # page objects per scherm
    │   └── steps/                 # step definitions
    └── resources/
        ├── junit-platform.properties
        └── features/              # .feature-bestanden per domein
```

- **Eén sessie per run** (`DriverFactory`). Vóór elk scenario zet `Hooks` het netwerk aan, wist de app-data (uitgelogd, geen toestemmingen) en start de app opnieuw. Elk scenario begint dus op het loginscherm.
- **Na elk scenario** staat het netwerk weer aan, ook als het scenario faalde.
- **Test-id's** zoeken we met `AppiumBy.id("login-submit")`. De app is gemaakt met Jetpack Compose, daarom staat `appium:disableIdLocatorAutocompletion` aan.
- **Geen `Thread.sleep`:** enkel expliciete waits via `Waits`.

## Afspraken

- Elke `.feature` krijgt een auteurstag (`@author-milan` of `@author-niek`) en een tag per user story (bv. `@M15`).
- Elk scenario maakt zijn eigen testdata aan (via de API) en ruimt die op.
