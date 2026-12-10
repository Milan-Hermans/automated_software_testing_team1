# Teststrategie en architectuur van de testsuite

Dit document legt uit hoe onze testautomatiseringsoplossing (TAS) is opgebouwd en waarom. Het gebruikt het vocabularium van de cursus (testpiramide, generieke testautomatiseringsarchitectuur gTAA, testware). De details per niveau staan in de README van `api-tests/`, `web-tests/` en `mobile-tests/`.

## Doel van de automatisering

Onze tests geven vertrouwen dat QAcademy nog werkt zoals het gespecificeerd is, en ze draaien snel en herhaalbaar in GitHub Actions. Ze zijn geen vervanging voor exploratief testen: een geautomatiseerde test controleert enkel wat iemand al heeft opgeschreven. Wat we bewust niet automatiseren (belasting, iOS, esthetiek, andere browsers) staat in [`docs/opdracht-4/releaseadvies.md`](opdracht-4/releaseadvies.md).

## Testpiramide

| Laag | Tool | Rol | Aandeel |
|---|---|---|---|
| API | Postman + Newman | Snel en stabiel: autorisatie per rol, validatie, capaciteitsbeleid, scenario's, responstijd | de meeste controles (104 requests, 226 assertions) |
| Web | Playwright for Java + JUnit 5 | Echte UI en Keycloak-login: gebruikersflows per rol | 165 tests (138 stabiel, 27 voor bekende bugs) |
| Mobiel | Appium + Cucumber | Gerichte kernflows op een Android-emulator | 27 scenario's (26 stabiel, 1 voor een bekende bug) |

De piramide blijft breed onderaan: wat op API-niveau kan, testen we daar en niet via de UI. Zo vermijden we een "ijskegel" met veel trage UI-tests en weinig snelle tests.

## Lagen van de TAS (gTAA)

| gTAA-laag | Bij ons |
|---|---|
| Testdefinitie | Postman-requests met test-scripts, JUnit-testklassen met Playwright, Gherkin-scenario's (`.feature`) |
| Testaanpassing | Page Objects en schermklassen (locators op `data-testid`), `CourseFactory`/`RunId` voor testdata, fixtures voor ingelogde sessies, Appium-driver en hooks |
| Testuitvoering | Newman, Maven Surefire en Cucumber-runner, gestart door `api-tests.yml`, `web-tests.yml`, `mobile-tests.yml` en `full-suite.yml` |
| Rapportage | HTML-, JUnit- en JSON-rapporten als artifact, samenvatting per niveau in de Summary van de run, link naar het bugrapport bij bekende bugs |

## Testware

- **Testcases:** per niveau gekoppeld aan user stories (testplan in [`docs/opdracht-1/testplan.md`](opdracht-1/testplan.md), stories voor mobiel in [`docs/opdracht-3/rubrics/user-stories-mobile.md`](opdracht-3/rubrics/user-stories-mobile.md)).
- **Testdata:** elke test maakt zijn eigen data met een unieke run-id en ruimt die op, zodat runs elkaar niet storen.
- **Testomgeving:** de externe SUT van team 1 en gedeelde testaccounts. Het wachtwoord zit enkel in het secret `QACADEMY_PASSWORD`.
- **Documentatie en bugrapporten:** [`bug-reports/`](../bug-reports/) en de logboeken per opdracht.

## Kwaliteiten van het framework

- **Makkelijk te onderhouden:** locators op één plaats (Page Objects), patronen Builder en Factory voor testdata, geen vaste waits.
- **Traceerbaar ("waarom faalt deze test?"):** elke bekende bug staat in `known-bugs.json` met link naar het bugrapport; falende tests bewaren trace, screenshot, page source of Appium-log.
- **Rapportage voor belanghebbenden:** de Summary van de run toont per niveau wat groen is, wat rood is door een bekende bug en wat onverwacht faalt.

## Flaky tests

Een test die soms slaagt en soms faalt, ondermijnt het vertrouwen in de suite. Ons beleid:

1. In CI krijgt een webtest één retry; een test die enkel na een retry slaagt, staat als flaky in de samenvatting.
2. Een flaky test die een echt probleem aantoont, krijgt een bugrapport. Voorbeeld: BUG-006 (checkout rond de grens van 2000 ms).
3. Een test die niet te stabiliseren is, gaat in quarantaine (apart getagd) met een ticket, zodat hij de poort niet blokkeert maar niet vergeten wordt.

## Wanneer draait wat

| Moment | Wat | Waarom |
|---|---|---|
| Bij een pull request of push op `web-tests/` of `mobile-tests/` | Het bijhorende niveau | Snel feedback op de wijziging (fail fast) |
| Nachtelijk | Web en mobiel | Veranderingen aan de SUT of de omgeving snel opmerken |
| Handmatig `suite = smoke` | Per niveau enkel de smoketests (ongeveer een vijfde van de looptijd van de volledige suite) | Snelle check na een nieuwe versie van de SUT |
| Handmatig `suite = full` | API, web en mobiel na elkaar | Eindresultaat en rapport; na elkaar omdat de API-collectie de gedeelde testdata reset |
