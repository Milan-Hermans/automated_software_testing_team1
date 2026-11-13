# BUG-005: Publiek cursusdetail geeft 404 voor een bestaande DRAFT-cursus

| | |
|---|---|
| User story | US-02 |
| Testcase | TC-05 (request: `TC-05 Detail van de DRAFT-cursus`); eerder TC-10 en daarvoor TC-13 |
| Ernst | Midden |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, run `t1-mvdjnrav` (lokaal, Newman) |
| Hertest | 2026-10-20, run `t1-mvgscamx` (lokaal, Newman, testplan v1.1): nog steeds `404` in plaats van `200` |
| Gemeld door | Milan Hermans, Niek Herrebout |

## Stappen om te reproduceren

1. Admin: `POST /api/admin/courses` met body `{"title": "t1-mvdjnrav Draft course", "slug": "t1-mvdjnrav-draft", "price": 50, "capacityPolicy": "HARD_CAP", ...}`. Resultaat: `201`, met `"status": "DRAFT"` en `id` `a1436621-e250-4db4-a1e2-0ea80f937330`.
2. Zonder token: `GET /api/public/courses/a1436621-e250-4db4-a1e2-0ea80f937330`.

## Verwacht resultaat

`200 OK` met het cursusdetail en `"status": "DRAFT"`. Volgens [US-02](../docs/opdracht-1/rubrics/user-stories-sut.md#us-02-get-apipubliccoursesid):

> Returns the course regardless of status if you know its id - unlike the list endpoint, this one is not filtered to PUBLISHED only.
>
> **Errors:** 404 - unknown id.

## Werkelijk resultaat

`404 Not Found`, terwijl de cursus wel bestaat:

```json
{
  "timestamp": "2026-10-18T08:09:06.812548567Z",
  "status": 404,
  "error": "Not Found",
  "message": "Course not found: a1436621-e250-4db4-a1e2-0ea80f937330"
}
```

De cursus bestaat op dat moment echt. Later in dezelfde run geeft `POST /api/admin/courses/a1436621-.../unpublish` (TC-11d) `409 "Only a PUBLISHED course can be unpublished: DRAFT"`, en `DELETE` bij het opruimen geeft `204`.

## Impact

Het endpoint wijkt af van de specificatie: de id is bekend, maar de API meldt "unknown id". Clients die volgens US-02 een cursus via de directe link tonen (bv. een preview van een cursus die nog niet gepubliceerd is) krijgen een 404. Opmerking voor de triage: US-02 stelt zelf de vraag "does a DRAFT course's id 404 here or not?". Als het verbergen van DRAFT-cursussen eigenlijk de bedoeling is, moet de user story aangepast worden. Volgens de huidige tekst is dit een afwijking.

## Bijlagen

- De DRAFT-cursus is aangemaakt (setup): ![Setup DRAFT-cursus](images/BUG-005-setup-draft-cursus-aangemaakt.png)
- TC-05, `404` in plaats van `200` (run van 18/10, nog met de oude nummering: TC-13 is nu TC-05): ![TC-05](images/BUG-005-tc13-draft-detail-404.png)
- Volledig rapport (lokaal): `reports/newman-report.html`
