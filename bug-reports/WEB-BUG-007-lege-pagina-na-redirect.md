# WEB-BUG-007: Na een geweigerde pagina blijft het scherm leeg in plaats van de catalogus te tonen

| | |
|---|---|
| User story | A2 / A3: een student of instructor die rechtstreeks de URL van een pagina buiten zijn rol opent, komt terug op de catalogus |
| Testcase | `StudentAuthorizationTest`: `adminAndInstructorPagesRedirectToCatalog`, `coursePagesRedirectToCatalog`, `courseEditorRedirectsToCatalog`; `InstructorAuthorizationTest`: `adminPagesRedirectToCatalog`, `studentPagesRedirectToCatalog`, `courseEditorRedirectsToCatalog` (tag `known-bug`) |
| Ernst | Midden |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 8 dec 2026, lokaal; de nachtelijke runs falen hierop sinds half november 2026 (de testcode is sinds 9 november niet gewijzigd) |
| Gemeld door | Niek |
| Reproduceerbaar | Lokaal bij 16 van de 16 testgevallen; in CI wisselend (in de run van 23 nov enkel `courseEditorRedirectsToCatalog`) |
| Gerelateerd | - |

## Stappen om te reproduceren

1. Log in als `student.fresh`. De catalogus wordt getoond.
2. Typ in de adresbalk `https://qacademya.duckdns.org/admin` en druk op Enter.

## Verwacht resultaat

De student heeft geen toegang en komt terug op de catalogus: de URL wordt `https://qacademya.duckdns.org/` en de cursuslijst (`course-list-page`) is zichtbaar.

## Werkelijk resultaat

De URL wordt wel `https://qacademya.duckdns.org/`, maar onder de menubalk blijft de pagina leeg. De catalogus vraagt na de doorverwijzing geen cursussen meer op bij de API (in de trace staat enkel de aanvraag van vóór het openen van `/admin`). Pas na een herlaadactie verschijnt de catalogus.

Hetzelfde voor een instructor op `/admin`, `/my-subscriptions`, `/my-attendance`, ... en voor beide rollen op `/admin/courses/<id>/edit` en `/courses/<id>/subscribers|attendance|exam-results`.

## Impact

De toegang is wel geweigerd (geen datalek), maar de gebruiker ziet een lege pagina zonder uitleg en denkt dat de site stuk is. Dat de toegang geweigerd wordt, controleren de stabiele tests `...DenyAccess` in dezelfde klassen: de gebruiker blijft niet op de verboden URL en de beschermde pagina wordt niet getoond. Die tests zijn groen; enkel wat er ná de weigering verschijnt, is deze bug.

## Bewijs

![Lege pagina na het openen van /admin als student](images/WEB-BUG-007-lege-pagina-na-redirect.jpeg)

Playwright-trace en screenshots: artifact van de job "Bekende bugs" in de pipeline `web-tests.yml`.
