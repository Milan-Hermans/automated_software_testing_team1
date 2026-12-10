# Testplan - QAcademy API (PE 1, team 1)

| | |
|---|---|
| Project | PXL 43SWM3230 Automated Software Testing, PE 1 - Automated API Testing |
| Team | Team 1: Milan Hermans, Niek Herrebout |
| Testobject | QAcademy REST API, server team 1: https://qacademya.duckdns.org |
| Omvang | 20 testcases, waarvan 3 langere scenario's en 1 performance-test |
| Deadline | maandag 26 oktober 2026, 23:59 |

## 1. Doel

Dit plan beschrijft hoe we de REST API van QAcademy geautomatiseerd testen met Postman en Newman: wat we testen, met welke technieken en testdata, hoe de tests draaien in GitHub Actions en hoe we bevindingen rapporteren. De verwachte resultaten komen uit de 34 user stories van de SUT ([user-stories-sut.md](rubrics/user-stories-sut.md)), niet uit wat de API vandaag teruggeeft. Een test die faalt, is dus een afwijking van de specificatie en wordt een bugrapport; we passen een assertion nooit aan om een test groen te krijgen.

We testen bewust met **20 testcases**. Elke testcase controleert een eigen regel uit de user stories, en geen enkele regel wordt twee keer getest. Waar we moesten kiezen, kozen we op risico: geld, toegang en capaciteit eerst (zie [4.2](#42-selectie-van-de-testcases)).

## 2. Scope

**In scope**

- De regels met het hoogste risico uit de user stories: autorisatie en eigenaarschap, inschrijven en betalen, capaciteit en wachtlijst, de levenscyclus van een cursus, de toegang van instructors tot aanwezigheden en examenresultaten, en het uitschakelen van accounts.
- De publieke catalogus: welke cursussen zichtbaar zijn, een filter- en een paginagrens, en het detail van een DRAFT-cursus.
- Niet-functioneel: de responstijd van elke request (de opdracht meldt een opvallend traag endpoint), zie [4.5](#45-performance-niet-functioneel).

**Buiten scope**

- De feature-flag-endpoints (`/api/admin/feature-flags`), op vraag van de opdracht.
- `POST /api/admin/reset-test-data`: dat gebruiken we enkel als gereedschap om de testdata op te ruimen.
- Keycloak zelf (enkel gebruikt om tokens te halen) en de Swagger-UI.
- Load- en stresstests: we meten de responstijd van elke request, maar we belasten de gedeelde server niet met veel gelijktijdige gebruikers.
- Gedrag dat de user stories uitdrukkelijk als bestaand gedrag beschrijven en niet als fout, zoals 'geen refund bij annuleren' (US-06) en 'de mock-gateway faalt nooit' (US-07).
- 14 user stories zonder eigen testcase. Die laten we bewust weg; de reden per user story staat in [11.2](#112-bewust-niet-getest).

## 3. Testomgeving en tools

| Onderdeel | Waarde |
|---|---|
| API team 1 | https://qacademya.duckdns.org (Swagger: `/swagger-ui.html`) |
| Keycloak | https://qacademy-auth.duckdns.org, realm `qacademy`, client `qacademy-test-tools` (gedeeld met team 2) |
| Testaccounts | admin.test (ADMIN), instructor.test (INSTRUCTOR), student.fresh, student.second, student.third (STUDENT). Het wachtwoord staat niet in de repository: lokaal uit de omgevingsvariabele `QACADEMY_PASSWORD`, in GitHub Actions uit de gelijknamige secret |
| Postman | collectie `postman/collections/qacademy-api.postman_collection.json`, environments `postman/environments/qacademy-team1/-team2` |
| Newman | 6.x met reporters cli, htmlextra (HTML-rapport), junit en json |
| CI | GitHub Actions, `.github/workflows/api-tests.yml`, manueel te starten |

De collectie is herbruikbaar tegen een andere server: alles wat per server verschilt (baseUrl, tokenUrl, gebruikersnamen, wachtwoord, maximale responstijd) staat in de environment, niet in de collectie. De environment voor team 2 verschilt enkel in `baseUrl`.

## 4. Aanpak

### 4.1 Eén regel, één testcase

Elke testcase controleert één regel uit de user stories. Een testcase kan wel meerdere requests hebben; in de collectie krijgen die hetzelfde nummer met een letter (bv. TC-04a tot TC-04c). Dat is zo voor beide kanten van een grenswaarde, voor de rijen van één beslissingstabel en voor een toestandsovergang samen met de ongeldige herhaling ervan.

Een regel die al in een scenario zit, krijgt geen aparte testcase. Betalen met EXTERNAL zit bijvoorbeeld in scenario 1 (TC-17, stap 6) en annuleren in scenario 3 (TC-19, stap 8). Waar een latere testcase zo'n stap toch nodig heeft als voorbereiding, staat die als **fixture** in de collectie: geen testcase, enkel een controle op de statuscode (zie [5](#5-testdata)).

### 4.2 Selectie van de testcases

Eerder telde dit plan 54 testcases. Veel daarvan controleerden dezelfde regel op een andere plek, of een eenvoudige lees- of CRUD-functie met weinig risico. Elke testcase moet onderhouden worden als de API, de testdata of de volgorde van de collectie verandert, dus hebben we elke testcase getoetst aan vijf vragen:

1. Vindt ze een bug? Die testcases blijven altijd, met dezelfde requests en assertions.
2. Zit er een risico achter: geld, toegang of capaciteit?
3. Geeft de user story zelf een hint ('worth confirming', 'worth checking', 'worth probing', 'worth designing a boundary test')? Daar zit de grootste kans op bugs.
4. Controleert een andere testcase of een scenario dezelfde regel al?
5. Is het een eenvoudige lees- of CRUD-functie die in de setup of een scenario toch al slaagt?

Een testcase blijft als ze een bug vindt (vraag 1), of als er een risico of een hint achter zit (vraag 2 en 3) en geen andere testcase dezelfde regel controleert (vraag 4). Daarnaast houden we per epic minstens één businessregel over, met een passende techniek: de catalogus (TC-02 tot TC-04), cursusbeheer (TC-09 tot TC-12), locaties (TC-13), aanwezigheden (TC-15) en accounts (TC-16). Een testcase verdwijnt als vraag 4 of 5 ja is.

Het resultaat is **20 testcases**: 16 aparte regels, 3 scenario's en de responstijd op elke request. De 6 bugs worden nog altijd gevonden.

**Wat verdween, en waarom**

| Reden | Vorige testcases |
|---|---|
| Dezelfde regel als een andere testcase | Instructor maakt een cursus aan (403); tweede inschrijving op dezelfde cursus (409); student ziet enkel zijn eigen inschrijvingen; andermans inschrijving annuleren (404); admin leest aanwezigheden; 10 van de 13 ongeldige queryparameters |
| Al gedekt door een scenario | Betalen met EXTERNAL (scenario 1); eigen inschrijving annuleren (scenario 3); cursus aanmaken (elk scenario); examenresultaat registreren en bekijken (scenario 1); wachtlijst bij een gratis cursus (zelfde bug als scenario 3) |
| Eenvoudige lees- of CRUD-functie met laag risico | Filters op prijs, sorteren, paginering, detail en modules van een gepubliceerde cursus, onbekende id; betalen met WALLET; einddatum vóór startdatum; cursus bijwerken en instructors vervangen; modules toevoegen, bijwerken en verwijderen; cursus annuleren; admin-lijst; locaties aanmaken, ophalen en bijwerken; aanwezigheid als upsert; accounts aanmaken, ophalen, valideren en hernoemen |

**Omzetting van de vorige nummers.** Oude screenshots en runs gebruiken nog de vorige nummers. Testcases die niet in deze tabel staan, zijn geschrapt.

| Nu | Vorige nummers |
|---|---|
| TC-01 | TC-01, TC-02a, TC-02c |
| TC-02 | TC-03 |
| TC-03 | TC-05 |
| TC-04 | TC-08a, TC-08k, TC-08b |
| TC-05 | TC-10 |
| TC-06 | TC-13a, TC-13b, TC-14 |
| TC-07 | TC-17a |
| TC-08 | TC-20a, TC-20b |
| TC-09 | TC-23 |
| TC-10 | TC-24, TC-28 |
| TC-11 | TC-33 |
| TC-12 | TC-32, TC-36 |
| TC-13 | TC-40 |
| TC-14 | TC-41b, TC-41c, TC-44 |
| TC-15 | TC-43 |
| TC-16 | TC-49 |
| TC-17 | TC-50 |
| TC-18 | TC-51 |
| TC-19 | TC-52 |
| TC-20 | TC-54 |

### 4.3 Testtechnieken

| Techniek | Wat we ermee doen | Testcases |
|---|---|---|
| Equivalence partitioning | Eén representatieve waarde per klasse van geldige of ongeldige invoer | TC-02 (gepubliceerd tegenover DRAFT), TC-09 (één ongeldige waarde per veld) |
| Boundary value analysis | Testen net op en net naast een grens | TC-03 (age 15/16 bij minAge 16), TC-04 (size 0/100/101), TC-09d (minAge 121), TC-18 (capaciteit 1) |
| Decision table testing | Combinaties van voorwaarden met hun uitkomst | TC-06 (gratis, betalend of DRAFT), TC-12 (met of zonder inschrijvingen), TC-13 (locatie in gebruik of niet), TC-14 (toegewezen of niet), TC-15 (CONFIRMED of PENDING_PAYMENT) |
| State transition testing | Geldige en ongeldige overgangen tussen statussen | TC-08 (betalen vanuit CONFIRMED en CANCELLED), TC-10 (DRAFT naar PUBLISHED en terug proberen), TC-11 (PUBLISHED naar DRAFT), TC-16 (account in- en uitgeschakeld), TC-19 (WAITLISTED naar PENDING_PAYMENT) |
| Authorization testing | Rol en eigenaarschap per endpoint | TC-01, TC-07, TC-14 |
| Error guessing | Gericht testen op een hint in de user story | TC-05 (US-02), TC-08 (US-07), TC-12c (US-16), TC-18 (US-04) |
| Use case testing (scenario) | Een langere flow over meerdere user stories, waarbij elke stap de toestand van de vorige gebruikt | TC-17, TC-18, TC-19 |
| Performance (niet-functioneel) | Responstijd van elke request tegen een vaste grens, metingen over meerdere runs | TC-20 |

### 4.4 Wat elke test controleert

- De **statuscode** uit de user story (201 bij aanmaken, 204 bij verwijderen, 400/401/403/404/409 bij fouten).
- De **inhoud** van de response die de regel aantoont: status, prijs, aantal records, enzovoort.
- Het **JSON-schema** van de belangrijkste responses: de inschrijving (SubscriptionResponse in TC-06a), de pagina-envelope van de catalogus (TC-02), de roster (TC-17 stap 7) en de examenresultaten van een student (TC-17 stap 10).
- De **responstijd** (TC-20, op elke request via het test-script van de collectie), zie 4.5.

### 4.5 Performance (niet-functioneel)

De opdracht (opmerking 3) meldt dat één endpoint opvallend trage en wisselende responstijden kan hebben. Dat testen we zo:

- **Wat:** TC-20 is een assertion in het test-script op collectieniveau en draait dus na **elke** request van de collectie (98 per run): `pm.response.responseTime` moet lager zijn dan `maxResponseTimeMs`.
- **Grens:** `maxResponseTimeMs` staat in de environment (standaard 2000 ms), zodat ze per server aan te passen is zonder de collectie te wijzigen. De normale endpoints antwoorden in 30-100 ms. De grens ligt dus ver genoeg om geen vals alarm te geven door netwerkruis, en laag genoeg om een endpoint te vangen dat seconden nodig heeft.
- **Meten:** Newman bewaart de responstijd van elke request in het JSON-rapport (`response.responseTime`). De samenvatting in GitHub Actions toont per endpoint het minimum, de mediaan, het gemiddelde en het maximum, en welke requests boven de grens gingen ([`tools/newman-summary.mjs`](../../api-tests/tools/newman-summary.mjs)).
- **Over meerdere runs:** één run zegt weinig over een wisselende responstijd. Een traag endpoint rapporteren we pas na metingen over meerdere runs (lokaal en in GitHub Actions), met min, mediaan, gemiddelde en max. Ter vergelijking nemen we telkens een paar snelle endpoints mee.
- **Rapporteren:** een overschrijding is een performance-bevinding, geen fout in de testcode, en krijgt een eigen bugrapport ([BUG-006](../../bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md)). TC-20 staat los van de functionele assertions, zodat een trage response een functionele test niet rood maakt en omgekeerd.
- **Niet:** load- en stresstests (veel gelijktijdige gebruikers). De server en Keycloak zijn gedeeld met team 2, en de opdracht vraagt een observatie, geen belastingtest.

## 5. Testdata

De gedeelde server en de gedeelde Keycloak bepalen hoe we met testdata omgaan:

- **Elke run maakt zijn eigen data** met een unieke `runId` (bv. `t1-mg8x3k2a`) in titels, slugs en gebruikersnamen. Zo storen runs elkaar niet en tellen de catalogustests enkel de cursussen van de eigen run.
- **Begin en einde:** de run start met `reset-test-data` (inschrijvingen, betalingen, aanwezigheden en examens van vorige runs weg) en eindigt in '99 Opruimen' met een reset en het verwijderen van de eigen cursussen en locatie.
- **Gedeelde accounts blijven ongemoeid.** We gebruiken admin.test, instructor.test en de drie studenten enkel om in te loggen. Om een account uit en in te schakelen maken we zelf een student aan; als toegewezen instructor maken we zelf een instructor aan. Accounts kunnen niet verwijderd worden, dus '99 Opruimen' schakelt ze uit.
- **Data die enkel door een bug ontstaat** (een cursus die toch aangemaakt werd terwijl TC-09 een 400 verwachtte) wordt onthouden en in '99 Opruimen' verwijderd.
- **Fixtures** zijn requests die data klaarzetten voor een latere testcase, zoals een betaling of een annulering. Ze tellen niet als testcase, maar controleren wel hun statuscode, zodat een mislukte voorbereiding meteen opvalt.

| Data (per run) | Doel |
|---|---|
| Locatie `<runId> Testlokaal` | Verplicht om te kunnen publiceren; ook TC-13a |
| Eigen instructor `<runId>-instructor` | Toegewezen aan de cursussen (TC-14a, TC-15, scenario 1). instructor.test blijft bewust niet toegewezen (TC-14b, TC-14c) |
| Gratis cursus (prijs 0, minAge 16, gepubliceerd) | Catalogus, gratis inschrijving, verwijderen met een geannuleerde inschrijving (TC-12c) |
| Betalende cursus (prijs 150, geen minAge, gepubliceerd) | Catalogus, betalen, unpublish en roster, aanwezigheden en examens |
| DRAFT-cursus (prijs 50) | Mag niet in de catalogus staan; inschrijven moet falen; detail moet wel lukken |
| Tijdelijke cursus `<runId>-temp` | Publiceren (TC-10) en verwijderen zonder inschrijvingen (TC-12a) |
| Ongebruikte locatie `<runId> Ongebruikt lokaal` | Verwijderen van een locatie die nergens gebruikt wordt (TC-13b, TC-13c) |
| Eigen student `<runId>-student` (wachtwoord van exact 8 tekens) | Uit- en inschakelen (TC-16) |
| Drie scenariocursussen | Elk scenario heeft zijn eigen cursus met de juiste capaciteit (5 of 1) |

## 6. Uitvoering

| Waar | Hoe |
|---|---|
| Postman | Environment 'QAcademy - team 1' kiezen en de hele collectie runnen |
| Lokaal met Newman | in `api-tests/`: `npm ci`, daarna `npm test`; rapport in `api-tests/reports/` |
| GitHub Actions | Actions > 'Assignment 1 - API tests (Newman)' > Run workflow, server kiezen. Het rapport (HTML, JUnit, JSON) wordt ook bij een rode build als artifact gepubliceerd |

De folders draaien in volgorde, omdat latere folders de data van eerdere gebruiken (bv. de inschrijvingen uit folder 03 in de roster van TC-11c). Run daarom altijd de hele collectie.

## 7. Ingangs- en uitgangscriteria

**Ingang:** de server van team 1 en Keycloak antwoorden; de setup-requests (folder 00) slagen.

**Uitgang:**

- Alle 20 testcases zijn uitgevoerd, lokaal en via GitHub Actions.
- Elke rode test is ofwel een bug in de SUT met een bugrapport in `bug-reports/`, ofwel een fout in de testcode die opgelost is.
- Het trage endpoint is over meerdere runs gemeten en als performance-bevinding gerapporteerd.
- Het testrapport van de laatste run hangt als artifact aan een GitHub Actions-run.

## 8. Risico's

| Risico | Gevolg | Maatregel |
|---|---|---|
| Token verloopt tijdens de run (ca. 5 minuten) | Plots 401 op alle requests | Het collectiescript vraagt een nieuw token aan 30 s voor het verloopt |
| Data van een vorige of afgebroken run | Verkeerde aantallen in de catalogus, 409 op slugs | Unieke runId per run, reset bij de start |
| Gedeelde Keycloak met team 2 | Een test die gedeelde accounts wijzigt, breekt het werk van team 2 | Enkel zelf aangemaakte accounts wijzigen |
| Een bug in een vroege stap blokkeert latere stappen | Vervolgfouten die geen eigen bug zijn | Bij de analyse eerst de vroegste rode test bekijken; vervolgfouten krijgen geen apart bugrapport |
| Minder testcases, dus minder dekking | Een fout in een niet-geteste user story blijft onopgemerkt | Keuze op risico (4.2); de niet-geteste user stories en de reden staan in 11.2 |
| Trage of wisselende responstijden | Rode TC-20 los van de functionele resultaten | TC-20 is een aparte assertion; functionele tests blijven los beoordeeld. Metingen over meerdere runs voor we rapporteren |
| Server onbereikbaar (DuckDNS, uitval) | Run onbruikbaar | Opnieuw proberen; bij aanhoudende problemen de docent verwittigen (opdracht, opmerking 4) |

## 9. Overzicht van de testcases

10 testcases hebben een positieve kant, 13 een negatieve kant en 5 zijn een randgeval (sommige testcases tellen in twee groepen). Prioriteit: **Hoog** = geld, toegang of capaciteit, **Midden** = overige businessregels en validatie.

| ID | Testcase | User story | Techniek | Soort | Prioriteit | Bug |
|---|---|---|---|---|---|---|
| TC-01 | Toegang per rol: zonder token 401, verkeerde rol 403 | US-05, US-10, US-04 | Authorization testing | Negatief | Hoog | |
| TC-02 | Catalogus toont enkel PUBLISHED cursussen | US-01 | Equivalence partitioning | Positief | Midden | |
| TC-03 | Leeftijdsfilter rond minAge | US-01 | Boundary value analysis | Randgeval | Midden | |
| TC-04 | Grenzen van de paginagrootte | US-01 | Boundary value analysis | Negatief + randgeval | Midden | |
| TC-05 | DRAFT-cursus is opvraagbaar via haar id | US-02 | Error guessing | Randgeval | Midden | [BUG-005](../../bug-reports/BUG-005-draft-cursus-niet-opvraagbaar-via-publiek-detail.md) |
| TC-06 | Inschrijven: gratis, betalend of DRAFT | US-04 | Decision table testing | Positief + negatief | Hoog | |
| TC-07 | Andermans inschrijving betalen geeft 404 | US-07 | Authorization testing | Negatief | Hoog | |
| TC-08 | Betalen kan enkel vanuit PENDING_PAYMENT | US-07 | State transition testing | Negatief | Hoog | |
| TC-09 | Validatie bij het aanmaken van een cursus | US-09 | Equivalence partitioning + boundary value analysis | Negatief | Midden | |
| TC-10 | Publiceren: onvolledig, volledig, opnieuw | US-13 | State transition testing + decision table testing | Positief + negatief | Midden | |
| TC-11 | Unpublish van een cursus met inschrijvingen | US-14, US-20 | State transition testing | Positief + negatief | Midden | |
| TC-12 | Cursus verwijderen met of zonder inschrijvingen | US-16 | Decision table testing | Positief + negatief | Midden | |
| TC-13 | Locatie verwijderen: in gebruik of ongebruikt | US-25 | Decision table testing | Positief + negatief | Midden | |
| TC-14 | Enkel een toegewezen instructor heeft toegang | US-26, US-28 | Authorization testing + decision table testing | Positief + negatief | Hoog | [BUG-001](../../bug-reports/BUG-001-niet-toegewezen-instructor-leest-aanwezigheden.md), [BUG-002](../../bug-reports/BUG-002-niet-toegewezen-instructor-registreert-examenresultaat.md) |
| TC-15 | Aanwezigheid enkel voor een CONFIRMED inschrijving | US-27 | Decision table testing | Negatief | Midden | |
| TC-16 | Uitgeschakeld account kan niet inloggen | US-34, US-33 | State transition testing | Positief + negatief | Midden | |
| TC-17 | Scenario 1: van nieuwe cursus tot examenresultaat | 10 user stories | Use case testing | Positief | Hoog | |
| TC-18 | Scenario 2: HARD_CAP telt enkel CONFIRMED | US-04, US-07 | Use case testing + boundary value analysis | Randgeval | Hoog | [BUG-003](../../bug-reports/BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md) |
| TC-19 | Scenario 3: wachtlijst bij een betalende cursus | US-04, US-06, US-07 | Use case testing + state transition testing | Positief | Hoog | [BUG-004](../../bug-reports/BUG-004-waitlist-cursus-weigert-in-plaats-van-wachtlijst.md) |
| TC-20 | Elke response binnen de maximale responstijd | alle | Performance (niet-functioneel) | Randgeval | Midden | [BUG-006](../../bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md) |

## 10. Testcases in detail

Per testcase: de regel uit de user story, de precondities, de testdata en per request het verwachte resultaat. De letters (a, b, c) zijn de namen van de requests in de collectie. Alle zoekopdrachten in de catalogus filteren op de `runId` van de run.

### 01 Autorisatie

#### TC-01 Toegang per rol: zonder token 401, verkeerde rol 403

| | |
|---|---|
| Regel | Beschermde endpoints vragen een geldig token (US-05). Admin-endpoints zijn enkel voor ADMIN (US-10). Enkel een STUDENT kan zich inschrijven (US-04) |
| Techniek | Authorization testing: één request per rol die geen toegang mag hebben |
| Soort, prioriteit | Negatief, Hoog |
| Precondities | Setup geslaagd; de DRAFT-cursus bestaat |
| Testdata | Geen token; token van student.fresh; token van admin.test; de DRAFT-cursus |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `GET /api/subscriptions/me` zonder Authorization-header | 401 Unauthorized |
| b | `GET /api/admin/courses` als STUDENT | 403 Forbidden |
| c | `POST /api/subscriptions` als ADMIN, op de DRAFT-cursus | 403 Forbidden. Bewust op de DRAFT-cursus: faalt de rolcontrole toch, dan weigert de businesslogica de inschrijving (409) en ontstaat er geen data |

### 02 Publieke catalogus

#### TC-02 Catalogus toont enkel PUBLISHED cursussen

| | |
|---|---|
| Regel | De publieke catalogus toont enkel gepubliceerde cursussen, in een pagina-envelope met standaardwaarden page 0 en size 20 (US-01) |
| Techniek | Equivalence partitioning: een gepubliceerde gratis en betalende cursus tegenover een DRAFT-cursus |
| Soort, prioriteit | Positief, Midden |
| Precondities | Gratis en betalende cursus gepubliceerd, DRAFT-cursus aangemaakt (setup) |
| Testdata | Zoekterm `q=<runId>` |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| - | `GET /api/public/courses?q=<runId>` zonder token | 200; envelope met `content`, `page`, `size`, `totalElements`, `totalPages` (JSON-schema); page 0 en size 20; elke cursus is PUBLISHED; de gratis en betalende cursus staan erin, de DRAFT-cursus niet |

#### TC-03 Leeftijdsfilter rond minAge

| | |
|---|---|
| Regel | Met `age` toont de catalogus enkel cursussen met `minAge` kleiner dan of gelijk aan die leeftijd; een cursus zonder minAge verschijnt altijd (US-01) |
| Techniek | Boundary value analysis: net onder en exact op de grens minAge 16 |
| Soort, prioriteit | Randgeval, Midden |
| Precondities | Gratis cursus met minAge 16 en betalende cursus zonder minAge gepubliceerd |
| Testdata | age 15 en age 16 |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `GET /api/public/courses?q=<runId>&age=15` | 200; enkel de betalende cursus (zonder minAge) |
| b | `GET /api/public/courses?q=<runId>&age=16` | 200; de gratis en de betalende cursus |

#### TC-04 Grenzen van de paginagrootte

| | |
|---|---|
| Regel | `size` moet tussen 1 en 100 liggen; daarbuiten volgt 400 (US-01) |
| Techniek | Boundary value analysis: net onder de ondergrens, exact op de bovengrens en net erboven |
| Soort, prioriteit | Negatief + randgeval, Midden |
| Precondities | Geen |
| Testdata | size 0, 100 en 101 |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `GET /api/public/courses?q=<runId>&size=0` | 400 Bad Request |
| b | `GET /api/public/courses?q=<runId>&size=100` | 200; `size` in de response is 100 |
| c | `GET /api/public/courses?q=<runId>&size=101` | 400 Bad Request |

#### TC-05 DRAFT-cursus is opvraagbaar via haar id

| | |
|---|---|
| Regel | Het detail-endpoint geeft een cursus terug ongeacht haar status als je de id kent (US-02: 'Worth confirming directly') |
| Techniek | Error guessing op de hint in US-02 |
| Soort, prioriteit | Randgeval, Midden |
| Precondities | DRAFT-cursus aangemaakt (setup) |
| Testdata | Id van de DRAFT-cursus |
| Bug | [BUG-005](../../bug-reports/BUG-005-draft-cursus-niet-opvraagbaar-via-publiek-detail.md): 404 in plaats van 200 |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| - | `GET /api/public/courses/<DRAFT-id>` zonder token | 200 met status DRAFT |

### 03 Student - inschrijven en betalen

#### TC-06 Inschrijven: gratis, betalend of DRAFT

| | |
|---|---|
| Regel | Een gratis cursus geeft meteen CONFIRMED, een betalende PENDING_PAYMENT met de cursusprijs; op een niet-gepubliceerde cursus kan je niet inschrijven (US-04) |
| Techniek | Decision table testing: drie rijen van de beslissingstabel 'gepubliceerd?' en 'gratis?' |
| Soort, prioriteit | Positief + negatief, Hoog |
| Precondities | Gratis, betalende en DRAFT-cursus bestaan; student 1 heeft nog geen inschrijving |
| Testdata | Token van student.fresh (student 1) |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `POST /api/subscriptions` op de gratis cursus | 201; status CONFIRMED; response volgt het SubscriptionResponse-schema |
| b | `POST /api/subscriptions` op de betalende cursus | 201; status PENDING_PAYMENT, prijs 150 |
| c | `POST /api/subscriptions` op de DRAFT-cursus | 409 Conflict |

#### TC-07 Andermans inschrijving betalen geeft 404

| | |
|---|---|
| Regel | Een student kan enkel zijn eigen inschrijving betalen. Voor een andere inschrijving volgt 404 en niet 403, zodat niet uitlekt dat ze bestaat (US-07) |
| Techniek | Authorization testing (eigenaarschap) |
| Soort, prioriteit | Negatief, Hoog |
| Precondities | Student 1 heeft een PENDING_PAYMENT-inschrijving op de betalende cursus (TC-06b) |
| Testdata | Token van student.second (student 2); id van de inschrijving van student 1 |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| - | `POST /api/payments/<inschrijving student 1>/checkout` als student 2, method EXTERNAL | 404 Not Found |

#### TC-08 Betalen kan enkel vanuit PENDING_PAYMENT

| | |
|---|---|
| Regel | Een betaling is enkel mogelijk voor een PENDING_PAYMENT-inschrijving (US-07: 'worth checking whether paying for an already-CONFIRMED/CANCELLED subscription is actually blocked') |
| Techniek | State transition testing: de twee ongeldige overgangen naar 'betaald' |
| Soort, prioriteit | Negatief, Hoog |
| Precondities | Fixture: student 1 betaalt de betalende cursus (CONFIRMED). Fixture: student 1 annuleert zijn gratis inschrijving (CANCELLED) |
| Testdata | Token van student 1; method EXTERNAL |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `POST /api/payments/<CONFIRMED inschrijving>/checkout` | 409 Conflict |
| b | `POST /api/payments/<CANCELLED inschrijving>/checkout` | 409 Conflict |

### 04 Admin - cursussen

#### TC-09 Validatie bij het aanmaken van een cursus

| | |
|---|---|
| Regel | Een cursus heeft een slug in kebab-case, een niet-lege titel, een prijs van minstens 0 en een minAge van hoogstens 120 (US-09) |
| Techniek | Equivalence partitioning (één ongeldige klasse per veld) en boundary value analysis (minAge net boven 120) |
| Soort, prioriteit | Negatief, Midden |
| Precondities | Admin-token |
| Testdata | Telkens één ongeldig veld, de rest geldig |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `POST /api/admin/courses` met slug `Niet Kebab` | 400 Bad Request |
| b | `POST /api/admin/courses` met een lege titel | 400 Bad Request |
| c | `POST /api/admin/courses` met prijs -1 | 400 Bad Request |
| d | `POST /api/admin/courses` met minAge 121 | 400 Bad Request |

Wordt er toch een cursus aangemaakt (bug), dan onthoudt de test de id en verwijdert '99 Opruimen' die cursus.

#### TC-10 Publiceren: onvolledig, volledig, opnieuw

| | |
|---|---|
| Regel | Enkel een DRAFT-cursus met locatie, data en capaciteit kan gepubliceerd worden; een gepubliceerde cursus opnieuw publiceren kan niet (US-13) |
| Techniek | Decision table testing (planning volledig of niet) en state transition testing (DRAFT naar PUBLISHED, daarna een ongeldige herhaling) |
| Soort, prioriteit | Positief + negatief, Midden |
| Precondities | Fixture: tijdelijke cursus aangemaakt (DRAFT, zonder planning) |
| Testdata | Tijdelijke cursus `<runId>-temp` |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `POST /api/admin/courses/<temp>/publish` zonder planning | 400 Bad Request |
| - | Fixture: `PUT /api/admin/courses/<temp>` met locatie, data, maxSubscribers 5 en de eigen instructor | 200 |
| b | `POST /api/admin/courses/<temp>/publish` | 200; status PUBLISHED |
| c | `POST /api/admin/courses/<temp>/publish` opnieuw | 409 Conflict |

#### TC-11 Unpublish van een cursus met inschrijvingen

| | |
|---|---|
| Regel | Unpublish zet een gepubliceerde cursus terug naar DRAFT en haalt ze uit de catalogus; bestaande inschrijvingen blijven ongewijzigd en de roster toont ze met contactgegevens (US-14, US-20). Unpublish van een DRAFT-cursus kan niet |
| Techniek | State transition testing: PUBLISHED naar DRAFT, en de ongeldige overgang vanuit DRAFT |
| Soort, prioriteit | Positief + negatief, Midden |
| Precondities | Betalende cursus gepubliceerd, met een CONFIRMED inschrijving (student 1) en een PENDING_PAYMENT-inschrijving (fixture student 2) |
| Testdata | Betalende cursus, DRAFT-cursus |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `POST /api/admin/courses/<betalend>/unpublish` | 200; status DRAFT |
| b | `GET /api/public/courses?q=<runId>` | 200; de betalende cursus ontbreekt |
| c | `GET /api/admin/courses/<betalend>/subscribers` | 200; één CONFIRMED en één PENDING_PAYMENT; elke inschrijver heeft userId, e-mail, voornaam en achternaam |
| - | Fixture: betalende cursus opnieuw publiceren voor de volgende folders | 200 |
| d | `POST /api/admin/courses/<DRAFT>/unpublish` | 409 Conflict |

#### TC-12 Cursus verwijderen met of zonder inschrijvingen

| | |
|---|---|
| Regel | Een cursus zonder inschrijvingen kan verwijderd worden, samen met haar modules. Verwijderen is geblokkeerd zodra de cursus ooit een inschrijving had, in welke status ook (US-16: 'Blocked if the course has any subscription, in any status, ever') |
| Techniek | Decision table testing (wel of geen inschrijvingen) en error guessing op 'in any status, ever' |
| Soort, prioriteit | Positief + negatief, Midden |
| Precondities | Tijdelijke cursus zonder inschrijvingen (TC-10); gratis cursus met enkel een geannuleerde inschrijving (fixture in folder 03) |
| Testdata | Tijdelijke cursus, gratis cursus |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `DELETE /api/admin/courses/<temp>` | 204 No Content |
| b | `GET /api/public/courses/<temp>/modules` | 404 Not Found |
| c | `DELETE /api/admin/courses/<gratis>` | 409 Conflict |

### 05 Admin - locaties

#### TC-13 Locatie verwijderen: in gebruik of ongebruikt

| | |
|---|---|
| Regel | Een locatie waar een cursus naar verwijst, kan niet verwijderd worden; een ongebruikte locatie wel (US-25) |
| Techniek | Decision table testing: locatie in gebruik of niet |
| Soort, prioriteit | Positief + negatief, Midden |
| Precondities | De locatie van de run is gekoppeld aan cursussen; fixture: ongebruikte locatie aangemaakt |
| Testdata | Locatie van de run, ongebruikte locatie |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `DELETE /api/admin/locations/<locatie van de run>` | 409 Conflict |
| b | `DELETE /api/admin/locations/<ongebruikte locatie>` | 204 No Content |
| c | `GET /api/admin/locations/<ongebruikte locatie>` | 404 Not Found |

### 06 Aanwezigheden en examenresultaten

#### TC-14 Enkel een toegewezen instructor heeft toegang

| | |
|---|---|
| Regel | Aanwezigheden lezen (US-26) en examenresultaten registreren (US-28) mag enkel een ADMIN of een instructor die aan de cursus toegewezen is |
| Techniek | Authorization testing en decision table testing: toegewezen of niet, lezen of schrijven |
| Soort, prioriteit | Positief + negatief, Hoog |
| Precondities | De eigen instructor is toegewezen aan de betalende cursus; instructor.test niet; student 1 is CONFIRMED |
| Testdata | Token van de eigen instructor, token van instructor.test |
| Bug | [BUG-001](../../bug-reports/BUG-001-niet-toegewezen-instructor-leest-aanwezigheden.md) (stap b: 200 in plaats van 403), [BUG-002](../../bug-reports/BUG-002-niet-toegewezen-instructor-registreert-examenresultaat.md) (stap c: 201 in plaats van 403) |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `GET /api/admin/courses/<betalend>/attendance` als toegewezen instructor | 200 |
| b | `GET /api/admin/courses/<betalend>/attendance` als niet-toegewezen instructor | 403 Forbidden |
| c | `POST /api/admin/exam-results` als niet-toegewezen instructor (student 1, score 70) | 403 Forbidden |

#### TC-15 Aanwezigheid enkel voor een CONFIRMED inschrijving

| | |
|---|---|
| Regel | Enkel een student met een CONFIRMED inschrijving kan als aanwezig of afwezig gemarkeerd worden (US-27) |
| Techniek | Decision table testing: de rij 'inschrijving niet CONFIRMED' |
| Soort, prioriteit | Negatief, Midden |
| Precondities | Student 2 heeft een PENDING_PAYMENT-inschrijving op de betalende cursus (fixture) |
| Testdata | Token van de toegewezen instructor; student 2 met status PRESENT |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| - | `POST /api/admin/courses/<betalend>/attendance` voor student 2 | 400 Bad Request |

### 07 Admin - accounts

#### TC-16 Uitgeschakeld account kan niet inloggen

| | |
|---|---|
| Regel | Een uitgeschakeld account kan niet inloggen (US-34); na opnieuw inschakelen wel (US-33) |
| Techniek | State transition testing: ingeschakeld, uitgeschakeld, opnieuw ingeschakeld |
| Soort, prioriteit | Positief + negatief, Midden |
| Precondities | Fixture: eigen student-account aangemaakt (Keycloak is gedeeld, dus nooit een gedeeld account) |
| Testdata | Eigen student `<runId>-student` met een wachtwoord van exact 8 tekens |

| Stap | Request | Verwacht resultaat |
|---|---|---|
| a | `POST /api/admin/users/<student>/disable` | 200; `accountEnabled` is false |
| b | Token aanvragen bij Keycloak met dat account | 400 met `invalid_grant` |
| c | `POST /api/admin/users/<student>/enable` | 200; `accountEnabled` is true |
| d | Token aanvragen bij Keycloak met dat account | 200 met een `access_token` |

### 08 Scenario's

Elk scenario heeft zijn eigen cursus, zodat de stappen enkel van elkaar afhangen en niet van de rest van de collectie.

#### TC-17 Scenario 1: van nieuwe cursus tot examenresultaat

| | |
|---|---|
| Regel | De volledige flow 'enroll, pay, attend, certificate' uit hoofdstuk 1 werkt van begin tot einde |
| User stories | US-09, US-12, US-13, US-01, US-04, US-07, US-20, US-27, US-28, US-08 |
| Techniek | Use case testing |
| Soort, prioriteit | Positief, Hoog |
| Precondities | Locatie en eigen instructor bestaan (setup) |

| Stap | Actie | Verwacht resultaat |
|---|---|---|
| 1 | Admin maakt een betalende cursus aan (99 EUR, HARD_CAP) | 201 |
| 2 | Admin plant ze in: locatie, data, max 5, eigen instructor | 200 |
| 3 | Admin publiceert de cursus | 200; PUBLISHED |
| 4 | De cursus staat in de publieke catalogus | 200; de cursus staat erin |
| 5 | Student 3 schrijft in | 201; PENDING_PAYMENT |
| 6 | Student 3 betaalt met EXTERNAL | 201; inschrijving CONFIRMED |
| 7 | Admin bekijkt de roster | 200; roster volgt het schema; 1 inschrijver, CONFIRMED |
| 8 | De instructor registreert student 3 als PRESENT | 200 |
| 9 | De instructor registreert een examenresultaat (90, geslaagd) | 201 |
| 10 | Student 3 bekijkt `/exam-results/me` | 200; resultaten volgen het schema; score 90, geslaagd |
| 11 | Student 3 bekijkt `/subscriptions/me` | 200; inschrijving CONFIRMED |

#### TC-18 Scenario 2: HARD_CAP telt enkel CONFIRMED

| | |
|---|---|
| Regel | Bij HARD_CAP telt de capaciteit enkel CONFIRMED inschrijvingen; is de cursus vol, dan volgt 409 (US-04: 'Worth designing a boundary test around this distinction') |
| User stories | US-04, US-07 |
| Techniek | Use case testing en boundary value analysis (capaciteit 1: net onder en op de grens) |
| Soort, prioriteit | Randgeval, Hoog |
| Bug | [BUG-003](../../bug-reports/BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md): stap 7 geeft WAITLISTED in plaats van 409 |

| Stap | Actie | Verwacht resultaat |
|---|---|---|
| 1-3 | Admin maakt, plant en publiceert een betalende HARD_CAP-cursus met maxSubscribers 1 | 201, 200, 200 (PUBLISHED) |
| 4 | Student 1 schrijft in | 201; PENDING_PAYMENT |
| 5 | Student 2 schrijft in terwijl student 1 nog niet betaalde | 201; PENDING_PAYMENT (een onbetaalde inschrijving telt niet mee) |
| 6 | Student 1 betaalt | 201; CONFIRMED, de cursus is nu vol |
| 7 | Student 3 schrijft in | 409 Conflict |

#### TC-19 Scenario 3: wachtlijst bij een betalende cursus

| | |
|---|---|
| Regel | Bij WAITLIST komen nieuwe inschrijvingen op een volle cursus op de wachtlijst. Annuleert iemand een CONFIRMED plaats, dan schuift de oudste wachtende door naar PENDING_PAYMENT, want de cursus is betalend (US-04, US-06) |
| User stories | US-04, US-06, US-07 |
| Techniek | Use case testing en state transition testing (WAITLISTED naar PENDING_PAYMENT) |
| Soort, prioriteit | Positief, Hoog |
| Bug | [BUG-004](../../bug-reports/BUG-004-waitlist-cursus-weigert-in-plaats-van-wachtlijst.md): stap 6 geeft 409 in plaats van WAITLISTED |

| Stap | Actie | Verwacht resultaat |
|---|---|---|
| 1-3 | Admin maakt, plant en publiceert een betalende WAITLIST-cursus met maxSubscribers 1 | 201, 200, 200 (PUBLISHED) |
| 4 | Student 1 schrijft in | 201; PENDING_PAYMENT |
| 5 | Student 1 betaalt | 201 |
| 6 | Student 2 schrijft in | 201; WAITLISTED |
| 7 | Student 3 schrijft in | 201; WAITLISTED |
| 8 | Student 1 annuleert | 204 |
| 9 | Student 2 bekijkt zijn inschrijvingen | 200; PENDING_PAYMENT (oudste wachtende, betalende cursus) |
| 10 | Student 3 bekijkt zijn inschrijvingen | 200; nog altijd WAITLISTED |

### Alle requests

#### TC-20 Elke response binnen de maximale responstijd

| | |
|---|---|
| Regel | Opmerking 3 van de opdracht: één endpoint kan opvallend traag en wisselend antwoorden. Elke response moet binnen `maxResponseTimeMs` komen (standaard 2000 ms) |
| Techniek | Performance (niet-functioneel), zie 4.5 |
| Soort, prioriteit | Randgeval, Midden |
| Waar | Test-script op collectieniveau: draait na elke request, ook na setup, fixtures en opruimen |
| Bug | [BUG-006](../../bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md): de checkout (betalen) is traag en wisselend |

## 11. Traceerbaarheid

### 11.1 Geteste user stories

| User story | Testcases |
|---|---|
| US-01 | TC-02, TC-03, TC-04, TC-17 |
| US-02 | TC-05 |
| US-04 | TC-01, TC-06, TC-17, TC-18, TC-19 |
| US-05 | TC-01 |
| US-06 | TC-19 |
| US-07 | TC-07, TC-08, TC-17, TC-18, TC-19 |
| US-08 | TC-17 |
| US-09 | TC-09, TC-17 |
| US-10 | TC-01 |
| US-12 | TC-17 |
| US-13 | TC-10, TC-17 |
| US-14 | TC-11 |
| US-16 | TC-12 |
| US-20 | TC-11, TC-17 |
| US-25 | TC-13 |
| US-26 | TC-14 |
| US-27 | TC-15, TC-17 |
| US-28 | TC-14, TC-17 |
| US-33 | TC-16 |
| US-34 | TC-16 |

### 11.2 Bewust niet getest

Deze user stories hebben geen eigen testcase. Het zijn lees- of CRUD-functies zonder geld, toegang of capaciteit erachter, en de meeste draaien wel mee als setup of fixture: lukt zo'n request niet, dan wordt die setup of fixture rood.

| User story | Endpoint | Reden |
|---|---|---|
| US-03 | `GET /api/public/courses/{id}/modules` | Leesfunctie; enkel gebruikt om te controleren dat een verwijderde cursus weg is (TC-12b) |
| US-11 | `GET /api/admin/courses/{id}` | Leesfunctie voor de admin, zonder businessregel |
| US-15 | `POST /api/admin/courses/{id}/cancel` | Laag risico: annuleren verandert enkel de status, geen inschrijvingen of betalingen |
| US-17, US-18, US-19 | Modules aanmaken, bijwerken en verwijderen | CRUD zonder geld of toegang |
| US-21, US-22 | Locaties oplijsten en ophalen | Leesfuncties |
| US-23 | `POST /api/admin/locations` | Draait mee als setup; de validatie van locaties heeft laag risico |
| US-24 | `PUT /api/admin/locations/{id}` | CRUD zonder businessregel |
| US-29 | `POST /api/admin/users` | Draait mee als setup en fixture (eigen instructor en student) |
| US-30, US-31 | Accounts oplijsten en ophalen | Leesfuncties |
| US-32 | `PUT /api/admin/users/{id}` | CRUD; enkel zelf aangemaakte accounts mogen gewijzigd worden |

In het Newman-rapport begint elke testnaam met het TC-nummer, zodat elk resultaat terug te vinden is in dit plan.

## 12. Rapportering

- **Testrapport:** het htmlextra-rapport van Newman (per request en per assertion), plus een samenvatting in de GitHub Actions-run met de gefaalde tests en de responstijden per endpoint.
- **Bugrapporten:** één bestand per bug in `bug-reports/`, volgens [het template](../../bug-reports/BUG-template.md): ID, titel, user story en testcase, ernst, omgeving en datum, stappen, verwacht en werkelijk resultaat met de response.
- **Performance:** het trage endpoint komt in een apart rapport met de gemeten responstijden (minimum, mediaan, gemiddelde, maximum over meerdere runs), zie 4.5.
- Vervolgfouten (een test die faalt omdat een vorige stap al faalde) krijgen geen eigen bugrapport; het rapport van de oorzaak vermeldt ze.
