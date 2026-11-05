Doel
Als tester ben je verantwoordelijk voor het grondig testen van QAcademy, een platform waarop cursussen worden aangeboden en gevolgd. In deze opdracht test je de web interface met Playwright, end-to-end: via de browser, tegen de echte backend, de echte database en de echte Keycloak.



De toepassing bestaat uit:

Onderdeel

Technologie

Frontend

Angular (Bootstrap)

Backend

Spring Boot REST API (+ Swagger)

Database

PostgreSQL

Authenticatie

Keycloak (OpenID Connect)



SUT: QAcademy


         

 Team 1

 Team 2

         Frontend

https://qacademya.duckdns.org

https://qacademyb.duckdns.org

         API

https://qacademya.duckdns.org/api

https://qacademyb.duckdns.org/api

         Swagger documentatie

https://qacademya.duckdns.org/swagger-ui.html

https://qacademyb.duckdns.org/swagger-ui.html

         Keycloak

https://qacademy-auth.duckdns.org

https://qacademy-auth.duckdns.org

Er zijn drie rollen: student, instructor (docent) en admin. Zie PE1 voor de gebruikers en hun rol.



Vereisten
Schrijf je tests in Java met Playwright for Java. Je mag een andere taal gebruiken, maar dan volg je de coding guidelines van die taal.
De volledige test suite moet vanaf de command line draaien (mvn test of gelijkwaardig) en wordt automatisch uitgevoerd in een CI-pipeline (zie Continuous Integration). CI is een onderdeel van deze opdracht.
Je werkt in de bestaande repository met de API-tests (zie Repository).
Tests zijn onafhankelijk van elkaar en herhaalbaar: elke test zorgt zelf voor zijn testdata en ruimt die op, of werkt met unieke data (bv. unieke slug per run).
Maak je eigen cursussen aan. Gebruik de demo-cursussen uit de database enkel voor tests die de catalogus lezen (filteren, bladeren, detail). Alle tests die inschrijven, aanwezigheid, resultaten of certificaten raken, maken eerst een eigen cursus aan (titel/slug met unieke run-id), wijzen instructor.test (of alternatief) als docent toe, publiceren ze, en ruimen op (annuleren/verwijderen). Zo storen teamleden en pipelines elkaar niet en bestaat er geen afhankelijkheid van seed-data.
Je testen mogen setup doen via de API (bv. een cursus aanmaken met een admin-token).
Rapporteer alle gevonden bugs in een bugrapport. Ook de bugs met lage prioriteit die esthetisch zijn mag je rapporteren.


Rubrics: zie rubrics  tab "Web Testing".



Testgebruikers


Gebruikersnaam

Rol

Wachtwoord

admin.test

admin

(niet in de repository, zie Blackboard)

instructor.test

instructor

(niet in de repository, zie Blackboard)

student.fresh

student

(niet in de repository, zie Blackboard)

student.second

student

(niet in de repository, zie Blackboard)

student.third

student

(niet in de repository, zie Blackboard)

De admin kan extra studenten en instructeurs aanmaken (Admin → Users). Via Admin → Reset test data wis je alle inschrijvingen, betalingen, aanwezigheden en examenresultaten van je team (cursussen en gebruikers blijven).



Functionaliteit (user stories)
Elk teamlid schrijft testen voor minstens 8 eigen user stories (zie Individuele bijdrage). Onderstaande lijst is een leidraad; je mag eigen user stories toevoegen.

Catalogus (anoniem)

Als bezoeker bekijk ik de gepubliceerde cursussen.
Als bezoeker filter ik op zoekterm, prijs (min/max), gratis, leeftijd en "upcoming" (ook gecombineerd, ook zonder resultaat, ook ongeldige grenswaarden).
Als bezoeker blader ik door de pagina's van de catalogus.
Als bezoeker bekijk ik het detail van een cursus, inclusief modules.
Authenticatie en autorisatie

Als gebruiker log ik in en uit via Keycloak (geldige én ongeldige credentials).
Als student zie ik geen admin- of instructor-functionaliteit; als ik die URL's rechtstreeks open, krijg ik geen toegang.
Als instructor zie ik geen admin-functionaliteit.
Student

Als student schrijf ik me in voor een cursus (betaalde en gratis).
Als student zie ik mijn inschrijvingen, mijn aanwezigheden en mijn examenresultaten.
Als student kan ik me niet inschrijven voor een volle cursus (HARD_CAP) of kom ik op de wachtlijst (WAITLIST).
Als student kan ik een inschrijving annuleren; een vrijgekomen plaats gaat naar de wachtlijst (bij WAITLIST).
Certificaten

        1 . Als geslaagde student zie ik mijn certificaat en download ik het als PDF (cursus, modules, instructor, score); bij een niet-geslaagd examen is er geen certificaat.

Instructor

Als instructor zie ik enkel de cursussen waaraan ik ben toegewezen (pagina My courses).
Als instructor bekijk ik de inschrijvingen van mijn cursus; e-mailadressen van studenten zijn niet zichtbaar.
Als instructor registreer ik aanwezigheid en examenresultaten van mijn cursus, en niet die van andermans cursus.
Admin

