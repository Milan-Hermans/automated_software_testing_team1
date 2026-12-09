# PE 4: resultaten, releaseadvies en spreekpunten

Basis voor de presentatie (de slides zelf maken we apart). Cijfers komen uit de runs van de *Full suite* in Actions; zie [README](../../README.md#eindopdracht-pe-4) voor het starten en het vinden van rapporten.

## Runs

| Run | Soort | Resultaat | Link |
|---|---|---|---|
| Full suite #1 | volledig | 36m 59s, poort groen op alle niveaus | [run](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/48327703833) |
| Full suite #2 | volledig | 34m 40s, zelfde uitkomst als #1 (API 11 bekende bugs, web 120 groen en 27 bug-tests, mobiel 21 groen en 1 bug-scenario) | [run](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/48339001854) |
| Smoketest #3 | `suite = smoke` | 6m 57s: API 33 requests en 60 assertions (3 bekende bugs), web 4 van 4, mobiel 2 van 2 | [run](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/48347008705) |

BUG-006 (trage checkout) is flaky: 1969 ms in run 1, 732 ms in run 2 en 2045 ms bij de reset-aanroep in de smoketest.

## Wat testen we, en wat bewust niet

| Niveau | Wat | Aantal (run 9 december) | Bewust niet |
|---|---|---|---|
| API (Newman) | Postman-collectie: autorisatie per rol, publieke catalogus, cursusbeheer, inschrijvingen, capaciteitsbeleid, scenario's TC-17 tot TC-19, responstijd per request (TC-20, grens 2000 ms) | 104 requests, 223 assertions | Geen belastingtest; echte betalingen via een externe provider |
| Web (Playwright) | Inloggen en rollen, catalogus en filters, beheer, student- en instructeursflows, end-to-end | 120 stabiele tests, 27 tests voor bekende bugs | Esthetische afwijking (WEB-BUG-004) heeft geen test; in CI enkel Chromium (Firefox en WebKit kan manueel) |
| Mobiel (Appium + Cucumber) | 22 scenario's (stories M1 tot M29 die we gekozen hebben) op een Android 14-emulator (API 34) | 21 stabiel, 1 bekende bug | Geen iOS, geen echt toestel, niet alle stories uit de lijst |

## Uitvoering

- **Full suite** (volledig): API, dan web, dan mobiel, na elkaar. Na elkaar omdat de API-collectie de testdata van de gedeelde testaccounts reset.
- **Smoke-suite** (`suite = smoke`): per niveau enkel de smoketests, bedoeld voor een snelle check na een nieuwe versie van de SUT (API: Setup, Autorisatie en Publieke catalogus; web: tests met `@Tag("smoke")`; mobiel: `@smoke`).
- Elke pipeline draait ook los (bij een PR, manueel, web elke nacht).

## Testdata

- Elke run maakt zijn eigen cursussen met een unieke run-id (`RunId`/`CourseFactory`) en ruimt ze op, zodat runs elkaar niet storen.
- Testaccounts staan op de SUT; het wachtwoord zit enkel in het repo-secret `QACADEMY_PASSWORD` en in een omgevingsvariabele lokaal. Nergens in code, logs of rapporten.

## Resultaten: wat faalt en waarom

Elke falende test hoort bij een bug in de applicatie met een bugrapport in [`bug-reports/`](../../bug-reports/). Rood is dus verwacht; de poort van een niveau wordt enkel rood bij een fout in onze testcode of een nieuwe, nog niet gemelde bug.

| Niveau | Poort | Bekende bugs (rood) |
|---|---|---|
| API | groen: 0 onverwachte fouten | 11 falende assertions: BUG-001 tot BUG-005 |
| Web | groen: 120 van 120 | 27 tests: WEB-BUG-001, 002, 003, 005, 006, 007, 008 |
| Mobiel | groen: 21 van 21 | 1 scenario: MOB-BUG-001 |

BUG-006 (traag checkout-antwoord) is in deze run niet gezien: de traagste checkout was 1969 ms, net onder de grens van 2000 ms. Het blijft een risico.

## Metrics uit de runs

Cijfers uit Full suite #1 en #2 (zelfde uitkomst). Eenheden verschillen per niveau (assertions, tests, scenario's), dus we tellen ze niet op.

| Niveau | Geslaagd | Percentage | Onverwacht rood |
|---|---|---|---|
| API (assertions) | 212 van 223 | 95,1 % | 0 (de 11 falende zijn bekende bugs) |
| Web (tests) | 120 van 147 | 81,6 % (stabiele tests: 100 %) | 0 (de 27 falende zijn bekende bugs) |
| Mobiel (scenario's) | 21 van 22 | 95,5 % | 0 (het falende scenario is MOB-BUG-001) |

- **Looptijd:** 36m 59s (#1) en 34m 40s (#2) voor de volledige suite, 6m 57s voor de smoketest (ongeveer een vijfde).
- **Flaky ratio:** 1 flaky controle (BUG-006, responstijd van de checkout rond de grens van 2000 ms).
- **Falende controles per defect:** 39 falende controles (11 API-assertions, 27 webtests, 1 mobiel scenario) komen uit 13 bugrapporten, dus ongeveer 3 per defect. BUG-006 (flaky) en WEB-BUG-004 (esthetisch, geen test) hebben geen rode test.
- **Let op:** een hoog slagingspercentage zegt niets over de ernst van wat faalt, en een groene suite bewijst niet dat er geen bugs zijn: de tests controleren enkel wat we gespecificeerd hebben. Daarom benoemen we wat niet getest is.

## Kwaliteit en releaseadvies

**Advies: niet releasen zoals het nu is.**

Blokkerend:
- **BUG-001 en BUG-002 (kritiek, ook als WEB-BUG-005):** een niet-toegewezen instructor kan aanwezigheden van een vreemde cursus lezen en examenresultaten registreren. Dat is een autorisatiefout met gevolgen voor persoonsgegevens en punten.

Sterk aan te raden om eerst te herstellen:
- **BUG-003 en BUG-004 (hoog):** het capaciteitsbeleid werkt omgekeerd: een volle HARD_CAP-cursus laat een extra student toe, een volle WAITLIST-cursus weigert in plaats van een wachtlijst. Dit raakt inschrijvingen en betalingen.
- **WEB-BUG-008 (hoog):** de publieke detailpagina toont na het wijzigen nog de oude prijs.

Mag mee in een volgende release, met opvolging:
- BUG-005, WEB-BUG-003, 006, 007 en MOB-BUG-001 (midden of laag): hinder voor de gebruiker, geen risico op gegevens.

Risico's die blijven:
- Responstijd van checkout ligt dicht bij de grens (BUG-006).
- Alleen Chromium in CI en alleen een Android 14-emulator: andere browsers en toestellen zijn niet in de pipeline gedekt.
- De testen hangen af van gedeelde testaccounts en van een externe SUT; een wijziging daar kan tests doen falen zonder bug (gebeurde met de Keycloak-wijziging).

Niet getest: zie de kolom "bewust niet" bovenaan.

## Moeilijkheden

- De SUT veranderde tijdens het project (Keycloak-wijziging): de web-pipeline was een tijdje rood tot de tests werden aangepast (WEB-BUG-007 en 008 kwamen daaruit voort).
- Emulator in CI: een systeemdialoog "Pixel Launcher isn't responding" liet de eerste mobiele runs falen; opgelost door foutdialogen te verbergen en de dialoog in een hook weg te klikken.
- Gedeelde testaccounts dwingen af dat de niveaus na elkaar draaien, waardoor de Full suite ongeveer 37 minuten duurt.
- Een rode pipeline die eigenlijk "de bug is aangetoond" betekent: opgelost met een poort per niveau en een aparte, niet-blokkerende job of ronde voor bekende bugs.

## Terugblik

- Eerder beginnen met één gedeelde aanpak voor testdata en opruimen, voor alle drie de niveaus.
- Van het begin af de poort per niveau en het koppelen van tests aan bugrapporten opzetten (nu pas bij PE 4).
- Meer mobiele stories afdekken en ook een tweede browser in de nachtelijke run.
- Gebruikte actions upgraden (Node 20-waarschuwingen in de runs).
