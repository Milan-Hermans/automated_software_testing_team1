# WEB-BUG-004: De detailpagina toont ruwe ISO-datums en een andere prijsnotatie dan de rest van de site

| | |
|---|---|
| User story | C4: als bezoeker bekijk ik het detail van een cursus |
| Testcase | Geen falende test (esthetische bug); vastgesteld bij het schrijven van `CourseDetailTest.detailShowsCourseData` |
| Ernst | Laag |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 5 nov 2026, handmatig verkend met Playwright |
| Gemeld door | Niek |
| Reproduceerbaar | 3 van 3 cursussen bekeken |

## Stappen om te reproduceren

1. Open de catalogus en klik op **API Test Automation**.
2. Bekijk de velden **Price** en **Dates**.

## Verwacht resultaat

Dezelfde notatie als elders in de app: de prijs als "€1,200.00" (zoals op de kaart in de catalogus) en datums als leesbare tekst, zoals "Nov 25, 2026, 10:00 AM" (zoals op My subscriptions) of "2026-11-25 10:00" (zoals op My courses).

## Werkelijk resultaat

- **Price** toont `1200 EUR`; de catalogus toont `€1,200.00`.
- **Dates** toont de ruwe UTC-waarde `2026-11-25T08:59:59.669661Z → 2026-11-27T08:59:59.669661Z`, met microseconden en zonder tijdzone-omzetting. My courses toont dezelfde cursus in lokale tijd (uur + 1).

## Impact

Verwarrend en onprofessioneel; bezoekers kunnen de tijd verkeerd lezen (UTC versus lokale tijd). Geen functioneel gevolg.

## Bewijs

![Detailpagina met ruwe datums](images/WEB-BUG-004-detail-ruwe-datums-en-prijs.png)
