# Bugrapporten opdracht 2 (web)

Eén bestand per bug, volgens [`WEB-BUG-template.md`](WEB-BUG-template.md). Screenshots staan in [`images/`](images/). Tests die een bekende bug aantonen, hebben `@Tag("known-bug")` en draaien in de aparte, niet-blokkerende job "Bekende bugs" van de pipeline. Zolang de bug bestaat, zijn die tests rood.

| Bug | Titel | Ernst | Web-test | API-bug opdracht 1 |
|---|---|---|---|---|
| [WEB-BUG-001](WEB-BUG-001-hardcap-vol-student-op-wachtlijst.md) | Volle HARD_CAP-cursus zet student op wachtlijst | Hoog | `CapacityPolicyTest.fullHardCapCourseRejectsThirdStudent` | BUG-003 |
| [WEB-BUG-002](WEB-BUG-002-waitlist-vol-weigert-in-plaats-van-wachtlijst.md) | Volle WAITLIST-cursus weigert in plaats van wachtlijst | Hoog | `CapacityPolicyTest.fullWaitlistCourseQueuesNextStudent`, `CancelSubscriptionTest.cancellingConfirmedSeatPromotesOldestWaitlisted` | BUG-004 |
| [WEB-BUG-003](WEB-BUG-003-ongeldige-filter-geeft-backend-melding.md) | Ongeldige filter meldt dat de backend niet draait | Laag | `CatalogFilterTest.invalidFilterMessageDoesNotBlameBackend` | - |
| [WEB-BUG-004](WEB-BUG-004-detailpagina-ruwe-datums-en-prijs.md) | Detailpagina toont ruwe ISO-datums en andere prijsnotatie | Laag | - (esthetisch) | - |
| [WEB-BUG-005](WEB-BUG-005-instructor-ziet-en-wijzigt-vreemde-cursus.md) | Instructor ziet en wijzigt een vreemde cursus | Kritiek | `InstructorAttendanceAndResultsTest.cannotReadAttendanceOfForeignCourse`, `attendancePageOfForeignCourseShowsNoStudents`, `cannotRecordExamResultForForeignCourse` | BUG-001, BUG-002 |

De bugs zijn handmatig bevestigd met Playwright op 5 november 2026 en zijn vastgelegd als tests. Komt er een nieuwe versie van de SUT, draai dan de job "Bekende bugs" opnieuw: wordt een test groen, dan is de bug opgelost en verwijderen we de tag.
