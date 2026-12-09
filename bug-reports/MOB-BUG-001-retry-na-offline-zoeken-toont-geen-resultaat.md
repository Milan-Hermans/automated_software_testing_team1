# MOB-BUG-001: Retry na offline zoeken toont het zoekresultaat niet

| | |
|---|---|
| User story | M13: als gebruiker wil ik begrijpen dat ik offline ben |
| Testcase | `mobile-tests/src/test/resources/features/mobile/offline.feature`, scenario "Zoeken zonder verbinding in een geladen lijst, Retry na herstel toont het zoekresultaat" (tag `@known-bug`). Het scenario "Zonder verbinding toont de catalogus een foutmelding, Retry na herstel laadt de gegevens" bevestigt dat Retry wél werkt als er nog niets geladen was. |
| Ernst | Midden |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Toestel | Android-emulator Pixel 6 (lokaal: AVD `qacademy-api34`; in CI: `reactivecircus/android-emulator-runner`, profiel `pixel_6`) |
| Android-versie | Android 14 (API 34), image `google_apis` x86_64 |
| App-versie | 1.0.0 (`qacademy-team1.apk`) |
| Gevonden op | 1 dec 2026, handmatig verkend met Appium; daarna vastgelegd als test. Ook gezien in [GitHub Actions-run 47851467520](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/47851467520) op 7 dec 2026. |
| Gemeld door | Niek |
| Reproduceerbaar | Altijd: bij elke handmatige poging en in elke testrun, lokaal en in CI |

## Stappen om te reproduceren

1. Start de app en tik op **Browse catalog as guest**. De catalogus laadt (bv. "11 courses").
2. Zet wifi en mobiele data uit. Bovenaan verschijnt "You are offline".
3. Typ in **Search courses** de titel van een bestaande cursus en tik op **Search**.
4. Scrol naar het einde van de lijst. Daar staat "No connection. Check your network and try again." met een knop **Retry**.
5. Zet wifi en mobiele data weer aan. De balk "You are offline" verdwijnt.
6. Tik op **Retry** (onderaan de lijst).

## Verwacht resultaat

Volgens M13: "Na het herstellen van de verbinding verdwijnt de balk en lukt opnieuw proberen." Na Retry toont de catalogus het resultaat van de zoekopdracht uit stap 3: enkel de gezochte cursus, en geen foutmelding meer.

## Werkelijk resultaat

- Na Retry staat de zoekterm nog in het zoekveld, maar de lijst toont nog de cursussen van vóór de zoekopdracht (zie screenshot: de gezochte cursus "M av93kv-7-rc gratis" staat er niet, wel "t1-mv9g4171 Free course").
- De foutmelding "No connection. Check your network and try again." blijft onderaan staan, hoewel de verbinding hersteld is.
- Bovenaan verandert de teller wel naar het aantal resultaten van de zoekopdracht ("1 course"), wat niet overeenkomt met de lijst eronder.
- Pas opnieuw op **Search** tikken toont het juiste resultaat.

Bijkomend (stap 4): als er al een lijst geladen is, staat de foutmelding van de mislukte zoekopdracht onderaan de lijst, buiten beeld. Bovenaan blijft de oude lijst staan, waardoor de gebruiker zonder te scrollen niet ziet dat de zoekopdracht mislukte.

## Impact

Een gebruiker die onderweg even geen verbinding heeft, ziet na het herstel een lijst die niet bij zijn zoekterm past, met een teller die iets anders zegt. Hij kan denken dat de cursus niet bestaat of dat de app vastzit. Er is een omweg (opnieuw op Search tikken), en er gaan geen gegevens verloren.

## Bewijs

Na Retry, met de verbinding hersteld (CI-run van 7 dec 2026):

![Na Retry: zoekterm in het veld, andere cursus in de lijst, foutmelding blijft](images/MOB-BUG-001-na-retry-geen-zoekresultaat.png)

Page source op dat moment (uittreksel):

```text
catalog-search            | M av93kv-7-rc gratis
course-title-t1-mv9g4171-free | t1-mv9g4171 Free course
catalog-more-error        | No connection. Check your network and try again.
catalog-more-error-retry  |
catalog-end               | End of list
```
