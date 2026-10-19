# Testplan - QAcademy API (PE 1, team 1)

| | |
|---|---|
| Project | PXL 43SWM3230 Automated Software Testing, PE 1 - Automated API Testing |
| Team | Team 1: Milan Hermans, Niek Herrebout |
| Testobject | QAcademy REST API, server team 1: https://qacademya.duckdns.org |
| Versie | 1.1 (19 oktober 2026) |
| Deadline | maandag 26 oktober 2026, 23:59 |

| Versie | Datum | Wijziging |
|---|---|---|
| 1.0 | 12/10/2026 | Eerste versie, 66 testcases |
| 1.1 | 19/10/2026 | Testcases herbekeken: overbodige geschrapt, testcases die dezelfde regel controleren samengevoegd en alles hernummerd naar 51 testcases (zie §4.2). Alle endpoints en user stories blijven gedekt, net als elke testcase die een bug vindt |

## 1. Doel

Dit plan beschrijft hoe we de REST API van QAcademy geautomatiseerd testen met Postman en Newman. Het legt vast wat we testen, met welke technieken en testdata, hoe de tests in GitHub Actions draaien en hoe we bevindingen rapporteren. De verwachte resultaten halen we uit de 34 user stories van de SUT ([user-stories-sut.md](../../rubrics/user-stories-sut.md)), niet uit wat de API vandaag teruggeeft. Een test die faalt, wijkt dus af van de specificatie en wordt een bugrapport. Een assertion passen we nooit aan om een test groen te krijgen.

## 2. Scope

**In scope**

- Alle 34 user stories, dus alle 34 endpoints: publieke catalogus, inschrijven en betalen, examenresultaten van de student, cursus- en modulebeheer, locaties, roster, aanwezigheden, examenresultaten registreren en accountbeheer. In §11 staat per endpoint welke testcases het dekken.
- Autorisatie per rol (geen token, STUDENT, INSTRUCTOR toegewezen of niet, ADMIN) en eigenaarschap: andermans inschrijving geeft 404.
- Niet-functioneel: de responstijd van elke request. De opdracht meldt een opvallend traag endpoint.

**Buiten scope**

- De feature-flag-endpoints (`/api/admin/feature-flags`), op vraag van de opdracht.
- `POST /api/admin/reset-test-data`: dat gebruiken we enkel als gereedschap om de testdata op te ruimen.
- Keycloak zelf (enkel gebruikt om tokens te halen) en de Swagger-UI.
- Load- en stresstests: we meten de responstijd per request, maar belasten de gedeelde server niet.
- Gedrag dat de user stories uitdrukkelijk als bestaand gedrag beschrijven en niet als fout, zoals 'geen refund bij annuleren' (US-06) en 'de mock-gateway faalt nooit' (US-07).

## 3. Testomgeving en tools

| Onderdeel | Waarde |
|---|---|
| API team 1 | https://qacademya.duckdns.org (Swagger: `/swagger-ui.html`) |
| Keycloak | https://qacademy-auth.duckdns.org, realm `qacademy`, client `qacademy-test-tools` (gedeeld met team 2) |
| Testaccounts | admin.test (ADMIN), instructor.test (INSTRUCTOR), student.fresh, student.second, student.third (STUDENT). Het wachtwoord staat in de environment van team 1 voor lokaal gebruik. GitHub Actions gebruikt enkel de secret `QACADEMY_PASSWORD` |
| Postman | collectie `postman/collections/qacademy-api.postman_collection.json`, environments `postman/environments/qacademy-team1/-team2` |
| Newman | 6.x met de reporters cli, htmlextra (HTML-rapport), junit en json |
| CI | GitHub Actions, `.github/workflows/assignment-1-api-tests.yml`, manueel te starten |

De collectie is herbruikbaar tegen een andere server. Alles wat per server verschilt (baseUrl, tokenUrl, gebruikersnamen, wachtwoord, maximale responstijd) staat in de environment, niet in de collectie. De environment van team 2 verschilt enkel in `baseUrl`.

## 4. Aanpak

### 4.1 Eén regel, één testcase

Elke testcase controleert één regel uit de user stories. Een testcase kan wel uit meerdere requests bestaan. In de collectie hebben die dezelfde TC-nummer met een letter (TC-07a tot TC-07f), bijvoorbeeld beide kanten van een grenswaarde of een toestandsovergang en de ongeldige herhaling ervan. Waar de user stories zelf een hint geven ('worth confirming', 'worth checking', 'worth probing', 'worth designing a boundary test'), voorzien we een aparte testcase, omdat daar de grootste kans op bugs zit.

### 4.2 Selectie van testcases

