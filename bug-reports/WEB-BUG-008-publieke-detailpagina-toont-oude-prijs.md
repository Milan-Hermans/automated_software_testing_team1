# WEB-BUG-008: De publieke detailpagina toont na het wijzigen van de prijs nog de oude prijs

| | |
|---|---|
| User story | AD1: als admin beheer ik cursussen; een gewijzigde titel en prijs zijn meteen zichtbaar voor bezoekers |
| Testcase | `AdminCourseManagementTest.editTitleAndPrice` (tag `known-bug`) |
| Ernst | Hoog |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 8 dec 2026, lokaal; de nachtelijke runs falen hierop sinds half november 2026 |
| Gemeld door | Niek |
| Reproduceerbaar | Bij elke run sinds half november (lokaal en in CI) |
| Gerelateerd | - |

## Stappen om te reproduceren

1. Maak als admin een gepubliceerde cursus aan met prijs 100 EUR.
2. Open Admin > Courses > de cursus, wijzig de titel en zet de prijs op `75`, klik op **Save**. De app toont "Saved.".
3. Open als bezoeker (niet ingelogd) de publieke detailpagina van de cursus.

## Verwacht resultaat

De detailpagina toont de nieuwe titel én de nieuwe prijs "75 EUR".

## Werkelijk resultaat

De nieuwe titel staat er, maar de prijs is nog **100 EUR**. De server heeft de wijziging wel opgeslagen: het antwoord op `PUT /api/admin/courses/<id>` bevat `"price":75` (uittreksel uit de Playwright-trace):

```text
PUT /api/admin/courses/2e3e490a-4c00-4c91-a737-6c0aad3d4ba3  -> 200
request : {"title":"W c6q0zn-10-75 wijzigen gewijzigd", ..., "price":75, ...}
response: {"id":"2e3e490a-...","title":"W c6q0zn-10-75 wijzigen gewijzigd", ..., "price":75, "status":"PUBLISHED", ...}
```

Assertie in de test: `Expected: 75 EUR` / `Received: 100 EUR` op `getByTestId("course-price")`.

## Impact

Bezoekers zien een andere prijs dan wat ze bij inschrijven en betalen aangerekend krijgen. Dat raakt geld, maar er is geen verlies van gegevens; daarom Hoog en niet Kritiek.

## Bewijs

Publieke detailpagina na het wijzigen (Full suite-run van 9 dec 2026, [run 48339001854](https://github.com/Milan-Hermans/automated_software_testing_team1/actions/runs/48339001854)): de nieuwe titel ("... wijzigen gewijzigd") staat er, de prijs is nog 100 EUR in plaats van 75 EUR.

![Publieke detailpagina toont de nieuwe titel maar de oude prijs](images/WEB-BUG-008-detail-toont-oude-prijs.png)

De volledige Playwright-trace staat bij elke run in het artifact van de job "Bekende bugs" van `web-tests.yml`.