Als admin beheer ik cursussen (aanmaken, wijzigen, publiceren, annuleren, verwijderen) en modules.
Als admin beheer ik locaties en gebruikers (aanmaken van student/instructor, nooit een admin).


End-to-end scenario


Naast de losse user stories lever je één groot scenario op dat de levenscyclus van een cursus volledig doorloopt:

Admin maakt een cursus aan met 2 modules, een locatie, start- en einddatum, een instructor en maximum 2 deelnemers, en publiceert ze.
Twee studenten schrijven zich in (een derde student kan zich niet meer inschrijven).
De instructor ziet de cursus onder My courses, bekijkt de inschrijvingen en registreert de aanwezigheid van beide studenten.
De instructor registreert het eindresultaat van beide studenten.
Elke student ziet zijn aanwezigheid en zijn resultaat.
Elke student die geslaagd is, downloadt zijn certificaat (pagina My certificates, PDF). Controleer dat de PDF de naam van de cursus, de modules, de naam van de instructor en de score bevat.
Negatief: een student die niet geslaagd is, ziet geen certificaat en kan er geen downloaden.
Repository (mono-repo)
Je werkt verder in de repository waarin je al je API-tests hebt. De volledige TAS staat zo op één plaats, en je kan het in één keer presenteren. Gebruik deze structuur (namen van submappen binnen web-tests/ mag je zelf kiezen, maar houd het consequent):

<repo>/
├── README.md                  # overzicht, CI-badge(s), hoe alles lokaal en in CI draait
├── .github/workflows/
│   ├── api-tests.yml
│   └── web-tests.yml
├── api-tests/                 # je bestaande API-tests (verplaatst, niet herschreven)
├── web-tests/                 # nieuw: Playwright
│   ├── README.md
│   └── src/test/java/...      # pages/, factories/, tests/ (of gelijkwaardig)
└── bug-reports/               # bugrapporten (API én web), per bug een rij/bestand
 


Eisen:

Verplaats de bestaande API-tests naar api-tests/ zonder hun git-historiek te verliezen. Ze blijven werken net als de bestaande CI-workflow.
api-tests/ en web-tests/ zijn onafhankelijke projecten met elk hun eigen build-bestand en afhankelijkheden. Een trage browsertest mag de API-tests niet blokkeren.
Geen wachtwoorden, tokens of server-IP's in de repository (zie Continuous Integration). Een .gitignore sluit target/, rapporten, traces en .env uit.
Werk met branches en pull requests. Alle teamleden hebben aantoonbaar commits (zichtbaar in de historiek).
Zorg ook voor duidelijke informatie in de hoofd-README.md.


Continuous Integration
Bouw met GitHub Actions twee pipelines (api-tests.yml en web-tests.yml). De web-pipeline voert de Playwright-tests uit tegen de gedeployde QAcademy-omgeving van je team; de API-pipeline doet hetzelfde voor de API-tests.

Triggers

workflow_dispatch (manueel starten).
Optioneel: een nachtelijke schedule.
Zorg dat steeds een duidelijke samenvatting van de resultaten getoond kan worden.

Configuratie en geheimen

Ga correct om met secrets.

Je mag retries instellen (hoogstens 1–2) om flakiness te detecteren, maar elke test die enkel slaagt na een retry moet in het rapport zichtbaar zijn en wordt onderzocht.

Bonus

Browser-matrix (Chromium, Firefox, WebKit).
Tests parallel laten lopen (shards) zonder dat ze elkaar storen.
Automatisch een bugrapport (issue) aanmaken


Individuele bijdrage, traceerbaarheid en AI
Elk teamlid schrijft zelf testen, in dezelfde repository. De docent moet per test kunnen zien wie hem schreef.



Elk teamlid test minstens 8 eigen user stories (overlap met een teamgenoot mag: twee mensen mogen dezelfde story elk op hun manier testen).
Het team moet samen minstens 15 verschillende stories dekken.
Het end-to-end scenario schrijf je samen.


Gebruik van AI

Gebruik van AI-assistenten (Copilot, ChatGPT, Claude, ...) is toegestaan. Daarom gelden deze regels:

Jij bent verantwoordelijk voor elke test die je schrijft. Je moet hem kunnen uitleggen en live kunnen aanpassen.
Een test die slaagt omdat hij niets controleert (geen of triviale asserties) is een slechte test, ook als hij van een AI komt. Laat tests altijd eens bewust falen (bv. door een verwachte waarde aan te passen) om te zien dat ze iets aantonen.
Het hergebruiken van een teamgenoot zijn test onder je eigen naam is niet toegestaan.


Deliverables
De geüpdate repository uit de vorige opdracht (PE1: API testen).


Belangrijke opmerkingen
Loop je vast door een probleem met de SUT, of blokkeert een bug het verdere testen? Stuur snel een bericht naar de docent met een duidelijke beschrijving en foutmeldingen.
Er kan in de loop van de week een nieuwe versie van de SUT beschikbaar komen.