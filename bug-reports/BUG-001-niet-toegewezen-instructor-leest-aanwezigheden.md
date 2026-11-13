# BUG-001: Niet-toegewezen instructor kan de aanwezigheden van een cursus lezen

| | |
|---|---|
| User story | US-26 |
| Testcase | TC-14 (request: `TC-14b Niet-toegewezen instructor leest aanwezigheden`); eerder TC-41c en daarvoor TC-52c |
| Ernst | Kritiek |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, run `t1-mvdjnrav` (lokaal, Newman) |
| Hertest | 2026-10-20, run `t1-mvgscamx` (lokaal, Newman, testplan v1.1): nog steeds `200` in plaats van `403` |
| Gemeld door | Milan Hermans, Niek Herrebout |

## Stappen om te reproduceren

1. Log in als admin en maak een betalende cursus aan (`POST /api/admin/courses`). Plan ze in met `PUT /api/admin/courses/{id}` en wijs enkel instructor `t1-mvdjnrav-instructor` toe (`instructorIds: ["0b9ba01d-b119-4a77-8f04-588eeee92a3b"]`). Publiceer daarna de cursus.
2. Haal een token op voor `instructor.test`. Die instructor is **niet** aan de cursus toegewezen.
3. Stuur met dat token `GET /api/admin/courses/9cc31d8a-c308-4eda-a260-710e66e5a15e/attendance`.

## Verwacht resultaat

`403 Forbidden`. Volgens [US-26](../docs/opdracht-1/rubrics/user-stories-sut.md#us-26-get-apiadmincoursesidattendance):

> **Access:** ADMIN (any course) or INSTRUCTOR (only if assigned to that course)
>
> **Errors:** 403 - INSTRUCTOR not assigned to this course.

## Werkelijk resultaat

`200 OK`, en de instructor krijgt de aanwezigheidslijst van de cursus te zien:

```json
[]
```

De lijst is leeg omdat er op dat moment nog geen aanwezigheden waren. De toegang zelf is het probleem: de rolcontrole voor toegewezen instructors wordt niet uitgevoerd.

## Impact

Elke instructor kan de aanwezigheden (namen en status van studenten) lezen van cursussen die hij of zij niet geeft. Dat is een lek van persoonsgegevens en gaat in tegen de autorisatieregel van US-26. Zie ook [BUG-002](BUG-002-niet-toegewezen-instructor-registreert-examenresultaat.md): dezelfde rolcontrole ontbreekt bij examenresultaten.

## Bijlagen

- Newman-request met response en gefaalde assertion (run van 18/10, nog met de oude nummering: TC-52c is nu TC-14b): ![TC-14b](images/BUG-001-tc52c-attendance-200.png)
- Volledig rapport (lokaal): `reports/newman-report.html`