Versie 1.0 had 66 testcases. Elke testcase moet onderhouden worden: bij een wijziging aan de API, aan de testdata of aan de volgorde van de collectie. Daarom hebben we elke testcase getoetst aan vier vragen:

1. Dekt ze een endpoint of een regel uit de user stories die geen andere testcase dekt?
2. Zit er een risico achter (geld, toegang, capaciteit of een hint in de user story)?
3. Vindt ze een bug? Die testcases blijven altijd.
4. Controleert een andere testcase dezelfde regel al op dezelfde manier?

Het resultaat is 51 testcases. Elk endpoint en elke user story blijft gedekt, en alle testcases die een bug vinden zijn behouden.

| Beslissing | Testcases (nummering van v1.0) | Reden |
|---|---|---|
| Geschrapt | Sorteren op prijs (TC-08) | Prioriteit laag. Sorteren wordt al gecontroleerd door de standaardsortering op titel (nu TC-06) |
| Geschrapt | Onbekende cursus-id geeft 404 (TC-14) | Een algemene 404 die TC-29, TC-30 en TC-37 al controleren |
| Geschrapt | Gepubliceerde cursus bijwerken (TC-37) | Kleine regel zonder hint; PUT is al gedekt door TC-23 tot TC-25 |
| Geschrapt | Roster (TC-47) | Dezelfde request als TC-31c en TC-47 stap 7. De controle op contactgegevens zit nu in TC-47 stap 7 |
| Geschrapt | Locatie zonder naam (TC-49) | Dezelfde equivalentieklasse (verplicht veld ontbreekt) als TC-36b |
| Samengevoegd | Verkeerde rol geeft 403 (TC-02, 03, 04) | Eén regel, één representatieve request per rol: nu TC-02 |
| Samengevoegd en ingekort | Ongeldige en geldige queryparameters (TC-10, 11) | Van 13 naar 6 requests: enkel de grenswaarden, telkens net op en net naast de grens (nu TC-07). De andere ongeldige waarden vallen in dezelfde equivalentieklasse |
| Samengevoegd | Inschrijven gratis en betalend (TC-16, 17) | Twee takken van dezelfde beslissingstabel: nu TC-11 |
| Samengevoegd | Andermans inschrijving betalen of annuleren (TC-21, 25) | Dezelfde eigenaarschapsregel: nu TC-15 |
| Samengevoegd | Annuleren en opnieuw annuleren (TC-26, 27) | Eén toestandsovergang met de ongeldige herhaling: nu TC-19 |
| Samengevoegd | Cursus aanmaken en dubbele slug (TC-28, 30) | Nu TC-20 |
| Samengevoegd en ingekort | Validatie bij aanmaken (TC-29) | Van 4 naar 2 requests: één ongeldige klasse (slug) en één grenswaarde (minAge 121): nu TC-21 |
| Samengevoegd | Publiceren en opnieuw publiceren (TC-35, 36) | Eén toestandsovergang: nu TC-26 |
| Samengevoegd | Unpublish en unpublish van een DRAFT-cursus (TC-42, 43) | Eén toestandsovergang: nu TC-31 |
| Samengevoegd | Account met rol ADMIN en wachtwoord van 7 tekens (TC-58, 59, 60b) | Validatie bij aanmaken, zoals TC-21: nu TC-44. De regel 'geen ADMIN-rol' controleren we bij het aanmaken, het pad met het grootste risico |

### 4.3 Testtechnieken

| Techniek | Wat we ermee doen | Voorbeelden |
|---|---|---|
| Equivalence partitioning | Eén representatieve waarde per klasse van geldige of ongeldige invoer | TC-03, TC-21, TC-33, TC-36 |
| Boundary value analysis | Testen net op en net naast een grens | size 0/100/101 en age 120/121 (TC-07), age 15/16 bij minAge 16 (TC-05), wachtwoord 8/7 tekens (TC-43, TC-44), prijs exact op de filtergrens (TC-04), minAge 121 (TC-21) |
| Decision table testing | Combinaties van voorwaarden met hun uitkomst | Inschrijven: gepubliceerd? gratis? vol? HARD_CAP of WAITLIST? al ingeschreven? (TC-11 tot TC-13, TC-48 tot TC-50); verwijderen met of zonder inschrijvingen (TC-30, TC-34, TC-37) |
| State transition testing | Geldige en ongeldige overgangen tussen statussen | Cursus DRAFT, PUBLISHED, CANCELLED (TC-26, TC-31, TC-32); inschrijving PENDING_PAYMENT, CONFIRMED, CANCELLED (TC-17, TC-18, TC-19); account ingeschakeld en uitgeschakeld (TC-46) |
| Authorization testing | Rol en eigenaarschap per endpoint | TC-01, TC-02, TC-14, TC-15, TC-38, TC-41 |
| Error guessing | Gericht testen op de hints in de user stories | TC-09, TC-18, TC-25, TC-27 |
| Use case testing (scenario) | Een langere flow over meerdere user stories, waarbij elke stap verder bouwt op de toestand van de vorige | TC-47 tot TC-50 |

