# WEB-BUG-003: Een ongeldige filter in de catalogus meldt dat de backend niet draait

| | |
|---|---|
| User story | C2: als bezoeker filter ik de catalogus, ook met ongeldige grenswaarden |
| Testcase | `CatalogFilterTest.invalidFilterMessageDoesNotBlameBackend` (tag `known-bug`); de test `invalidBoundsShowError` bevestigt dat er wel een foutmelding is |
| Ernst | Laag |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 5 nov 2026, handmatig verkend met Playwright en daarna als test vastgelegd |
| Gemeld door | Milan |
| Reproduceerbaar | 5 van 5 ongeldige combinaties (min > max, negatieve min, negatieve max, leeftijd 121, leeftijd -1) |

## Stappen om te reproduceren

1. Open de catalogus als bezoeker.
2. Vul **Min price** `100` en **Max price** `50` in en klik op **Search**.

## Verwacht resultaat

Een duidelijke validatiemelding, bijvoorbeeld "Minimum price may not be higher than maximum price". De API antwoordt hier terecht met HTTP 400.

## Werkelijk resultaat

De pagina toont **"Could not load the catalog. Is the backend running?"**. Dat is misleidend: de backend draait en heeft de invoer netjes geweigerd.

## Impact

Bezoekers denken dat de site stuk is in plaats van dat ze hun filter moeten aanpassen. Cosmetisch / UX, geen dataverlies.

## Bewijs

![Misleidende foutmelding bij min > max](images/WEB-BUG-003-filterfout-backend-melding.png)
