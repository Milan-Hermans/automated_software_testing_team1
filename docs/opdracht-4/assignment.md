# PE 4: Eindopdracht

_Deadline en inleverwijze: zie Blackboard. Presentatie in groep._

## Doel

De API, de web interface en de mobiele app van QAcademy zijn getest. In de eindopdracht leveren we die testen op als één testsuite, rapporteren we de resultaten en presenteren we onze aanpak.

## Testsuite en rapport

- De volledige testsuite (API, web, mobiel) minstens 2 keer uitvoeren in GitHub Actions.
- Elke run levert een rapport op (bv. Allure; een andere tool mag ook).
- In het rapport is duidelijk welke testen falen en waarom.
- Falende testen zijn toegelaten als ze door een bug in de applicatie komen. Dan is er een bugrapport.
- De repository en het rapport bevatten geen wachtwoorden of tokens.

## Presentatie (in groep)

Runs van de voorbije dagen tonen, niet live uitvoeren. Elk teamlid komt aan het woord en beantwoordt vragen. Minstens behandelen:

- Inhoud van de testsuite: wat testen we op API-, web- en mobiel niveau, en wat bewust niet.
- Uitvoering: welke testen draaien wanneer (bv. een aparte smoke-suite).
- Testdata: hoe gaan we ermee om.
- Resultaten: welke testen falen en waarom.
- Kwaliteit en releaseadvies: wat zeggen de resultaten over het product, is het klaar voor release, welke bugs blokkeren, welke risico's blijven, wat is niet getest.
- Moeilijkheden.
- Terugblik: wat zouden we anders doen.

## Deliverables

1. De GitHub-repository, met in de README hoe de testen worden uitgevoerd en waar de runs en rapporten staan.
2. De presentatie (slides), geüpload op Blackboard.

## Checklist (team 1)

| Eis | Waar |
|---|---|
| Volledige suite in GitHub Actions | [`full-suite.yml`](../../.github/workflows/full-suite.yml) (en de drie losse pipelines) |
| Minstens 2 runs | Actions > Full suite: twee runs met resultaat laten staan voor de presentatie |
| Rapport per run | Artifact *testrapport* (`testrapport.html`, `.md` en `.json`) en de Summary van de run, gemaakt door [`test-report.py`](../../.github/scripts/test-report.py); daarnaast de artifacts per niveau (zie root-[README](../../README.md#eindopdracht-pe-4)) |
| Bugrapporten voor falende testen | [`bug-reports/`](../../bug-reports/) |
| Geen wachtwoorden of tokens | Secret `QACADEMY_PASSWORD`; `.env` in `.gitignore`; [`redact-secrets.py`](../../.github/scripts/redact-secrets.py) schoont rapporten, traces en logs op |
| README met uitvoeren en locatie van runs en rapporten | [root-README](../../README.md) |
| Releaseadvies en spreekpunten | [`releaseadvies.md`](releaseadvies.md) |

### Extra

| Wat | Waar |
|---|---|
| Automatisch een issue bij een onverwacht falende test op `main`, zonder dubbels | [`ci-issues.py`](../../.github/scripts/ci-issues.py), in de API-, web- en mobiele pipeline |
| Web-tests in Chromium, Firefox en WebKit ('s nachts en met `browser = alle`) | [`web-tests.yml`](../../.github/workflows/web-tests.yml) |
| Stabiele web-tests in 4 shards tegelijk | [`web-tests.yml`](../../.github/workflows/web-tests.yml) |
| Mutatiecontrole: elke stabiele web-test faalt aantoonbaar als zijn verwachte waarde verandert (110 van 110) | [`web-mutation-check.yml`](../../.github/workflows/web-mutation-check.yml), [`mutation-check.py`](../../web-tests/scripts/mutation-check.py) |
| Nachtelijke API-run | [`api-tests.yml`](../../.github/workflows/api-tests.yml) |
| Unittests van de CI-scripts | [`scripts-tests.yml`](../../.github/workflows/scripts-tests.yml) |
