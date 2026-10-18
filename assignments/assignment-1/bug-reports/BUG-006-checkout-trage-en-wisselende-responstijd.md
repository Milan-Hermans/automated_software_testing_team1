# BUG-006: Checkout met EXTERNAL heeft trage en sterk wisselende responstijden (performance)

| | |
|---|---|
| User story | US-07 |
| Testcase | TC-66 (requests: `TC-23 Betalen met EXTERNAL`, `TC-62 Stap 6 - Student 3 betaalt`, `TC-63 Stap 6 - Student 1 betaalt`, `TC-64 Stap 5 - Student 1 betaalt`) |
| Ernst | Midden |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, 4 lokale Newman-runs (08:09, 08:18, 08:18 en 08:19 UTC) |
| Gemeld door | Milan Hermans, Niek Herrebout |

Dit is een niet-functionele bevinding (zie opmerking 3 in de [opdracht](../assignment.md)). TC-66 bleef groen, omdat geen enkele meting de grens van 2000 ms haalde. De metingen hieronder tonen wel dat dit endpoint duidelijk afwijkt van alle andere.

## Stappen om te reproduceren

1. Maak als student een inschrijving aan op een betalende, gepubliceerde cursus (`POST /api/subscriptions`). Resultaat: `PENDING_PAYMENT`.
2. Betaal als dezelfde student met `POST /api/payments/{subscriptionId}/checkout` en body `{"method": "EXTERNAL"}`.
3. Meet de responstijd. Herhaal dit over meerdere inschrijvingen en runs (de collectie doet dit 4 keer per run).

## Verwacht resultaat

De responstijd ligt in dezelfde grootteorde als de andere endpoints en is stabiel. Volgens US-07 is de EXTERNAL-gateway een mock die altijd slaagt:

> EXTERNAL: a mock gateway that always succeeds (no real card data involved) - sets providerReference to a mock value and Payment.status = PAID unconditionally.

Een mock zonder echte externe call heeft geen reden om traag of onvoorspelbaar te zijn. In het testplan geldt een maximum van 2000 ms (`maxResponseTimeMs`).

## Werkelijk resultaat

Responstijden over 4 runs, gemeten door Newman:

| Request | Aantal | Min | Mediaan | Gemiddelde | Max |
|---|---|---|---|---|---|
| `POST /api/payments/{id}/checkout`, geslaagd (`201`, EXTERNAL) | 16 | 76 ms | 616 ms | 658 ms | **1794 ms** |
| `POST /api/payments/{id}/checkout`, geweigerd (`404`/`409`) | 16 | 33 ms | 37 ms | 37 ms | 46 ms |
| `POST /api/subscriptions` (ter vergelijking) | 68 | 32 ms | 38 ms | 39 ms | 96 ms |
| `GET /api/subscriptions/me` (ter vergelijking) | 40 | 28 ms | 35 ms | 36 ms | 54 ms |

Alle geslaagde checkouts per run:

| Request | Run 1 | Run 2 | Run 3 | Run 4 |
|---|---|---|---|---|
| TC-23 Betalen met EXTERNAL | 265 ms | 1487 ms | 601 ms | 231 ms |
| TC-62 Stap 6 - Student 3 betaalt | 301 ms | 630 ms | 137 ms | 653 ms |
| TC-63 Stap 6 - Student 1 betaalt | 162 ms | 1794 ms | 299 ms | 686 ms |
| TC-64 Stap 5 - Student 1 betaalt | 76 ms | 1353 ms | 908 ms | 943 ms |

Wat opvalt:

- Enkel de geslaagde betaling is traag. Een checkout die meteen geweigerd wordt (onbekende inschrijving, WALLET, al betaald) antwoordt in ~37 ms. De vertraging zit dus in het betaalpad zelf (de mock-gateway of de verwerking erna), niet in de validatie of de authenticatie.
- De spreiding is groot: dezelfde request duurt de ene keer 76 ms en de andere keer 1794 ms. Een geslaagde checkout is gemiddeld ~17 keer trager dan de andere endpoints.
- De hoogste meting (1794 ms) zit dicht bij de grens van 2000 ms. Bij een drukkere server kan TC-66 dus willekeurig rood worden (flaky).

## Impact

Een student wacht bij het betalen tot bijna 2 seconden, met een onvoorspelbare duur. Dat is net het moment waarop iemand geneigd is opnieuw te klikken. Een tweede klik op betalen wordt wel netjes geweigerd (409, zie TC-24a). Bij meer gelijktijdige gebruikers kan de vertraging oplopen tot boven de 2000 ms.

## Bijlagen

- Metingen uit de Newman JSON-rapporten (`reports/newman-report.json`, lokaal en als artifact van de GitHub Actions-run), veld `response.responseTime` per execution.
