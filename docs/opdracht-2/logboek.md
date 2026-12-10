# Logboek opdracht 2

Hier houden we bij wat we wanneer gedaan hebben voor de tweede opdracht, het end-to-end testen van de webinterface van QAcademy met Playwright. Deadline: 19 november 2026.

| Datum | Wie | Wat we gedaan hebben |
|---|---|---|
| 04/11/2026 | Niek | Opdracht en rubric doorgenomen en het lesmateriaal bekeken: het Playwright-voorbeeldproject (POM, fixtures, PDF-tickets testen) en de slides over best practices en rapportering. Samengevat wat de rubric voor "uitstekend" vraagt. |
| 04/11/2026 | Milan | Branch `web-testing` aangemaakt, map `assignment-2` ingericht, het stappenplan geschreven en de rubric leesbaar gemaakt. Afgesproken: alle code van opdracht 2 blijft in `assignments/assignment-2/`; de mono-repo-structuur uit de opdracht doen we later, na toestemming. |
| 05/11/2026 | Milan | De frontend van team 1 verkend met Playwright: routes per rol, de `data-testid`'s, de Keycloak-loginpagina. Vastgesteld dat een rechtstreekse URL naar een verboden pagina terugstuurt naar de catalogus en dat de catalogus 12 kaarten per pagina toont. |
| 05/11/2026 | Niek | Swagger en de Postman-collectie van opdracht 1 doorgenomen om de setup-endpoints te bepalen (cursus, modules, planning, publiceren, inschrijven, aanwezigheid, resultaat). Gevonden dat de Keycloak-client `qacademy-test-tools` tokens geeft voor de API-setup, en de inhoud van de certificaat-PDF onderzocht (cursus, modules, instructor, score). |
| 06/11/2026 | Milan | Maven-project `web-tests` opgezet (Java 21, Playwright 1.63.0, JUnit 6.1.3, vaste versies), `TestConfig` met properties en het wachtwoord uit een omgevingsvariabele, `Role`, en de JUnit-extension met `@WebTest`, `@LoginAs` en `@Author`: één login per rol via de echte Keycloak, een nieuwe browsercontext per test, trace en screenshot bij falen. |
| 06/11/2026 | Niek | `QAcademyApi` geschreven: tokens met cache, cursus aanmaken met modules, planning en instructor, publiceren, inschrijven en betalen, aanwezigheid en examenresultaat registreren, en opruimen (verwijderen of annuleren). |
| 07/11/2026 | Milan | Page objects voor de login, de catalogus en het cursusdetail, plus de eerste tests voor de catalogus. |
| 07/11/2026 | Niek | `CourseBuilder`, `CourseFactory` en `RunId` zodat elke test een eigen cursus met unieke titel en slug krijgt, en `TestData` dat alles na de test opruimt. |
| 09/11/2026 | Milan | Tests voor de catalogus: bladeren, filteren (zoekterm, prijs, gratis, leeftijd, upcoming, gecombineerd, geen resultaat, ongeldige grenswaarden), paginering en cursusdetail met modules in volgorde. Gevonden: een ongeldige filter meldt dat de backend niet draait (WEB-BUG-003). |
| 10/11/2026 | Milan | Tests voor het inloggen en uitloggen (geldig, fout wachtwoord, onbekende gebruiker, uitgeschakeld account) en de autorisatietests per rol: een student, instructor en bezoeker krijgen geen toegang tot admin-, instructor- of privépagina's. |
| 11/11/2026 | Milan | Page objects en tests voor de admin: cursus aanmaken, plannen, publiceren, depubliceren, annuleren, verwijderen, modules, locaties en gebruikers (nooit een admin aanmaken). |
| 12/11/2026 | Niek | Page objects en tests voor de student: inschrijven voor een betaalde en een gratis cursus, betalen, dubbele inschrijving, mijn inschrijvingen, aanwezigheid en examenresultaten. |
| 13/11/2026 | Niek | Tests voor HARD_CAP en WAITLIST en voor annuleren. De volle HARD_CAP-cursus zet de derde student op een wachtlijst, en de volle WAITLIST-cursus weigert de student: beide omgekeerd aan de user story (WEB-BUG-001 en WEB-BUG-002). Deze tests kregen de tag `known-bug`. |
| 14/11/2026 | Niek | Tests voor certificaten (inhoud van de PDF gecontroleerd met PDFBox, geen certificaat bij een gezakt examen) en voor de instructor: My courses, inschrijvingen zonder e-mailadres, aanwezigheid en resultaten. Bevestigd dat een niet-toegewezen instructor een vreemde cursus kan lezen en wijzigen (WEB-BUG-005). |
| 15/11/2026 | Milan + Niek | Samen het end-to-end scenario geschreven: admin maakt een cursus met 2 modules, maximum 2 deelnemers en een instructor en publiceert ze, twee studenten schrijven in en betalen, de instructor registreert aanwezigheid en eindresultaat, de geslaagde student downloadt het certificaat en de gezakte student heeft er geen. |
| 16/11/2026 | Milan | GitHub Actions-workflow `web-tests.yml` gebouwd: manueel starten, pull request, push en nachtelijk. Een job voor de stabiele tests en een niet-blokkerende job voor de bekende bugs, elk met HTML-rapport, JUnit-XML, traces en screenshots als artifact en een samenvatting met flaky tests. Het wachtwoord komt uit het secret `QACADEMY_PASSWORD`. |
| 16/11/2026 | Milan | Pipeline versneld: de stabiele tests lopen nu in 4 shards tegelijk (auth-visitor, auth-rollen, catalog-admin, student-instructor-e2e), met cache voor de Playwright-browsers en een `concurrency`-groep zodat runs elkaar niet storen. Een run duurde 30 tot 40 minuten omdat alle 139 tests na elkaar liepen. De falende tests blijven bewust rood: de pipeline moet ze detecteren en rapporteren. |
| 17/11/2026 | Niek | Bugrapporten WEB-BUG-001 tot WEB-BUG-005 geschreven met stappen, verwacht en werkelijk resultaat, ernst en screenshots, en de overzichtstabel in `bug-reports/README.md`. |
| 18/11/2026 | Milan | README's geschreven: die van `web-tests`, die van opdracht 2 en de hoofd-README, met een toelichting dat de mappenstructuur nog niet overeenkomt met de opdracht en binnenkort wordt aangepast. |
| 19/11/2026 | Milan + Niek | Laatste controle van de repository op wachtwoorden en server-IP's en de pipeline klaargezet om manueel te starten. |

## Opvolging

- ~~De volledige suite lokaal en in GitHub Actions draaien en elke test die niet slaagt onderzoeken.~~ Gedaan: sinds 8 december is de job *Stabiele tests* groen (PR #9 `fix-web-tests`); elke rode test hoort bij een bugrapport (WEB-BUG-001 tot 008), zie `web-tests/known-bugs.json`.
- Elke test bewust laten falen (een verwachte waarde aanpassen) om te zien dat de assertie iets aantoont, zoals de opdracht vraagt.
