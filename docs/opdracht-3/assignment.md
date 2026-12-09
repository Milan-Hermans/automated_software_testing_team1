# PE3: Mobile testing

_Bron: Blackboard, Evaluaties › Permanente Evaluatie (60%) › Deel 3: Mobile testing (15%). Uitgelezen op 30 nov 2026. **Deadline: maandag 14 december 2026, 16:00.**_

#### **Doel** 

Na het testen van de **API** (deel 1) en de **web interface** (deel 2) test je in deel 3 de **Android-app van QAcademy** met **Appium**, end-to-end: via de app op een emulator, tegen de echte backend, de echte database en de echte Keycloak (geen mocks). 

Een mobiele app is geen verkleinde website. Naast de functionaliteit zelf test je dingen die typisch zijn voor een toestel. Twee daarvan zijn verplicht: een **wegvallende verbinding** en **gebaren** (gestures). Daarom moet je naast user stories ook die **mobiele testaspecten** dekken (zie verder). 

De app is er voor **twee rollen**: 

- **Student**: cursussen zoeken, inschrijven, betalen, annuleren, aanwezigheid/resultaten bekijken, certificaat downloaden. 

- **Instructor**: zijn cursussen en deelnemers bekijken, aanwezigheid en examenresultaten registreren. 

De **admin** gebruikt enkel de webapplicatie (de app toont een melding). Een **gast** (niet ingelogd) kan de catalogus bekijken. 

#### **Vereisten** 

 Schrijf je testen in **Java** met **Appium** (Java client, UiAutomator2-driver) en **Cucumber** (Gherkin-scenario's in `.feature`-bestanden, uitgevoerd via het JUnit Platform). Een andere taal kan na overleg met de docent. 

- Pas het **Page Object Model** toe. 

- De volledige suite draait vanaf de **command line** (`mvn test` of gelijkwaardig) op een **emulator**, en wordt automatisch uitgevoerd in een **CI-pipeline** (zie Continuous Integration). 

- Je werkt in je **bestaande repository** (mono-repo van deel 1 en 2), in een nieuwe map `mobile-tests/`. 

- Tests zijn **onafhankelijk** en herhaalbaar. Elke test zorgt voor zijn eigen testdata en ruimt op, of gebruikt unieke data. Omdat je app-staat (ingelogd, scherm, gedownloade bestanden) mee verandert, start elke test vanuit een **bekende toestand** (bv. app herstarten, inloggen via een helper). 

- Gebruik de **test-id's** van de app, te vinden met Appium Inspector. Geen vaste `Thread.sleep`; gebruik expliciete waits. 

- Setup voor een test mag via de API. 

- Rapporteer gevonden bugs in een bugrapport (zie rubrics). Vermeld toestel/emulator, Android-versie en app-versie. 

**Rubrics:** zie [rubrics](https://docs.google.com/spreadsheets/d/1wabGt8lVW0Q-ohVcPIkAHB0eQVL9ihDfg33ARVYdnkM/edit?usp=sharing%EF%BB%BF)  tab "Mobile Testing". 

#### **Functionaliteit (user stories)** 

**Elk teamlid schrijft testen voor minstens 5 eigen user stories.** 

Zie [User stories Mobile](https://docs.google.com/spreadsheets/d/1wabGt8lVW0Q-ohVcPIkAHB0eQVL9ihDfg33ARVYdnkM/edit?usp=sharing%EF%BB%BF) 

**Mobiele testaspecten** 

Schrijf testen voor onderstaande aspecten. 

**A. Netwerk: de backend is niet bereikbaar** 

Schakel in je test de verbinding van het toestel uit (**wifi én mobiele data**, anders blijft de emulator online) en controleer: 

- de gebruiker krijgt een duidelijke **foutmelding **(niet enkel een lege lijst of een eindeloze lader); 

- na het herstellen van de verbinding kan de gebruiker **opnieuw proberen** en verschijnen de gegevens. 

Zet het netwerk **altijd **terug aan, ook als de test faalt. Anders sleept één falende test alle volgende mee. 

**B. Gebaren: kies er minstens 1** 

**Scrollen** tot een element: Een element dat buiten beeld staat, wordt gevonden en kan bediend worden. 

**Pull-to-refresh:** De getoonde gegevens zijn echt vernieuwd (wijzig eerst iets, bv. via de API, en controleer dat de wijziging verschijnt). 

#### **Repository (mono-repo)** 

Voeg `mobile-tests/` toe aan de bestaande structuur: 

<repo>/ 

├── README.md 

├── .github/workflows/ 

│   ├── api-tests.yml 

│   ├── web-tests.yml 

│   └── mobile-tests.yml        # nieuw 

├── api-tests/ 

├── web-tests/ 

├── mobile-tests/               # nieuw: Appium 

│   ├── README.md 

│   ├── apk/                    # de APK van je team (of: download in de pipeline) 

│   └── src/test/java/...       # screens/, steps/, support/ + resources/features/ 

└── bug-reports/ 

Dezelfde regels als in deel 2. 

#### **Continuous Integration** 

Bouw een derde pipeline `mobile-tests.yml` met **GitHub Actions**.  

#### **Deliverables** 

De bijgewerkte repository uit de vorige opdrachten. 

#### **Belangrijke opmerkingen** 

A. Loop je vast door een probleem met de SUT, of blokkeert een bug het verdere testen? Stuur snel een bericht naar de docent met een duidelijke beschrijving en foutmeldingen. 

B. Voeg deze capability toe, anders vindt AppiumBy.id(...) niets: 

**options.amend("appium:disableIdLocatorAutocompletion", true);** 

Waarom? Appium plakt normaal zelf de pakketnaam voor een id (be.qacademy.mobile:id/login-submit). Deze app is gemaakt met Jetpack Compose, en daar is de id gewoon login-submit. Met deze capability zoekt Appium exact wat je opgeeft. Gebruik je Appium Inspector, voeg ze dan ook daar toe! 

**Voorbeeld: capabilities** 

UiAutomator2Options options = new UiAutomator2Options() 

    .setAppPackage("be.qacademy.mobile") 

    .setAppActivity(".MainActivity"); 

options.amend("appium:disableIdLocatorAutocompletion", true); 

AndroidDriver driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options); 

`qacademy-team2.apk` (bijlage op Blackboard, niet gedownload: is voor team 2) 

`qacademy-team1.apk` (bijlage op Blackboard; team1-APK staat in deze map)
