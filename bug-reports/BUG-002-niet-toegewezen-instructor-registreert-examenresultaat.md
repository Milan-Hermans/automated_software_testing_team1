# BUG-002: Niet-toegewezen instructor kan een examenresultaat registreren

| | |
|---|---|
| User story | US-28 |
| Testcase | TC-14 (request: `TC-14c Niet-toegewezen instructor registreert een examenresultaat`); eerder TC-44 en daarvoor TC-55 |
| Ernst | Kritiek |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, run `t1-mvdjnrav` (lokaal, Newman) |
| Hertest | 2026-10-20, run `t1-mvgscamx` (lokaal, Newman, testplan v1.1): nog steeds `201` in plaats van `403` |
| Gemeld door | Milan Hermans, Niek Herrebout |

## Stappen om te reproduceren

1. Log in als admin. Maak een betalende cursus aan, plan ze in, wijs enkel instructor `t1-mvdjnrav-instructor` toe en publiceer ze (cursus `9cc31d8a-c308-4eda-a260-710e66e5a15e`).
2. Laat `student.fresh` (`5f06906c-a9d1-49b4-8bf7-f681cd7cf9fd`) inschrijven en betalen, zodat de inschrijving CONFIRMED is.
3. Haal een token op voor `instructor.test`. Die instructor is **niet** aan de cursus toegewezen.
4. Stuur met dat token `POST /api/admin/exam-results` met deze body:

```json
{
  "userId": "5f06906c-a9d1-49b4-8bf7-f681cd7cf9fd",
  "courseId": "9cc31d8a-c308-4eda-a260-710e66e5a15e",
  "score": 70,
  "passed": true
}
```

## Verwacht resultaat

`403 Forbidden`, en er wordt geen resultaat opgeslagen. Volgens [US-28](../docs/opdracht-1/rubrics/user-stories-sut.md#us-28-post-apiadminexam-results):

> **Access:** ADMIN (any course) or INSTRUCTOR (only if assigned to that course)
>
> **Errors:** 403 - INSTRUCTOR not assigned to this course.

## Werkelijk resultaat

`201 Created`, en het resultaat wordt echt opgeslagen:

```json
{
  "id": "bf987f17-4faa-40f4-8ede-0551474b71f7",
  "userId": "5f06906c-a9d1-49b4-8bf7-f681cd7cf9fd",
  "courseId": "9cc31d8a-c308-4eda-a260-710e66e5a15e",
  "courseTitle": "t1-mvdjnrav Paid course",
  "score": 70,
  "passed": true,
  "takenAt": "2026-10-18T08:09:15.135371502Z"
}
```

Dat het echt opgeslagen is, zagen we in de run van 18/10: in een latere request (toen TC-45a, een testcase die intussen geschrapt is) registreerde de toegewezen instructor een resultaat voor dezelfde student en kreeg hij hetzelfde `id` (`bf987f17-...`) terug. Er werd dus een bestaand record bijgewerkt (upsert).

## Impact

Elke instructor kan examenresultaten van elke student in elke cursus aanmaken of overschrijven, bijvoorbeeld een student laten slagen of buizen in een cursus die hij of zij niet geeft. Daardoor zijn de resultaten niet meer betrouwbaar. Dezelfde ontbrekende rolcontrole als in [BUG-001](BUG-001-niet-toegewezen-instructor-leest-aanwezigheden.md), maar hier gaat het om schrijfrechten.

## Bijlagen

- Newman-request met body, response en gefaalde assertion (run van 18/10, nog met de oude nummering: TC-55 is nu TC-14c): ![TC-14c](images/BUG-002-tc55-examresult-201.png)
- Volledig rapport (lokaal): `reports/newman-report.html`
