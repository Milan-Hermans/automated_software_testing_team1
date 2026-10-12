Doel



Als test automation engineer ben je verantwoordelijk voor het grondig testen van een toepassing voor een opleidingsplatform (QAcademy): cursussen, modules, inschrijvingen, aanwezigheden en examenresultaten. In deze opdracht test je de REST API van deze toepassing met behulp van Postman.



De backend is gebouwd in Spring Boot, authenticatie loopt via Keycloak, en de gegevens worden opgeslagen in een PostgreSQL-database.



Vereisten



In deze eerste fase test je de API met Postman. Zorg ervoor dat je testoplossing voldoet aan de eisen die in de rubrics worden gesteld. Lees de rubrics grondig door om een duidelijk beeld te krijgen van de vereisten van je testoplossing.



Je stelt een testplan op waarin je de uit te voeren testen beschrijft en nadenkt over de data die je nodig hebt om de testen uit te voeren. Vervolgens implementeer je de testen. Tenslotte neem je je testen op in een GitHub Actions-pipeline die manueel uitgevoerd kan worden en een testrapport genereert (zie "CI/CD-pipeline" onder Deliverables).



Rubrics en bijkomende documentatie: zie rubrics  tab "API Testing".



Het systeem: qacademy



         

  Team 1

  Team 2

         API

 https://qacademya.duckdns.org

 https://qacademyb.duckdns.org

         Swagger documentatie

 https://qacademya.duckdns.org/swagger-ui.html

 https://qacademyb.duckdns.org/swagger-ui.html

         Keycloak

 https://qacademy-auth.duckdns.org

 https://qacademy-auth.duckdns.org

         

Inloggen:  Een bearer-token verkrijg je met een POST-verzoek naar Keycloak.



      POST https://qacademy-auth.duckdns.org/realms/qacademy/protocol/openid-connect/token

Content-Type: application/x-www-form-urlencoded



grant_type=password

client_id=qacademy-test-tools

username=<username, zie tabel hieronder>

password=<wachtwoord>

      



Geen client secret nodig: `qacademy-test-tools` is een public client met Direct Access Grants ingeschakeld, specifiek bedoeld voor dit soort testscenario's (niet gebruiken buiten testdoeleinden). De respons

is JSON met een `access_token` (JWT, kort geldig, ca. 5 minuten) en een `refresh_token`.



         Username

 Role

 Wachtwoord

         admin.test

 ADMIN

 Passw0rd!

         instructor.test

 INSTRUCTOR

 Passw0rd!

         student.fresh

 STUDENT

 Passw0rd!

         student.second

 STUDENT

 Passw0rd!

         student.third

 STUDENT

 Passw0rd!

         

Testdata resetten



Als je inschrijvingen, betalingen, aanwezigheden of examenresultaten die je zelf hebt aangemaakt wilt verwijderen, kan je dat zelf:



         POST /api/admin/reset-test-data

         

(met een ADMIN-token). Dit verwijdert enkel inschrijvingen, betalingen, aanwezigheden en examenresultaten — de cursussen/modules/locaties zelf blijven bestaan. Dit endpoint is operationeel gereedschap, geen onderdeel van de functionaliteit die je moet testen.



Deliverables



Eén teamlid maakt een eigen GitHub-repository aan ( privaat en voeg je de docent (custersnele) toe als collaborator) en voeg andere teamleden toe als collaborator.



In je GitHub-repository plaats je:

- Testplan (xls of ander formaat)

- Bug reports

- Postman-collectie + environment (`.json`-bestanden), command-line uitvoerbaar via Newman.

- CI/CD-pipeline: een GitHub Actions workflow (`.github/workflows/`) die manueel gestart kan worden en je Postman-collectie via Newman uitvoert tegen jullie server en een testrapport publiceert als build-artifact. Een build die rood kleurt omdat een test een bug opvangt is normaal en verwacht — dat is precies het punt; zorg wel dat het testrapport ook bij een rode build gegenereerd en gepubliceerd wordt.



Belangrijke opmerkingen



1. Scope: je test de API voor cursussen, modules, inschrijvingen, aanwezigheden en examenresultaten. Test niet de feature-flag-endpoints (`/api/admin/feature-flags`) — die maken geen deel uit van deze opdracht en je hebt er met je gegeven accounts sowieso geen toegang toe. Een 403 daarop is verwacht gedrag, geen bug om te rapporteren.

2. Elk team heeft een eigen combinatie van bugs actief — vergelijk dus geen bugrapporten met andere teams, die zullen verschillen. Dit is bewust zo opgezet.

3. Niet-functionele observatie: één van de endpoints in jullie versie kan opvallend trage en wisselende responstijden vertonen. Dit is geen toeval — noteer dit als bevinding (performance-issue) in je rapportage.

4. Problemen met de SUT: indien je op een bug stuit die verder testen onmogelijk maakt, of als je een probleem ondervindt met jullie server, stuur dan zo snel mogelijk een bericht naar de docent!