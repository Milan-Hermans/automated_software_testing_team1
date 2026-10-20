# Testplan - QAcademy API (PE 1, team 1)

| | |
|---|---|
| Project | PXL 43SWM3230 Automated Software Testing, PE 1 - Automated API Testing |
| Team | Team 1: Milan Hermans, Niek Herrebout |
| Testobject | QAcademy REST API, server team 1: https://qacademya.duckdns.org |
| Versie | 1.1 (20 oktober 2026). Versie 1.0 (12 oktober) had 66 testcases, zie [4.2](#42-selectie-van-testcases-v11) |
| Deadline | maandag 26 oktober 2026, 23:59 |

## 1. Doel

Dit plan beschrijft hoe we de REST API van QAcademy geautomatiseerd testen met Postman en Newman: wat we testen, met welke technieken en testdata, hoe de tests draaien in GitHub Actions en hoe we bevindingen rapporteren. De verwachte resultaten komen uit de 34 user stories van de SUT ([user-stories-sut.md](../../rubrics/user-stories-sut.md)), niet uit wat de API vandaag teruggeeft. Een test die faalt, is dus een afwijking van de specificatie en wordt een bugrapport; we passen een assertion nooit aan om een test groen te krijgen.

## 2. Scope

**In scope**

- Alle 34 user stories: publieke catalogus, inschrijven en betalen, examenresultaten van de student, cursus- en modulebeheer, locaties, roster, aanwezigheden, examenresultaten registreren en accountbeheer.
- Autorisatie per rol (geen token, STUDENT, INSTRUCTOR wel of niet toegewezen, ADMIN) en eigenaarschap (andermans inschrijving geeft 404).
- Niet-functioneel: de responstijd van elke request (de opdracht meldt een opvallend traag endpoint), zie [4.5](#45-performance-niet-functioneel).

**Buiten scope**

- De feature-flag-endpoints (`/api/admin/feature-flags`), op vraag van de opdracht.
- `POST /api/admin/reset-test-data`: dat gebruiken we enkel als gereedschap om de testdata op te ruimen.
- Keycloak zelf (enkel gebruikt om tokens te halen) en de Swagger-UI.
- Load- en stresstests: we meten de responstijd van elke request, maar we belasten de gedeelde server niet met veel gelijktijdige gebruikers.
- Gedrag dat de user stories uitdrukkelijk als bestaand gedrag beschrijven en niet als fout, zoals 'geen refund bij annuleren' (US-06) en 'de mock-gateway faalt nooit' (US-07).

## 3. Testomgeving en tools

| Onderdeel | Waarde |
|---|---|
| API team 1 | https://qacademya.duckdns.org (Swagger: `/swagger-ui.html`) |
| Keycloak | https://qacademy-auth.duckdns.org, realm `qacademy`, client `qacademy-test-tools` (gedeeld met team 2) |
| Testaccounts | admin.test (ADMIN), instructor.test (INSTRUCTOR), student.fresh, student.second, student.third (STUDENT). Het wachtwoord staat in de environment van team 1 voor lokaal gebruik; GitHub Actions gebruikt enkel de secret `QACADEMY_PASSWORD` |
| Postman | collectie `postman/collections/qacademy-api.postman_collection.json`, environments `postman/environments/qacademy-team1/-team2` |
| Newman | 6.x met reporters cli, htmlextra (HTML-rapport), junit en json |
| CI | GitHub Actions, `.github/workflows/assignment-1-api-tests.yml`, manueel te starten |

De collectie is herbruikbaar tegen een andere server: alles wat per server verschilt (baseUrl, tokenUrl, gebruikersnamen, wachtwoord, maximale responstijd) staat in de environment, niet in de collectie. De environment voor team 2 verschilt enkel in `baseUrl`.

## 4. Aanpak

### 4.1 Eén regel, één testcase

Elke testcase controleert één regel uit de user stories. Een testcase kan wel meerdere requests hebben; in de collectie krijgen die hetzelfde nummer met een letter (bv. TC-08a tot TC-08m). Dat is zo voor beide kanten van een grenswaarde, voor een toestandsovergang samen met de ongeldige herhaling ervan, en voor dezelfde regel op verschillende endpoints. Waar de user stories zelf een hint geven ('worth confirming', 'worth checking', 'worth probing', 'worth designing a boundary test'), hebben we een aparte testcase voorzien, omdat daar de grootste kans op bugs zit.

### 4.2 Selectie van testcases (v1.1)

Versie 1.0 had 66 testcases. Op aanraden van de lector hebben we ze herbekeken op dubbels, met een evenwicht tussen dekking en onderhoudbaarheid: elke testcase en elke request moet onderhouden worden als de API, de testdata of de volgorde van de collectie verandert. Elke testcase is getoetst aan vier vragen:

1. Dekt ze een endpoint of een regel uit de user stories die geen andere testcase dekt?
2. Zit er een risico achter (geld, toegang, capaciteit of een hint in de user story)?
3. Vindt ze een bug? Die testcases blijven altijd, met dezelfde requests en assertions.
4. Controleert een andere testcase dezelfde regel al op dezelfde manier?

We hebben bewust weinig requests geschrapt. Elke ongeldige queryparameter uit US-01 en elke validatieregel uit US-09 en US-29 staat apart in de user stories en kan apart fout geïmplementeerd zijn, dus die blijven allemaal. Wat wel verdwijnt, zijn aparte nummers voor wat eigenlijk één regel is, en één request die een andere letterlijk herhaalde. Het resultaat is **54 testcases** (178 requests in plaats van 179). Elk endpoint en elke user story blijft gedekt, en alle testcases die een bug vinden zijn behouden.

| Beslissing | v1.0 | v1.1 | Reden |
|---|---|---|---|
| Samengevoegd | TC-02, TC-03, TC-04 | TC-02 | Eén regel (verkeerde rol geeft 403), met één representatieve request per rol |
| Samengevoegd | TC-10, TC-11 | TC-08 | Beide kanten van dezelfde grenzen (size 0/100/101, age -1/120/121) horen samen; alle 13 requests blijven |
| Samengevoegd | TC-16, TC-17 | TC-13 | Twee takken van dezelfde beslissingstabel (gratis of betalend) |
| Samengevoegd | TC-21, TC-25 | TC-17 | Dezelfde eigenaarschapsregel (404, geen 403) op betalen en annuleren |
| Samengevoegd | TC-26, TC-27 | TC-21 | Eén toestandsovergang met de ongeldige herhaling |
| Samengevoegd | TC-28, TC-30 | TC-22 | Aanmaken en de uniciteit van de slug bij aanmaken |
| Samengevoegd | TC-33, TC-37 | TC-26 | Dezelfde regel: bijwerken verandert de status niet, vanuit DRAFT en vanuit PUBLISHED |
| Samengevoegd | TC-35, TC-36 | TC-28 | Eén toestandsovergang met de ongeldige herhaling |
| Samengevoegd | TC-42, TC-43 | TC-33 | Unpublish vanuit PUBLISHED en vanuit DRAFT |
| Geschrapt (dubbel) | TC-47 | TC-33c | De roster-request van TC-47 was dezelfde request als TC-42c, op dezelfde data, met dezelfde controle. De extra controle op contactgegevens zit nu in TC-33c |
| Samengevoegd | TC-58, TC-59 | TC-47 | Validatie bij het aanmaken van een account, net zoals TC-23 voor cursussen |

Volledige omzetting van v1.0 naar v1.1: 01→01, 02-04→02, 05→03, 06→04, 07→05, 08→06, 09→07, 10-11→08, 12→09, 13→10, 14→11, 15→12, 16-17→13, 18→14, 19→15, 20→16, 21+25→17, 22→18, 23→19, 24→20, 26-27→21, 28+30→22, 29→23, 31→24, 32→25, 33+37→26, 34→27, 35-36→28, 38→29, 39→30, 40→31, 41→32, 42-43+47→33, 44→34, 45→35, 46→36, 48→37, 49→38, 50→39, 51→40, 52→41, 53→42, 54→43, 55→44, 56→45, 57→46, 58-59→47, 60→48, 61→49, 62→50, 63→51, 64→52, 65→53, 66→54.

### 4.3 Testtechnieken

| Techniek | Wat we ermee doen | Voorbeelden |
|---|---|---|
| Equivalence partitioning | Eén representatieve waarde per klasse van geldige of ongeldige invoer | TC-03, TC-11, TC-22, TC-38 |
| Boundary value analysis | Testen net op en net naast een grens | size 0/100/101 en age 120/121 (TC-08), age 15/16 bij minAge 16 (TC-05), wachtwoord 8/7 tekens (TC-46, TC-47), prijs exact op de filtergrens (TC-04) |
| Decision table testing | Combinaties van voorwaarden met hun uitkomst | Inschrijven: gepubliceerd? gratis? vol? HARD_CAP of WAITLIST? al ingeschreven? (TC-13 tot TC-15, TC-51 tot TC-53); verwijderen met of zonder inschrijvingen (TC-32, TC-36, TC-40) |
| State transition testing | Geldige en ongeldige overgangen tussen statussen | Cursus DRAFT, PUBLISHED, CANCELLED (TC-26, TC-28, TC-33, TC-34); inschrijving PENDING_PAYMENT, CONFIRMED, CANCELLED (TC-19, TC-20, TC-21); account ingeschakeld en uitgeschakeld (TC-49) |
| Authorization testing | Rol en eigenaarschap per endpoint | TC-01, TC-02, TC-16, TC-17, TC-41, TC-44 |
| Error guessing | Gericht testen op de hints in de user stories | TC-10, TC-27, TC-29 |
| Use case testing (scenario) | Een langere flow over meerdere user stories, waarbij elke stap de toestand van de vorige gebruikt | TC-50 tot TC-53 |
| Performance (niet-functioneel) | Responstijd van elke request tegen een vaste grens, metingen over meerdere runs | TC-54 |

### 4.4 Wat elke test controleert

- De **statuscode** uit de user story (201 bij aanmaken, 204 bij verwijderen, 400/403/404/409 bij fouten).
- De **inhoud** van de response die de regel aantoont: status, prijs, volgorde, aantal records, enzovoort.
- Bij de belangrijkste responses ook het **JSON-schema** (CourseResponse in TC-09, SubscriptionResponse in TC-13a).
- De **responstijd** (TC-54, op elke request via het test-script van de collectie), zie 4.5.

### 4.5 Performance (niet-functioneel)

De opdracht (opmerking 3) meldt dat één endpoint opvallend trage en wisselende responstijden kan hebben. Dat testen we zo:

- **Wat:** TC-54 is een assertion in het test-script op collectieniveau en draait dus na **elke** request (178 per run): `pm.response.responseTime` moet lager zijn dan `maxResponseTimeMs`.
- **Grens:** `maxResponseTimeMs` staat in de environment (standaard 2000 ms), zodat ze per server aan te passen is zonder de collectie te wijzigen. De normale endpoints antwoorden in 30-100 ms. De grens ligt dus ver genoeg om geen vals alarm te geven door netwerkruis, en laag genoeg om een endpoint te vangen dat seconden nodig heeft.
- **Meten:** Newman bewaart de responstijd van elke request in het JSON-rapport (`response.responseTime`). De samenvatting in GitHub Actions toont per endpoint het minimum, de mediaan, het gemiddelde en het maximum, en welke requests boven de grens gingen ([`tools/newman-summary.mjs`](../../../../tools/newman-summary.mjs)).
- **Over meerdere runs:** één run zegt weinig over een wisselende responstijd. Een traag endpoint rapporteren we pas na metingen over meerdere runs (lokaal en in GitHub Actions), met min, mediaan, gemiddelde en max. Ter vergelijking nemen we telkens een paar snelle endpoints mee.
- **Rapporteren:** een overschrijding is een performance-bevinding, geen fout in de testcode, en krijgt een eigen bugrapport ([BUG-006](../../bug-reports/BUG-006-checkout-trage-en-wisselende-responstijd.md)). TC-54 staat los van de functionele assertions, zodat een trage response een functionele test niet rood maakt en omgekeerd.
- **Niet:** load- en stresstests (veel gelijktijdige gebruikers). De server en Keycloak zijn gedeeld met team 2, en de opdracht vraagt een observatie, geen belastingtest.

## 5. Testdata

De gedeelde server en de gedeelde Keycloak bepalen hoe we met testdata omgaan:

- **Elke run maakt zijn eigen data** met een unieke `runId` (bv. `t1-mg8x3k2a`) in titels, slugs en gebruikersnamen. Zo storen runs elkaar niet en tellen de catalogustests enkel de cursussen van de eigen run.
- **Begin en einde:** de run start met `reset-test-data` (inschrijvingen, betalingen, aanwezigheden en examens van vorige runs weg) en eindigt in '99 Opruimen' met een reset en het verwijderen van de eigen cursussen en locatie.
- **Gedeelde accounts blijven ongemoeid.** We gebruiken admin.test, instructor.test en de drie studenten enkel om in te loggen. Voor wijzigingen aan accounts (hernoemen, uit- en inschakelen) maken we zelf een student aan; als toegewezen instructor maken we zelf een instructor aan. Accounts kunnen niet verwijderd worden, dus '99 Opruimen' schakelt ze uit.
- **Data die enkel door een bug ontstaat** (bv. een cursus die toch aangemaakt werd terwijl 400 verwacht was) wordt onthouden en in '99 Opruimen' verwijderd of uitgeschakeld.
- **Fixtures** zijn requests die data klaarzetten voor een latere testcase, zoals een extra inschrijving. Ze tellen niet als testcase, maar controleren wel hun statuscode, zodat een mislukte voorbereiding meteen opvalt.

| Data (per run) | Doel |
|---|---|
| Locatie `<runId> Testlokaal` | Verplicht om te kunnen publiceren; ook TC-37 tot TC-40 |
| Eigen instructor `<runId>-instructor` | Toegewezen aan de cursussen (TC-41 tot TC-45, scenario 1). instructor.test blijft bewust niet toegewezen |
| Gratis cursus (prijs 0, minAge 16, gepubliceerd) | Catalogus, gratis inschrijving, annuleren van een cursus |
| Betalende cursus (prijs 150, geen minAge, gepubliceerd, modules 3/1/2) | Catalogus, betalen, unpublish, roster, aanwezigheden, examens |
| DRAFT-cursus (prijs 50) | Mag niet in de catalogus staan; inschrijven moet falen |
| Tijdelijke cursus `<runId>-temp` | Validatie, bijwerken, publiceren, modules, verwijderen |
| Eigen student `<runId>-student` (wachtwoord van exact 8 tekens) | Accountbeheer en in- en uitschakelen |
| Vier scenariocursussen | Elk scenario heeft zijn eigen cursus met de juiste capaciteit (1 of 5) |

## 6. Uitvoering

| Waar | Hoe |
|---|---|
| Postman | Environment 'QAcademy - team 1' kiezen en de hele collectie runnen |
| Lokaal met Newman | `npm ci`, daarna `npm run test:a1`; rapport in `assignments/assignment-1/reports/` |
| GitHub Actions | Actions > 'Assignment 1 - API tests (Newman)' > Run workflow, server kiezen. Het rapport (HTML, JUnit, JSON) wordt ook bij een rode build als artifact gepubliceerd |

De folders draaien in volgorde, omdat latere folders de data van eerdere gebruiken (bv. de inschrijvingen uit folder 03 in de roster van folder 04). Run daarom altijd de hele collectie.

## 7. Ingangs- en uitgangscriteria

**Ingang:** de server van team 1 en Keycloak antwoorden; de setup-requests (folder 00) slagen.

**Uitgang:**

- Alle 54 testcases zijn uitgevoerd, lokaal en via GitHub Actions.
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
| Trage of wisselende responstijden | Rode TC-54 los van de functionele resultaten | TC-54 is een aparte assertion; functionele tests blijven los beoordeeld. Metingen over meerdere runs voor we rapporteren |
| Server onbereikbaar (DuckDNS, uitval) | Run onbruikbaar | Opnieuw proberen; bij aanhoudende problemen de docent verwittigen (opdracht, opmerking 4) |

## 9. Testcases (54)

29 testcases hebben een positieve kant, 27 een negatieve kant en 10 zijn een randgeval (sommige testcases tellen in twee groepen). Prioriteit: **Hoog** = geld, toegang of capaciteit (US-04, US-06, US-07, autorisatie en scenario's), **Midden** = overige businessregels en validatie, **Laag** = eenvoudige lees- of CRUD-functies.

### 01 Autorisatie

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-01 | US-05 | Zonder token geen toegang tot een beschermd endpoint | Authorization testing | Negatief | Hoog | 401 Unauthorized |
| TC-02 | US-10, US-09, US-04 | Een verkeerde rol krijgt geen toegang: student naar een admin-endpoint (a), instructor maakt een cursus aan (b), admin schrijft zich in (c) | Authorization testing | Negatief | Hoog | 403 Forbidden voor alle drie |

### 02 Publieke catalogus (US-01 - US-03)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-03 | US-01 | Catalogus toont enkel PUBLISHED cursussen, met de juiste envelope en standaardwaarden (page 0, size 20) | Equivalence partitioning | Positief | Midden | 200; enkel de 2 gepubliceerde cursussen van de run, DRAFT ontbreekt |
| TC-04 | US-01 | Filters combineren met AND; prijsgrenzen zijn inclusief | Decision table testing + boundary value analysis | Randgeval | Midden | free=true en maxPrice=149.99 geven enkel de gratis cursus; minPrice=maxPrice=150 geeft enkel de betalende |
| TC-05 | US-01 | Leeftijdsfilter: cursus met minAge 16 verschijnt vanaf age=16, minAge null altijd | Boundary value analysis | Randgeval | Midden | age=15: enkel de cursus zonder minAge; age=16: beide |
| TC-06 | US-01 | Sorteren op prijs, oplopend en aflopend | Equivalence partitioning | Positief | Laag | Volgorde volgt de prijs |
| TC-07 | US-01 | Paginering: tweede pagina met size=1, standaard gesorteerd op titel | Boundary value analysis | Randgeval | Midden | 1 resultaat (de tweede titel), page=1, totalPages=2 |
| TC-08 | US-01 | Queryparameters: ongeldige waarden geweigerd, geldige grenswaarden en onbekende parameters aanvaard | Boundary value analysis + equivalence partitioning | Negatief + randgeval | Midden | 400 voor size 0/101, page -1, age -1/121, minPrice -1, minPrice > maxPrice, onbekend sorteerveld, ongeldige richting, minPrice=abc (a-j); 200 voor size=100, age=120 en een onbekende parameter (k-m) |
| TC-09 | US-02 | Detail van een gepubliceerde cursus komt overeen met de aangemaakte data | Equivalence partitioning | Positief | Midden | 200; velden en JSON-schema kloppen |
| TC-10 | US-02 | Een DRAFT-cursus is opvraagbaar via haar id | Error guessing (hint in US-02) | Randgeval | Midden | 200 met status DRAFT (detail filtert niet op status) |
| TC-11 | US-02 | Onbekende cursus-id | Equivalence partitioning | Negatief | Laag | 404 Not Found |
| TC-12 | US-03 | Modules staan in volgorde van sequenceIndex en bevatten geen prijs | Equivalence partitioning | Positief | Midden | 200; modules 1, 2, 3 (aangemaakt als 3, 1, 2), geen price-veld |

### 03 Student - inschrijven en betalen (US-04 - US-07)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-13 | US-04 | Inschrijven op een gratis (a) en op een betalende (b) cursus | Decision table testing | Positief | Hoog | 201; gratis: CONFIRMED en geldig volgens het JSON-schema; betalend: PENDING_PAYMENT met prijs 150 |
| TC-14 | US-04 | Inschrijven op een niet-gepubliceerde (DRAFT) cursus | Decision table testing | Negatief | Hoog | 409 Conflict |
| TC-15 | US-04 | Tweede actieve inschrijving op dezelfde cursus | Decision table testing | Negatief | Hoog | 409 Conflict |
| TC-16 | US-05 | Een student ziet enkel zijn eigen inschrijvingen | Authorization testing | Positief | Hoog | student 1 ziet zijn 2 inschrijvingen, student 2 ziet ze niet |
| TC-17 | US-07, US-06 | Andermans inschrijving betalen (a) of annuleren (b) | Authorization testing | Negatief | Hoog | 404 Not Found voor beide (geen 403, eigenaarschap lekt niet) |
| TC-18 | US-07 | Betalen met WALLET (saldo is altijd 0) | Equivalence partitioning | Negatief | Hoog | 409 Conflict (insufficient wallet balance) |
| TC-19 | US-07 | Betalen met EXTERNAL | State transition testing | Positief | Hoog | 201; payment PAID, subscriptionStatus CONFIRMED, bedrag = cursusprijs |
| TC-20 | US-07 | Betalen kan enkel vanuit PENDING_PAYMENT | State transition testing (hint in US-07) | Negatief | Hoog | 409 voor een CONFIRMED (a) en een CANCELLED (b) inschrijving |
| TC-21 | US-06, US-05 | Eigen inschrijving annuleren, daarna opnieuw annuleren | State transition testing | Positief + negatief | Hoog | 204; daarna status CANCELLED in /subscriptions/me; tweede keer 409 |

### 04 Admin - cursussen en modules (US-09 - US-20)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-22 | US-09 | Cursus aanmaken; een tweede cursus met dezelfde slug wordt geweigerd | Equivalence partitioning | Positief + negatief | Midden | 201; status DRAFT, locatie/data/capaciteit/instructors leeg; dubbele slug: 409 |
| TC-23 | US-09 | Validatie bij aanmaken | Boundary value analysis + equivalence partitioning | Negatief | Midden | 400 voor slug niet in kebab-case, lege titel, prijs -1, minAge 121 |
| TC-24 | US-13 | Publiceren terwijl locatie, data en capaciteit ontbreken | Decision table testing | Negatief | Midden | 400 Bad Request |
| TC-25 | US-12 | Bijwerken met een einddatum vóór de startdatum | Boundary value analysis | Negatief | Midden | 400 Bad Request |
| TC-26 | US-12 | Cursus bijwerken: velden worden opgeslagen, slug blijft ongewijzigd, status verandert niet (vanuit DRAFT en vanuit PUBLISHED) | Equivalence partitioning + state transition testing | Positief + randgeval | Midden | 200; nieuwe waarden, oorspronkelijke slug, status blijft DRAFT (a) en blijft PUBLISHED (b) |
| TC-27 | US-12 | instructorIds vervangt de bestaande set (niet aanvullen) | Error guessing (hint in US-12) | Randgeval | Midden | 200; met een lege lijst zijn alle instructors weg |
| TC-28 | US-13 | Volledig ingevulde DRAFT-cursus publiceren, daarna opnieuw publiceren | State transition testing | Positief + negatief | Midden | 200 met status PUBLISHED; tweede keer 409 |
| TC-29 | US-17 | Modules toevoegen; een dubbele sequenceIndex wordt aanvaard | Error guessing (hint in US-17) | Randgeval | Midden | 201 voor beide; beide modules in de lijst |
| TC-30 | US-18 | Module bijwerken via haar eigen id | Equivalence partitioning | Positief | Laag | 200; nieuwe titel zichtbaar in de modulelijst |
| TC-31 | US-19 | Module verwijderen | State transition testing | Positief + negatief | Midden | 204; module weg uit de lijst; tweede keer 404 |
| TC-32 | US-16 | Cursus zonder inschrijvingen verwijderen | Decision table testing | Positief | Midden | 204; daarna 404 op de modules van die cursus |
| TC-33 | US-14, US-20 | Unpublish: gepubliceerde cursus met inschrijvingen terug naar DRAFT; unpublish van een DRAFT-cursus | State transition testing | Positief + negatief | Midden | 200; status DRAFT, weg uit de catalogus, roster toont nog 1 CONFIRMED en 1 PENDING_PAYMENT met e-mail en naam (c); DRAFT-cursus: 409 (d) |
| TC-34 | US-15 | Cursus annuleren met een actieve inschrijving | State transition testing | Positief | Midden | 200; status CANCELLED, inschrijving blijft CONFIRMED |
| TC-35 | US-10, US-11 | Admin ziet cursussen in elke status | Equivalence partitioning | Positief | Midden | Lijst bevat DRAFT en CANCELLED; detail van CANCELLED geeft 200 |
| TC-36 | US-16 | Cursus verwijderen die enkel nog geannuleerde inschrijvingen heeft | Decision table testing | Negatief | Midden | 409 Conflict (elke inschrijving ooit blokkeert) |

### 05 Admin - locaties (US-21 - US-25)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-37 | US-21, US-22, US-23 | Locatie aanmaken (setup, stap a), ophalen en terugvinden in de lijst | Equivalence partitioning | Positief | Laag | 201; detail en lijst bevatten dezelfde gegevens |
| TC-38 | US-23 | Locatie aanmaken zonder verplicht veld (name) | Equivalence partitioning | Negatief | Midden | 400 Bad Request |
| TC-39 | US-24 | Locatie bijwerken; zonder verplicht veld (city) geweigerd | Equivalence partitioning | Positief + negatief | Laag | 200 met nieuwe capaciteit; 400 zonder city |
| TC-40 | US-25 | Locatie verwijderen: in gebruik geweigerd, ongebruikt toegestaan | Decision table testing | Positief + negatief | Midden | 409 als een cursus ernaar verwijst; 204 en daarna 404 voor een ongebruikte |

### 06 Aanwezigheden en examenresultaten (US-26 - US-28, US-08)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-41 | US-26 | Aanwezigheden lezen: admin en toegewezen instructor wel, andere instructor niet | Authorization testing + decision table testing | Positief + negatief | Hoog | 200, 200, 403 |
| TC-42 | US-27 | Aanwezigheid registreren is een upsert en markedBy is de aanroeper | Equivalence partitioning | Positief | Midden | Na PRESENT en daarna ABSENT: 1 record met ABSENT, markedByUserId = instructor |
| TC-43 | US-27 | Aanwezigheid registreren voor een student met PENDING_PAYMENT | Decision table testing | Negatief | Midden | 400 Bad Request |
| TC-44 | US-28 | Niet-toegewezen instructor registreert een examenresultaat | Authorization testing | Negatief | Hoog | 403 Forbidden |
| TC-45 | US-28, US-08 | Examenresultaat is een upsert per student en cursus; de student ziet het | State transition testing | Positief | Midden | Na 45/false en 80/true: 1 resultaat met 80 en passed=true in /exam-results/me |

### 07 Admin - accounts (US-29 - US-34)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-46 | US-29, US-30, US-31 | Student-account aanmaken met een wachtwoord van exact 8 tekens, terugvinden en inloggen | Boundary value analysis + equivalence partitioning | Positief | Midden | 201; account in lijst en detail; token-aanvraag geeft 200 |
| TC-47 | US-29 | Validatie bij account aanmaken: rol ADMIN (a) en een wachtwoord van 7 tekens (b) | Equivalence partitioning + boundary value analysis | Negatief | Midden | 400 Bad Request voor beide |
| TC-48 | US-32 | Account hernoemen; rol wijzigen naar ADMIN geweigerd | Equivalence partitioning | Positief + negatief | Midden | 200 met nieuwe naam; 400 voor rol ADMIN |
| TC-49 | US-34, US-33 | Uitgeschakeld account kan niet inloggen, opnieuw ingeschakeld wel | State transition testing | Positief + negatief | Midden | disable: token-aanvraag 400 invalid_grant; enable: token 200 |

### 08 Scenario's

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-50 | US-09, US-12, US-13, US-01, US-04, US-07, US-20, US-27, US-28, US-08 | Scenario 1: van nieuwe cursus tot zichtbaar examenresultaat | Use case testing (scenario) | Positief | Hoog | Elke stap slaagt; de student ziet zijn resultaat en een CONFIRMED inschrijving |
| TC-51 | US-04, US-07 | Scenario 2: HARD_CAP-capaciteit telt enkel CONFIRMED inschrijvingen | Use case testing + boundary value analysis | Randgeval | Hoog | Bij max 1: tweede PENDING_PAYMENT toegestaan; na betaling is de cursus vol (409) |
| TC-52 | US-04, US-06, US-07 | Scenario 3: wachtlijst bij een betalende cursus, de oudste schuift door | Use case testing + state transition testing | Positief | Hoog | Na annulering: oudste wachtende PENDING_PAYMENT, de andere blijft WAITLISTED |
| TC-53 | US-04, US-06 | Scenario 4: wachtlijst bij een gratis cursus | Use case testing + decision table testing | Positief | Hoog | Na annulering: de wachtende student is meteen CONFIRMED |

### Alle requests (collectie-test)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-54 | alle | Elke response komt binnen de maximale responstijd (maxResponseTimeMs, standaard 2000 ms) | Performance (niet-functioneel) | Randgeval | Midden | Responstijd < 2000 ms; overschrijdingen worden een performance-bevinding (zie 4.5) |

## 10. Scenario's in detail

**TC-50 Scenario 1 - Van nieuwe cursus tot examenresultaat** (het voorbeeld 'enroll, pay, attend, certificate' uit hoofdstuk 1)

1. Admin maakt een betalende cursus aan (99 EUR, HARD_CAP).
2. Admin plant ze in: locatie, data, max 5, eigen instructor toegewezen.
3. Admin publiceert de cursus.
4. De cursus verschijnt in de publieke catalogus.
5. Student 3 schrijft in: PENDING_PAYMENT.
6. Student 3 betaalt met EXTERNAL: CONFIRMED.
7. Admin ziet student 3 als CONFIRMED in de roster.
8. De instructor registreert student 3 als PRESENT.
9. De instructor registreert een examenresultaat (90, geslaagd).
10. Student 3 ziet het resultaat in `/exam-results/me`.
11. Student 3 ziet een CONFIRMED inschrijving in `/subscriptions/me`.

**TC-51 Scenario 2 - HARD_CAP telt enkel CONFIRMED** (US-04: 'worth designing a boundary test around this distinction')

1. Admin maakt, plant en publiceert een betalende HARD_CAP-cursus met maxSubscribers 1.
2. Student 1 schrijft in: PENDING_PAYMENT.
3. Student 2 schrijft in: ook PENDING_PAYMENT, want een onbetaalde inschrijving telt niet mee.
4. Student 1 betaalt: CONFIRMED, de cursus is nu vol.
5. Student 3 schrijft in: 409.

**TC-52 Scenario 3 - Wachtlijst bij een betalende cursus**

1. Admin maakt, plant en publiceert een betalende WAITLIST-cursus met maxSubscribers 1.
2. Student 1 schrijft in en betaalt: CONFIRMED.
3. Student 2 en daarna student 3 schrijven in: allebei WAITLISTED.
4. Student 1 annuleert.
5. Student 2, de oudste op de wachtlijst, schuift door naar PENDING_PAYMENT (betalende cursus).
6. Student 3 blijft WAITLISTED.

**TC-53 Scenario 4 - Wachtlijst bij een gratis cursus** (andere tak van dezelfde decision table)

1. Admin maakt, plant en publiceert een gratis WAITLIST-cursus met maxSubscribers 1.
2. Student 1 schrijft in: CONFIRMED.
3. Student 2 schrijft in: WAITLISTED.
4. Student 1 annuleert.
5. Student 2 is meteen CONFIRMED.

## 11. Traceerbaarheid

Elke user story is door minstens één testcase gedekt.

| User story | Testcases |
|---|---|
| US-01 | TC-03, TC-04, TC-05, TC-06, TC-07, TC-08, TC-50 |
| US-02 | TC-09, TC-10, TC-11 |
| US-03 | TC-12 |
| US-04 | TC-02, TC-13, TC-14, TC-15, TC-50, TC-51, TC-52, TC-53 |
| US-05 | TC-01, TC-16, TC-21 |
| US-06 | TC-17, TC-21, TC-52, TC-53 |
| US-07 | TC-17, TC-18, TC-19, TC-20, TC-50, TC-51, TC-52 |
| US-08 | TC-45, TC-50 |
| US-09 | TC-02, TC-22, TC-23, TC-50 |
| US-10 | TC-02, TC-35 |
| US-11 | TC-35 |
| US-12 | TC-25, TC-26, TC-27, TC-50 |
| US-13 | TC-24, TC-28, TC-50 |
| US-14 | TC-33 |
| US-15 | TC-34 |
| US-16 | TC-32, TC-36 |
| US-17 | TC-29 |
| US-18 | TC-30 |
| US-19 | TC-31 |
| US-20 | TC-33, TC-50 |
| US-21 | TC-37 |
| US-22 | TC-37 |
| US-23 | TC-37, TC-38 |
| US-24 | TC-39 |
| US-25 | TC-40 |
| US-26 | TC-41 |
| US-27 | TC-42, TC-43, TC-50 |
| US-28 | TC-44, TC-45, TC-50 |
| US-29 | TC-46, TC-47 |
| US-30 | TC-46 |
| US-31 | TC-46 |
| US-32 | TC-48 |
| US-33 | TC-49 |
| US-34 | TC-49 |

In het Newman-rapport begint elke testnaam met het TC-nummer, zodat elk resultaat terug te vinden is in dit plan.

## 12. Rapportering

- **Testrapport:** het htmlextra-rapport van Newman (per request en per assertion), plus een samenvatting in de GitHub Actions-run met de gefaalde tests en de responstijden per endpoint.
- **Bugrapporten:** één bestand per bug in `bug-reports/`, volgens [het template](../../bug-reports/BUG-template.md): ID, titel, user story en testcase, ernst, omgeving en datum, stappen, verwacht en werkelijk resultaat met de response.
- **Performance:** het trage endpoint komt in een apart rapport met de gemeten responstijden (minimum, mediaan, gemiddelde, maximum over meerdere runs), zie 4.5.
- Vervolgfouten (een test die faalt omdat een vorige stap al faalde) krijgen geen eigen bugrapport; het rapport van de oorzaak vermeldt ze.
