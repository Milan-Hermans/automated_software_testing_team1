# WEB-BUG-005: Een instructor ziet de studenten van een cursus waaraan hij niet is toegewezen en kan er een resultaat voor registreren

| | |
|---|---|
| User story | I3: als instructor registreer ik aanwezigheid en examenresultaten van mijn cursus, en niet die van andermans cursus |
| Testcase | `InstructorAttendanceAndResultsTest.cannotReadAttendanceOfForeignCourse`, `attendancePageOfForeignCourseShowsNoStudents` en `cannotRecordExamResultForForeignCourse` (tag `known-bug`) |
| Ernst | Kritiek |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 5 nov 2026, handmatig verkend met Playwright en daarna als test vastgelegd |
| Gemeld door | Niek |
| Reproduceerbaar | 2 van 2 pogingen |
| Gerelateerd | BUG-001 en BUG-002 uit de API-tests (zelfde oorzaak, nu ook zichtbaar in de UI) |

## Stappen om te reproduceren

1. Maak als admin een gepubliceerde cursus **zonder** instructor en schrijf `student.fresh` in (`CONFIRMED`).
2. Log in als `instructor.test` (niet toegewezen aan deze cursus).
3. Open rechtstreeks `/courses/<id>/attendance` van die cursus.
4. Doe via de API als `instructor.test` een `POST /api/admin/exam-results` voor dezelfde cursus.

## Verwacht resultaat

De instructor is niet toegewezen aan de cursus: de API antwoordt met HTTP 403 (US-26, US-28) en de UI toont de studenten niet.

## Werkelijk resultaat

- `GET /api/admin/courses/<id>/attendance` antwoordt **200** voor de niet-toegewezen instructor.
- De pagina Attendance toont de rij **Student Fresh** met een keuzelijst om aanwezigheid te registreren.
- `POST /api/admin/exam-results` antwoordt **201**: het resultaat wordt opgeslagen.

## Impact

Elke instructor kan namen van studenten van andere docenten inzien en hun aanwezigheid en examenresultaten wijzigen, en daarmee bepalen wie een certificaat krijgt. Dat is een autorisatiefout met directe gevolgen voor de uitgereikte certificaten.

## Bewijs

![Attendance-pagina van een vreemde cursus](images/WEB-BUG-005-instructor-ziet-vreemde-cursus.png)
