# Rubric – Web Testing (Playwright)

Score per categorie op 20 punten. Gewicht: Design patterns 15 %, Test implementation 60 %, Test execution, CI and Reporting 25 %.

| Niveau | Score |
|---|---|
| Uitstekend | 20 – 18 |
| Goed | 16 – 13 |
| Voldoende | ~10 |
| Onvoldoende | 8 – 0 |

## 1. Design patterns (15 %)

| Niveau | Beschrijving |
|---|---|
| **Uitstekend** | Overtreft de verwachtingen. POM en Factory/Builder consequent toegepast, plus herbruikbare fixtures (ingelogde sessie per rol). Duidelijke scheiding tussen pagina's, testdata en tests. |
| **Goed** | POM en Factory/Builder consequent toegepast. |
| **Voldoende** | POM meestal toegepast. |
| **Onvoldoende** | POM beperkt of niet toegepast; locators en logica verspreid door de tests. |

## 2. Test implementation (60 %)

| Niveau | Beschrijving |
|---|---|
| **Uitstekend** | Overtreft de verwachtingen: boven het "goed"-niveau ook autorisatie per rol systematisch getest (toegang geweigerd), bewijs dat gevonden bugs reproduceerbaar zijn, en sterke randgevallen. |
| **Goed** | 15 verschillende user stories getest door het team, en elk teamlid heeft minstens 8 eigen user stories getest met aantoonbare auteurschap. Het end-to-end scenario (cursus met 2 modules, max 2 studenten, inschrijven, aanwezigheid, eindresultaat, certificaat downloaden) is stabiel geautomatiseerd. Positieve én negatieve scenario's, randgevallen en grenswaarden. Tests maken hun eigen cursussen aan. Logische structuur, coding guidelines gevolgd. Tests falen alleen door bugs in de toepassing. |
| **Voldoende** | 10–12 user stories getest, geen volledig end-to-end scenario. Voldoende dekking. Bijna alle tests stabiel. Auteurschap grotendeels zichtbaar. |
| **Onvoldoende** | Coding guidelines genegeerd; onvoldoende user stories of meerdere onvoldoende getest; chaotische structuur; tests hangen van elkaar of van seed-data af; auteurschap niet te achterhalen of een teamlid heeft (bijna) niets zelf geschreven. |

## 3. Test execution, CI and Reporting (25 %)

| Niveau | Beschrijving |
|---|---|
| **Uitstekend** | Volledige suite headless vanaf de command line én in een werkende GitHub Actions-pipeline (push/PR, paths-filters, manueel starten). Pipeline faalt bij falende tests en publiceert altijd HTML-rapport, JUnit-XML en traces/screenshots als artifacts. Geheimen en URL's via secrets/variables, dezelfde code lokaal en in CI. Eén repository (mono-repo) met `api-tests/` en `web-tests/` en onafhankelijke pipelines; PR's enkel met groene pipeline. Voor elke falende test een gedetailleerd bugrapport (testcase, stappen, verwacht vs. actueel resultaat, ernst, bewijs). |
| **Goed** | Zelfde als uitstekend, maar zonder bonus, of met kleine tekortkomingen (bv. rapport niet altijd gepubliceerd, bugrapporten onvolledig). Mono-repo en pipelines werken. |
| **Voldoende** | Suite draait in CI maar met manuele stappen of onvolledig gescheiden structuur; rapportage en bugrapporten beperkt; secrets correct behandeld. |
| **Onvoldoende** | Geen werkende pipeline, tests falen door fouten in de testcode, wachtwoorden in de repository, API-tests verloren of niet meer werkend, of bugrapportering ontbreekt. |
