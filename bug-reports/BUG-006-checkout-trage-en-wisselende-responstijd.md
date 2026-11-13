# BUG-006: Checkout met EXTERNAL heeft trage en sterk wisselende responstijden (performance)

| | |
|---|---|
| User story | US-07 |
| Testcase | TC-20 (requests: `Fixture - Student 1 betaalt de betalende cursus (EXTERNAL)`, `TC-17 Stap 6 - Student 3 betaalt`, `TC-18 Stap 6 - Student 1 betaalt`, `TC-19 Stap 5 - Student 1 betaalt`); eerder TC-54 en daarvoor TC-66 |
| Ernst | Midden |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, 4 lokale Newman-runs (08:09, 08:18, 08:18 en 08:19 UTC); TC-66 (nu TC-20) rood in GitHub Actions-run [39112168690](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/39112168690) |
| Hertest | 2026-10-20, run `t1-mvgscamx` (lokaal, Newman, testplan v1.1): geslaagde checkouts 156 tot 1187 ms, andere endpoints 27 tot 107 ms (zie onder) |
| Gemeld door | Milan Hermans, Niek Herrebout |

Dit is een niet-functionele bevinding (zie opmerking 3 in de [opdracht](../docs/opdracht-1/assignment.md)). In de 4 lokale runs bleef elke meting net onder de grens van 2000 ms. In GitHub Actions ging dezelfde request er wel over (2122 ms) en werd TC-66 (nu TC-20) rood. Afhankelijk van de run faalt TC-20 dus wel of niet, en daarom zijn het in de pipeline soms 15 rode assertions in plaats van 14.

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

| Request (huidige naam, tussen haakjes de naam op 18/10) | Run 1 | Run 2 | Run 3 | Run 4 | Hertest 20/10 |
|---|---|---|---|---|---|
| Fixture - Student 1 betaalt de betalende cursus (TC-23) | 265 ms | 1487 ms | 601 ms | 231 ms | 414 ms |
| TC-17 Stap 6 - Student 3 betaalt (TC-62) | 301 ms | 630 ms | 137 ms | 653 ms | 270 ms |
| TC-18 Stap 6 - Student 1 betaalt (TC-63) | 162 ms | 1794 ms | 299 ms | 686 ms | 156 ms |
| TC-19 Stap 5 - Student 1 betaalt (TC-64) | 76 ms | 1353 ms | 908 ms | 943 ms | 1187 ms |

Hertest op 20/10 (run `t1-mvgscamx`). Dezelfde vier geslaagde checkouts: 414 ms (nu de fixture waarin student 1 betaalt), 270 ms (nu TC-17 stap 6), 156 ms (nu TC-18 stap 6) en **1187 ms** (nu TC-19 stap 5). Geweigerde checkouts: 30 tot 31 ms. Het patroon blijft hetzelfde: enkel de geslaagde betaling is traag en wisselend. De samenvatting van elke GitHub Actions-run toont deze cijfers nu ook per endpoint (tabel *Responstijden*).

In GitHub Actions-run [39112168690](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/39112168690) faalde TC-66 (nu TC-20) op deze request (met de oude testnamen):

```text
AssertionError  TC-66 Responstijd is lager dan 2000 ms
                expected 2122 to be below 2000
                inside "08 Scenario's / TC-63 Scenario 2 - HARD_CAP telt enkel CONFIRMED / TC-63 Stap 6 - Student 1 betaalt"
```

Wat opvalt:

- Enkel de geslaagde betaling is traag. Een checkout die meteen geweigerd wordt (onbekende inschrijving, WALLET, al betaald) antwoordt in ~37 ms. De vertraging zit dus in het betaalpad zelf (de mock-gateway of de verwerking erna), niet in de validatie of de authenticatie.
- De spreiding is groot: dezelfde request duurt de ene keer 76 ms en de andere keer 1794 ms. Een geslaagde checkout is gemiddeld ~17 keer trager dan de andere endpoints.
- Lokaal was de hoogste meting 1794 ms, net onder de grens. In GitHub Actions ging dezelfde request erover (2122 ms). TC-20 is voor dit endpoint dus afwisselend groen en rood. Dat komt door het endpoint, niet door de test: alle andere requests blijven ruim onder de grens.

## Impact

Een student wacht bij het betalen soms meer dan 2 seconden, met een onvoorspelbare duur. Dat is net het moment waarop iemand geneigd is opnieuw te klikken. Een tweede klik op betalen wordt wel netjes geweigerd (409, zie TC-08a). Bij meer gelijktijdige gebruikers kan de vertraging nog verder oplopen.

## Bijlagen

- Metingen uit de Newman JSON-rapporten (`reports/newman-report.json`, lokaal en als artifact `newman-report-team1` van de GitHub Actions-run), veld `response.responseTime` per execution.