### 4.4 Wat elke test controleert

- De **statuscode** uit de user story: 201 bij aanmaken, 204 bij verwijderen, 400/403/404/409 bij fouten.
- De **inhoud** van de response die de regel aantoont: status, prijs, volgorde, aantal records, enzovoort.
- Bij de belangrijkste responses ook het **JSON-schema**: CourseResponse in TC-08, SubscriptionResponse in TC-11a.
- De **responstijd** (TC-51, via het test-script van de collectie op elke request): lager dan `maxResponseTimeMs`, standaard 2000 ms.

## 5. Testdata

De server en Keycloak zijn gedeeld. Daarom gaan we zo met testdata om:

- **Elke run maakt zijn eigen data**, met een unieke `runId` (bv. `t1-mg8x3k2a`) in titels, slugs en gebruikersnamen. Zo storen runs elkaar niet, en tellen de catalogustests enkel de cursussen van de eigen run.
- **Begin en einde:** de run start met `reset-test-data`, zodat inschrijvingen, betalingen, aanwezigheden en examens van vorige runs weg zijn. Hij eindigt in '99 Opruimen' met een reset en het verwijderen van de eigen cursussen en locatie.
- **Gedeelde accounts blijven ongemoeid.** We gebruiken admin.test, instructor.test en de drie studenten enkel om in te loggen. Voor wijzigingen aan accounts (hernoemen, uit- en inschakelen) maken we zelf een student aan, en als toegewezen instructor maken we zelf een instructor aan. Accounts kunnen niet verwijderd worden, dus '99 Opruimen' schakelt ze uit.
- **Data die enkel door een bug ontstaat** wordt onthouden en in '99 Opruimen' verwijderd of uitgeschakeld. Een voorbeeld is een cursus die toch aangemaakt werd terwijl 400 verwacht was.
- **Fixtures** zijn requests die data klaarzetten voor een latere testcase, zoals een extra inschrijving. Ze tellen niet als testcase, maar controleren wel hun statuscode, zodat een mislukte voorbereiding meteen opvalt.

| Data (per run) | Doel |
|---|---|
| Locatie `<runId> Testlokaal` | Verplicht om te kunnen publiceren; ook TC-35 tot TC-37 |
| Eigen instructor `<runId>-instructor` | Toegewezen aan de cursussen (TC-38 tot TC-42, scenario 1). instructor.test blijft bewust niet toegewezen |
| Gratis cursus (prijs 0, minAge 16, gepubliceerd) | Catalogus, gratis inschrijving, een cursus annuleren |
| Betalende cursus (prijs 150, geen minAge, gepubliceerd, modules 3/1/2) | Catalogus, betalen, unpublish, roster, aanwezigheden, examens |
| DRAFT-cursus (prijs 50) | Mag niet in de catalogus staan; inschrijven moet falen |
| Tijdelijke cursus `<runId>-temp` | Validatie, bijwerken, publiceren, modules, verwijderen |
| Eigen student `<runId>-student` (wachtwoord van exact 8 tekens) | Accountbeheer en in- en uitschakelen |
| Vier scenariocursussen | Elk scenario heeft een eigen cursus met de juiste capaciteit (1 of 5) |

## 6. Uitvoering

| Waar | Hoe |
|---|---|
| Postman | Environment 'QAcademy - team 1' kiezen en de hele collectie runnen |
| Lokaal met Newman | `npm ci`, daarna `npm run test:a1`; het rapport komt in `assignments/assignment-1/reports/` |
| GitHub Actions | Actions > 'Assignment 1 - API tests (Newman)' > Run workflow, server kiezen. Het rapport (HTML, JUnit, JSON) wordt ook bij een rode build als artifact gepubliceerd |

De folders draaien in volgorde, omdat latere folders de data van eerdere gebruiken. Zo komen de inschrijvingen uit folder 03 terug in de roster van folder 04. Run daarom altijd de hele collectie.

## 7. Ingangs- en uitgangscriteria

**Ingang:** de server van team 1 en Keycloak antwoorden, en de setup-requests (folder 00) slagen.

**Uitgang:**

