# Bugrapporten

Eén bestand per bug. API-bugs (PE 1) heten `BUG-xxx` en volgen [`BUG-template.md`](BUG-template.md); web-bugs (PE 2) heten `WEB-BUG-xxx` en volgen [`WEB-BUG-template.md`](WEB-BUG-template.md); mobiele bugs (PE 3) heten `MOB-BUG-xxx` en volgen [`MOB-BUG-template.md`](MOB-BUG-template.md).

## API (PE 1, Postman/Newman)

| Bug | Testcase | Ernst | Samenvatting |
|---|---|---|---|
| [BUG-001](BUG-001-niet-toegewezen-instructor-leest-aanwezigheden.md) | TC-14b | Kritiek | Niet-toegewezen instructor kan aanwezigheden lezen (200 in plaats van 403) |
| [BUG-002](BUG-002-niet-toegewezen-instructor-registreert-examenresultaat.md) | TC-14c | Kritiek | Niet-toegewezen instructor kan een examenresultaat registreren (201 in plaats van 403) |
| [BUG-003](BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md) | TC-18 | Hoog | Volle HARD_CAP-cursus zet een student op de wachtlijst in plaats van 409 |
| [BUG-004](BUG-004-waitlist-cursus-weigert-in-plaats-van-wachtlijst.md) | TC-19 | Hoog | Volle WAITLIST-cursus geeft 409 in plaats van WAITLISTED |
| [BUG-005](BUG-005-draft-cursus-niet-opvraagbaar-via-publiek-detail.md) | TC-05 | Midden | Publiek detail geeft 404 voor een bestaande DRAFT-cursus |
| [BUG-006](BUG-006-checkout-trage-en-wisselende-responstijd.md) | TC-20 | Midden | Checkout met EXTERNAL is traag en wisselend (tot 2122 ms) |

## Web (PE 2, Playwright)

Screenshots staan in [`images/`](images/). Tests die een bekende bug aantonen, hebben `@Tag("known-bug")` en draaien in de aparte, niet-blokkerende job "Bekende bugs" van de pipeline. Zolang de bug bestaat, zijn die tests rood.

| Bug | Titel | Ernst | Web-test | API-bug opdracht 1 |
|---|---|---|---|---|
| [WEB-BUG-001](WEB-BUG-001-hardcap-vol-student-op-wachtlijst.md) | Volle HARD_CAP-cursus zet student op wachtlijst | Hoog | `CapacityPolicyTest.fullHardCapCourseRejectsThirdStudent` | BUG-003 |
| [WEB-BUG-002](WEB-BUG-002-waitlist-vol-weigert-in-plaats-van-wachtlijst.md) | Volle WAITLIST-cursus weigert in plaats van wachtlijst | Hoog | `CapacityPolicyTest.fullWaitlistCourseQueuesNextStudent`, `CancelSubscriptionTest.cancellingConfirmedSeatPromotesOldestWaitlisted` | BUG-004 |
| [WEB-BUG-003](WEB-BUG-003-ongeldige-filter-geeft-backend-melding.md) | Ongeldige filter meldt dat de backend niet draait | Laag | `CatalogFilterTest.invalidFilterMessageDoesNotBlameBackend` | - |
| [WEB-BUG-004](WEB-BUG-004-detailpagina-ruwe-datums-en-prijs.md) | Detailpagina toont ruwe ISO-datums en andere prijsnotatie | Laag | - (esthetisch) | - |
| [WEB-BUG-005](WEB-BUG-005-instructor-ziet-en-wijzigt-vreemde-cursus.md) | Instructor ziet en wijzigt een vreemde cursus | Kritiek | `InstructorAttendanceAndResultsTest.cannotReadAttendanceOfForeignCourse`, `attendancePageOfForeignCourseShowsNoStudents`, `cannotRecordExamResultForForeignCourse` | BUG-001, BUG-002 |
| [WEB-BUG-006](WEB-BUG-006-geen-cancel-knop-bij-onbetaalde-inschrijving.md) | Onbetaalde inschrijving heeft geen Cancel-knop | Midden | `CancelSubscriptionTest.cancelPendingPaymentSubscription` | - |
| [WEB-BUG-007](WEB-BUG-007-lege-pagina-na-redirect.md) | Na een geweigerde pagina blijft het scherm leeg i.p.v. de catalogus | Midden | `StudentAuthorizationTest` en `InstructorAuthorizationTest`: alle `...RedirectToCatalog`-tests | - |
| [WEB-BUG-008](WEB-BUG-008-publieke-detailpagina-toont-oude-prijs.md) | Publieke detailpagina toont na het wijzigen nog de oude prijs | Hoog | `AdminCourseManagementTest.editTitleAndPrice` | - |

De bugs zijn handmatig bevestigd met Playwright op 5 november 2026 en zijn vastgelegd als tests. Komt er een nieuwe versie van de SUT, draai dan de job "Bekende bugs" opnieuw: wordt een test groen, dan is de bug opgelost en verwijderen we de tag.

## Mobiel (PE 3, Appium)

Scenario's die een bekende bug aantonen, hebben de tag `@known-bug`. De pipeline `mobile-tests.yml` draait ze in een aparte, niet-blokkerende ronde *bekende-bugs*, na de ronde *stabiel*. Zolang de bug bestaat, zijn ze rood.

| Bug | Titel | Ernst | Scenario | Toestel / Android / app |
|---|---|---|---|---|
| [MOB-BUG-001](MOB-BUG-001-retry-na-offline-zoeken-toont-geen-resultaat.md) | Retry na offline zoeken toont het zoekresultaat niet | Midden | `mobile/offline.feature`: "Zoeken zonder verbinding in een geladen lijst, Retry na herstel toont het zoekresultaat" | Pixel 6-emulator / 14 (API 34) / 1.0.0 |

## Koppeling met de pipelines

Elke bug die een test rood maakt, staat ook in een koppelbestand, zodat de samenvatting van de run bij de falende test het bugrapport toont en de pipeline enkel rood wordt bij een fout zonder bugrapport:

| Niveau | Koppelbestand | Samenvatting |
|---|---|---|
| API | [`api-tests/known-bugs.json`](../api-tests/known-bugs.json) | tabel *Bekende bugs* met link naar het bugrapport |
| Web | [`web-tests/known-bugs.json`](../web-tests/known-bugs.json) | job *Bekende bugs* |
| Mobiel | [`mobile-tests/known-bugs.json`](../mobile-tests/known-bugs.json) | ronde *bekende-bugs* |

Een nieuwe bug melden: bugrapport schrijven, rij toevoegen aan de tabel hierboven en aan het koppelbestand van het niveau. Vaak begint dat bij een automatisch issue: faalt een test onverwacht op `main`, dan maakt de pipeline een issue met label `ci-fout` (zie [root-README](../README.md#automatische-issues-bij-een-gefaalde-run-bonus)). Is de oorzaak een bug van de app, dan wordt dat issue een bugrapport hier, de test wordt gekoppeld en het issue gesloten. Wordt een bug opgelost, dan verwijderen we de rij uit het koppelbestand (en bij web/mobiel de tag `known-bug`).