- Alle 51 testcases zijn uitgevoerd, lokaal en via GitHub Actions.
- Elke rode test is ofwel een bug in de SUT met een bugrapport in `bug-reports/`, ofwel een fout in de testcode die opgelost is.
- Het trage endpoint is gemeten en als performance-bevinding gerapporteerd.
- Het testrapport van de laatste run hangt als artifact aan een GitHub Actions-run.

## 8. Risico's

| Risico | Gevolg | Maatregel |
|---|---|---|
| Token verloopt tijdens de run (ca. 5 minuten) | Plots 401 op alle requests | Het collectiescript vraagt 30 s voor het verloopt een nieuw token aan |
| Data van een vorige of afgebroken run | Verkeerde aantallen in de catalogus, 409 op slugs | Unieke runId per run, reset bij de start |
| Gedeelde Keycloak met team 2 | Een test die gedeelde accounts wijzigt, breekt het werk van team 2 | Enkel zelf aangemaakte accounts wijzigen |
| Een bug in een vroege stap blokkeert latere stappen | Vervolgfouten die geen eigen bug zijn | Bij de analyse eerst de vroegste rode test bekijken; vervolgfouten krijgen geen apart bugrapport |
| Trage of wisselende responstijden | Rode TC-51 los van de functionele resultaten | TC-51 is een aparte assertion; de functionele tests worden los beoordeeld |
| Server onbereikbaar (DuckDNS, uitval) | Run onbruikbaar | Opnieuw proberen; bij aanhoudende problemen de docent verwittigen (opdracht, opmerking 4) |

## 9. Testcases (51)

Verdeling: 28 testcases hebben een positieve kant, 24 een negatieve kant en 9 zijn randgevallen. Sommige testcases hebben een positieve en een negatieve kant. Prioriteit: **Hoog** = geld, toegang of capaciteit (US-04, US-06, US-07, autorisatie en de scenario's), **Midden** = overige businessregels en validatie, **Laag** = eenvoudige lees- of CRUD-functies.

### 01 Autorisatie

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-01 | US-05 | Zonder token geen toegang tot een beschermd endpoint | Authorization testing | Negatief | Hoog | 401 Unauthorized |
| TC-02 | US-10, US-09, US-04 | Een verkeerde rol krijgt geen toegang: student naar een admin-endpoint, instructor maakt een cursus aan, admin schrijft zich in | Authorization testing | Negatief | Hoog | 403 Forbidden voor alle drie |

### 02 Publieke catalogus (US-01 - US-03)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-03 | US-01 | Catalogus toont enkel PUBLISHED cursussen, met de juiste envelope en standaardwaarden (page 0, size 20) | Equivalence partitioning | Positief | Midden | 200; enkel de 2 gepubliceerde cursussen van de run, de DRAFT-cursus ontbreekt |
| TC-04 | US-01 | Filters combineren met AND; prijsgrenzen zijn inclusief | Decision table testing + boundary value analysis | Randgeval | Midden | free=true en maxPrice=149.99 geven enkel de gratis cursus; minPrice=maxPrice=150 geeft enkel de betalende |
| TC-05 | US-01 | Leeftijdsfilter: een cursus met minAge 16 verschijnt vanaf age=16, een cursus met minAge null altijd | Boundary value analysis | Randgeval | Midden | age=15: enkel de cursus zonder minAge; age=16: beide |
| TC-06 | US-01 | Paginering: tweede pagina met size=1, standaard gesorteerd op titel | Boundary value analysis | Randgeval | Midden | 1 resultaat (de tweede titel), page=1, totalPages=2 |
| TC-07 | US-01 | Grenzen van de queryparameters: net buiten de grens geweigerd, op de grens aanvaard | Boundary value analysis | Negatief + randgeval | Midden | 400 voor size 0, size 101, age 121 en minPrice > maxPrice; 200 voor size 100 en age 120 |
| TC-08 | US-02 | Detail van een gepubliceerde cursus komt overeen met de aangemaakte data | Equivalence partitioning | Positief | Midden | 200; velden en JSON-schema kloppen |
| TC-09 | US-02 | Een DRAFT-cursus is opvraagbaar via haar id | Error guessing (hint in US-02) | Randgeval | Midden | 200 met status DRAFT (het detail filtert niet op status) |
| TC-10 | US-03 | Modules staan in volgorde van sequenceIndex en bevatten geen prijs | Equivalence partitioning | Positief | Midden | 200; modules 1, 2, 3 (aangemaakt als 3, 1, 2), geen price-veld |

### 03 Student - inschrijven en betalen (US-04 - US-07)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-11 | US-04 | Inschrijven op een gratis en op een betalende cursus | Decision table testing | Positief | Hoog | 201; gratis: CONFIRMED en geldig volgens het JSON-schema; betalend: PENDING_PAYMENT met prijs 150 |
| TC-12 | US-04 | Inschrijven op een niet-gepubliceerde (DRAFT) cursus | Decision table testing | Negatief | Hoog | 409 Conflict |
| TC-13 | US-04 | Tweede actieve inschrijving op dezelfde cursus | Decision table testing | Negatief | Hoog | 409 Conflict |
| TC-14 | US-05 | Een student ziet enkel zijn eigen inschrijvingen | Authorization testing | Positief | Hoog | Student 1 ziet zijn 2 inschrijvingen, student 2 ziet ze niet |
| TC-15 | US-07, US-06 | Andermans inschrijving betalen of annuleren | Authorization testing | Negatief | Hoog | 404 Not Found voor beide (geen 403, eigenaarschap lekt niet) |
| TC-16 | US-07 | Betalen met WALLET (het saldo is altijd 0) | Equivalence partitioning | Negatief | Hoog | 409 Conflict (insufficient wallet balance) |
| TC-17 | US-07 | Betalen met EXTERNAL | State transition testing | Positief | Hoog | 201; payment PAID, subscriptionStatus CONFIRMED, bedrag = cursusprijs |
| TC-18 | US-07 | Betalen kan enkel vanuit PENDING_PAYMENT | State transition testing + error guessing (hint in US-07) | Negatief | Hoog | 409 voor een CONFIRMED en voor een CANCELLED inschrijving |
| TC-19 | US-06, US-05 | Eigen inschrijving annuleren, daarna opnieuw annuleren | State transition testing | Positief + negatief | Hoog | 204 en daarna CANCELLED in /subscriptions/me; tweede keer 409 |

### 04 Admin - cursussen en modules (US-09 - US-20)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-20 | US-09 | Cursus aanmaken; een tweede cursus met dezelfde slug wordt geweigerd | Equivalence partitioning | Positief + negatief | Midden | 201 met status DRAFT, locatie/data/capaciteit/instructors leeg; dubbele slug: 409 |
| TC-21 | US-09 | Validatie bij aanmaken | Equivalence partitioning + boundary value analysis | Negatief | Midden | 400 voor een slug die niet in kebab-case is en voor minAge 121 |
| TC-22 | US-13 | Publiceren terwijl locatie, data en capaciteit ontbreken | Decision table testing | Negatief | Midden | 400 Bad Request |
| TC-23 | US-12 | Bijwerken met een einddatum vóór de startdatum | Boundary value analysis | Negatief | Midden | 400 Bad Request |
| TC-24 | US-12 | Cursus bijwerken: velden worden opgeslagen, slug blijft ongewijzigd, status blijft DRAFT | Equivalence partitioning | Positief | Midden | 200; nieuwe waarden, oorspronkelijke slug, status DRAFT |
| TC-25 | US-12 | instructorIds vervangt de bestaande set (niet aanvullen) | Error guessing (hint in US-12) | Randgeval | Midden | 200; met een lege lijst zijn alle instructors weg |
| TC-26 | US-13 | Volledig ingevulde DRAFT-cursus publiceren, daarna opnieuw publiceren | State transition testing | Positief + negatief | Midden | 200 met status PUBLISHED; tweede keer 409 |
| TC-27 | US-17, US-03 | Modules toevoegen; een dubbele sequenceIndex wordt aanvaard | Error guessing (hint in US-17) | Randgeval | Midden | 201 voor beide; beide modules in de lijst |
| TC-28 | US-18 | Module bijwerken via haar eigen id | Equivalence partitioning | Positief | Laag | 200; nieuwe titel zichtbaar in de modulelijst |
| TC-29 | US-19 | Module verwijderen | State transition testing | Positief + negatief | Midden | 204; module weg uit de lijst; tweede keer 404 |
| TC-30 | US-16 | Cursus zonder inschrijvingen verwijderen | Decision table testing | Positief | Midden | 204; daarna 404 op de modules van die cursus |
| TC-31 | US-14, US-20 | Unpublish: gepubliceerde cursus met inschrijvingen terug naar DRAFT; unpublish van een DRAFT-cursus | State transition testing | Positief + negatief | Midden | 200 met status DRAFT, weg uit de catalogus, inschrijvingen blijven in de roster; DRAFT-cursus: 409 |
| TC-32 | US-15 | Cursus annuleren met een actieve inschrijving | State transition testing | Positief | Midden | 200; status CANCELLED, inschrijving blijft CONFIRMED |
| TC-33 | US-10, US-11 | Admin ziet cursussen in elke status | Equivalence partitioning | Positief | Midden | Lijst bevat de DRAFT- en de CANCELLED-cursus; detail van de CANCELLED-cursus geeft 200 |
| TC-34 | US-16 | Cursus verwijderen die enkel nog geannuleerde inschrijvingen heeft | Decision table testing | Negatief | Midden | 409 Conflict (elke inschrijving ooit blokkeert) |

### 05 Admin - locaties (US-21 - US-25)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-35 | US-21, US-22, US-23 | Locatie aanmaken (setup, stap 1), ophalen en terugvinden in de lijst | Equivalence partitioning | Positief | Laag | 201; detail en lijst bevatten dezelfde gegevens |
| TC-36 | US-24, US-23 | Locatie bijwerken; zonder verplicht veld (city) geweigerd | Equivalence partitioning | Positief + negatief | Midden | 200 met nieuwe capaciteit; 400 zonder city |
| TC-37 | US-25 | Locatie verwijderen: in gebruik geweigerd, ongebruikt toegestaan | Decision table testing | Positief + negatief | Midden | 409 als een cursus ernaar verwijst; 204 en daarna 404 voor een ongebruikte locatie |

### 06 Aanwezigheden en examenresultaten (US-26 - US-28, US-08)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-38 | US-26 | Aanwezigheden lezen: admin en toegewezen instructor wel, andere instructor niet | Authorization testing + decision table testing | Positief + negatief | Hoog | 200, 200, 403 |
| TC-39 | US-27 | Aanwezigheid registreren is een upsert en markedBy is de aanroeper | Equivalence partitioning | Positief | Midden | Na PRESENT en daarna ABSENT: 1 record met ABSENT, markedByUserId = instructor |
| TC-40 | US-27 | Aanwezigheid registreren voor een student met PENDING_PAYMENT | Decision table testing | Negatief | Midden | 400 Bad Request |
| TC-41 | US-28 | Niet-toegewezen instructor registreert een examenresultaat | Authorization testing | Negatief | Hoog | 403 Forbidden |
| TC-42 | US-28, US-08 | Examenresultaat is een upsert per student en cursus; de student ziet het | State transition testing | Positief | Midden | Na 45/false en 80/true: 1 resultaat met 80 en passed=true in /exam-results/me |

### 07 Admin - accounts (US-29 - US-34)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-43 | US-29, US-30, US-31 | Student-account aanmaken met een wachtwoord van exact 8 tekens, terugvinden en inloggen | Boundary value analysis + equivalence partitioning | Positief | Midden | 201; account in lijst en detail; token-aanvraag geeft 200 |
| TC-44 | US-29 | Validatie bij account aanmaken: rol ADMIN en een wachtwoord van 7 tekens | Equivalence partitioning + boundary value analysis | Negatief | Hoog | 400 Bad Request voor beide |
| TC-45 | US-32 | Account hernoemen | Equivalence partitioning | Positief | Laag | 200 met de nieuwe naam |
| TC-46 | US-34, US-33 | Een uitgeschakeld account kan niet inloggen, na opnieuw inschakelen wel | State transition testing | Positief + negatief | Midden | Na disable: token-aanvraag geeft 400 invalid_grant; na enable: token 200 |

### 08 Scenario's

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-47 | US-09, US-12, US-13, US-01, US-04, US-07, US-20, US-27, US-28, US-08, US-05 | Scenario 1: van nieuwe cursus tot zichtbaar examenresultaat | Use case testing (scenario) | Positief | Hoog | Elke stap slaagt; de student ziet zijn resultaat en een CONFIRMED inschrijving |
| TC-48 | US-04, US-07 | Scenario 2: HARD_CAP-capaciteit telt enkel CONFIRMED inschrijvingen | Use case testing + boundary value analysis | Randgeval | Hoog | Bij max 1 is een tweede PENDING_PAYMENT toegestaan; na betaling is de cursus vol (409) |
| TC-49 | US-04, US-06, US-07 | Scenario 3: wachtlijst bij een betalende cursus, de oudste schuift door | Use case testing + state transition testing | Positief | Hoog | Na annulering: de oudste wachtende wordt PENDING_PAYMENT, de andere blijft WAITLISTED |
| TC-50 | US-04, US-06 | Scenario 4: wachtlijst bij een gratis cursus | Use case testing + decision table testing | Positief | Hoog | Na annulering is de wachtende student meteen CONFIRMED |

### Alle requests (collectie-test)

| ID | User story | Testcase | Techniek | Soort | Prioriteit | Verwacht resultaat |
|---|---|---|---|---|---|---|
| TC-51 | alle | Elke response komt binnen de maximale responstijd (maxResponseTimeMs, standaard 2000 ms) | Niet-functioneel (performance) | Randgeval | Midden | Responstijd < 2000 ms; overschrijdingen worden een performance-bevinding |

## 10. Scenario's in detail

**TC-47 Scenario 1 - Van nieuwe cursus tot examenresultaat** (het voorbeeld 'enroll, pay, attend, certificate' uit hoofdstuk 1)

1. Admin maakt een betalende cursus aan (99 EUR, HARD_CAP).
2. Admin plant ze in: locatie, data, max 5, eigen instructor toegewezen.
3. Admin publiceert de cursus.
4. De cursus verschijnt in de publieke catalogus.
5. Student 3 schrijft in: PENDING_PAYMENT.
6. Student 3 betaalt met EXTERNAL: CONFIRMED.
7. Admin ziet student 3 als CONFIRMED in de roster, met e-mail en naam.
8. De instructor registreert student 3 als PRESENT.
9. De instructor registreert een examenresultaat (90, geslaagd).
10. Student 3 ziet het resultaat in `/exam-results/me`.
11. Student 3 ziet een CONFIRMED inschrijving in `/subscriptions/me`.

**TC-48 Scenario 2 - HARD_CAP telt enkel CONFIRMED** (US-04: 'worth designing a boundary test around this distinction')

1. Admin maakt, plant en publiceert een betalende HARD_CAP-cursus met maxSubscribers 1.
2. Student 1 schrijft in: PENDING_PAYMENT.
3. Student 2 schrijft in: ook PENDING_PAYMENT, want een onbetaalde inschrijving telt niet mee.
4. Student 1 betaalt: CONFIRMED, de cursus is nu vol.
5. Student 3 schrijft in: 409.

**TC-49 Scenario 3 - Wachtlijst bij een betalende cursus**

1. Admin maakt, plant en publiceert een betalende WAITLIST-cursus met maxSubscribers 1.
2. Student 1 schrijft in en betaalt: CONFIRMED.
3. Student 2 en daarna student 3 schrijven in: allebei WAITLISTED.
4. Student 1 annuleert.
5. Student 2, de oudste op de wachtlijst, schuift door naar PENDING_PAYMENT (betalende cursus).
6. Student 3 blijft WAITLISTED.

**TC-50 Scenario 4 - Wachtlijst bij een gratis cursus** (een andere tak van dezelfde beslissingstabel)

1. Admin maakt, plant en publiceert een gratis WAITLIST-cursus met maxSubscribers 1.
2. Student 1 schrijft in: CONFIRMED.
3. Student 2 schrijft in: WAITLISTED.
4. Student 1 annuleert.
5. Student 2 is meteen CONFIRMED.

## 11. Traceerbaarheid

### 11.1 Per user story en endpoint

Elke user story heeft één endpoint, en elk endpoint wordt door minstens één testcase gedekt. TC-51 (responstijd) loopt bovendien op elke request.

| User story | Endpoint | Testcases |
|---|---|---|
| US-01 | `GET /api/public/courses` | TC-03, TC-04, TC-05, TC-06, TC-07, TC-31, TC-47 |
| US-02 | `GET /api/public/courses/{id}` | TC-08, TC-09 |
| US-03 | `GET /api/public/courses/{id}/modules` | TC-10, TC-27, TC-29, TC-30 |
| US-04 | `POST /api/subscriptions` | TC-02, TC-11, TC-12, TC-13, TC-47, TC-48, TC-49, TC-50 |
| US-05 | `GET /api/subscriptions/me` | TC-01, TC-14, TC-19, TC-32, TC-47, TC-49, TC-50 |
| US-06 | `DELETE /api/subscriptions/{id}` | TC-15, TC-19, TC-49, TC-50 |
| US-07 | `POST /api/payments/{subscriptionId}/checkout` | TC-15, TC-16, TC-17, TC-18, TC-47, TC-48, TC-49 |
| US-08 | `GET /api/exam-results/me` | TC-42, TC-47 |
| US-09 | `POST /api/admin/courses` | TC-02, TC-20, TC-21, TC-47, TC-48, TC-49, TC-50 |
| US-10 | `GET /api/admin/courses` | TC-02, TC-33 |
| US-11 | `GET /api/admin/courses/{id}` | TC-33 |
| US-12 | `PUT /api/admin/courses/{id}` | TC-23, TC-24, TC-25, TC-47, TC-48, TC-49, TC-50 |
| US-13 | `POST /api/admin/courses/{id}/publish` | TC-22, TC-26, TC-47, TC-48, TC-49, TC-50 |
| US-14 | `POST /api/admin/courses/{id}/unpublish` | TC-31 |
| US-15 | `POST /api/admin/courses/{id}/cancel` | TC-32 |
| US-16 | `DELETE /api/admin/courses/{id}` | TC-30, TC-34 |
| US-17 | `POST /api/admin/courses/{courseId}/modules` | TC-27 |
| US-18 | `PUT /api/admin/modules/{id}` | TC-28 |
| US-19 | `DELETE /api/admin/modules/{id}` | TC-29 |
| US-20 | `GET /api/admin/courses/{id}/subscribers` | TC-31, TC-47 |
| US-21 | `GET /api/admin/locations` | TC-35 |
| US-22 | `GET /api/admin/locations/{id}` | TC-35, TC-37 |
| US-23 | `POST /api/admin/locations` | TC-35 |
| US-24 | `PUT /api/admin/locations/{id}` | TC-36 |
| US-25 | `DELETE /api/admin/locations/{id}` | TC-37 |
| US-26 | `GET /api/admin/courses/{id}/attendance` | TC-38, TC-39 |
| US-27 | `POST /api/admin/courses/{id}/attendance` | TC-39, TC-40, TC-47 |
| US-28 | `POST /api/admin/exam-results` | TC-41, TC-42, TC-47 |
| US-29 | `POST /api/admin/users` | TC-43, TC-44 |
| US-30 | `GET /api/admin/users` | TC-43 |
| US-31 | `GET /api/admin/users/{id}` | TC-43 |
| US-32 | `PUT /api/admin/users/{id}` | TC-45 |
| US-33 | `POST /api/admin/users/{id}/enable` | TC-46 |
| US-34 | `POST /api/admin/users/{id}/disable` | TC-46 |

In het Newman-rapport begint elke testnaam met het TC-nummer, zodat je elk resultaat in dit plan terugvindt.

### 11.2 Van oude naar nieuwe nummering

Voor wie een rapport van vóór 19/10/2026 naast dit plan legt.

| v1.0 | v1.1 | v1.0 | v1.1 | v1.0 | v1.1 |
|---|---|---|---|---|---|
| TC-01 | TC-01 | TC-23 | TC-17 | TC-45 | TC-33 |
| TC-02, 03, 04 | TC-02 | TC-24 | TC-18 | TC-46 | TC-34 |
| TC-05 | TC-03 | TC-25 | TC-15b | TC-47 | geschrapt (naar TC-31c en TC-47 stap 7) |
| TC-06 | TC-04 | TC-26, 27 | TC-19 | TC-48 | TC-35 |
| TC-07 | TC-05 | TC-28, 30 | TC-20 | TC-49 | geschrapt |
| TC-08 | geschrapt | TC-29 | TC-21 | TC-50 | TC-36 |
| TC-09 | TC-06 | TC-31 | TC-22 | TC-51 | TC-37 |
| TC-10, 11 | TC-07 | TC-32 | TC-23 | TC-52 | TC-38 |
| TC-12 | TC-08 | TC-33 | TC-24 | TC-53 | TC-39 |
| TC-13 | TC-09 | TC-34 | TC-25 | TC-54 | TC-40 |
| TC-14 | geschrapt | TC-35, 36 | TC-26 | TC-55 | TC-41 |
| TC-15 | TC-10 | TC-37 | geschrapt | TC-56 | TC-42 |
| TC-16, 17 | TC-11 | TC-38 | TC-27 | TC-57 | TC-43 |
| TC-18 | TC-12 | TC-39 | TC-28 | TC-58, 59 | TC-44 |
| TC-19 | TC-13 | TC-40 | TC-29 | TC-60 | TC-45 |
| TC-20 | TC-14 | TC-41 | TC-30 | TC-61 | TC-46 |
| TC-21 | TC-15a | TC-42, 43 | TC-31 | TC-62 tot TC-65 | TC-47 tot TC-50 |
| TC-22 | TC-16 | TC-44 | TC-32 | TC-66 | TC-51 |

## 12. Rapportering

- **Testrapport:** het htmlextra-rapport van Newman (per request en per assertion), plus een samenvatting met de gefaalde tests in de GitHub Actions-run.
- **Bugrapporten:** één bestand per bug in `bug-reports/`, volgens [het template](../../bug-reports/BUG-template.md): ID, titel, user story en testcase, ernst, omgeving en datum, stappen, verwacht en werkelijk resultaat met de response.
- **Performance:** het trage endpoint krijgt een apart rapport met de gemeten responstijden (minimum, gemiddelde, maximum over meerdere runs).
- Vervolgfouten (een test die faalt omdat een vorige stap al faalde) krijgen geen eigen bugrapport. Het rapport van de oorzaak vermeldt ze.
