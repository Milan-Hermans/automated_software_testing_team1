# QAcademy API testing

Testoplossingen van team 1 (Milan Hermans, Niek Herrebout) voor de permanente evaluatie van het vak Automated Software Testing (PXL, 43SWM3230). We testen QAcademy, een opleidingsplatform met een Spring Boot-API achter Keycloak.

Elke opdracht heeft een eigen map onder `assignments/` met een eigen README. Daar staat de uitleg over hoe je de tests draait, waar het testplan en de bug reports staan, enzovoort.

## Opdrachten

| Opdracht | Onderwerp | Uitleg | Logboek |
|---|---|---|---|
| Opdracht 1 | API-tests met Postman en Newman | [`assignments/assignment-1/README.md`](assignments/assignment-1/README.md) | [`logboek.md`](assignments/assignment-1/docs/logboek.md) |
| Opdracht 2 | Web testing met Playwright for Java | [`assignments/assignment-2/README.md`](assignments/assignment-2/README.md) | [`logboek.md`](assignments/assignment-2/docs/logboek.md) |
| Opdracht 3 | Nog niet bekend | - | [`logboek.md`](assignments/assignment-3/docs/logboek.md) |

## Snel starten

Opdracht 1 vereist Node.js 22 (dezelfde versie als in GitHub Actions):

```bash
npm ci            # Newman en de htmlextra-reporter installeren (versies vast in package-lock.json)
npm run test:a1   # opdracht 1: Postman-collectie tegen de server van team 1
```

Opdracht 2 vereist Java 21 en Maven. Het wachtwoord van de testaccounts staat niet in de repository maar in de omgevingsvariabele `QACADEMY_PASSWORD`:

```bash
cd assignments/assignment-2/web-tests
export QACADEMY_PASSWORD='...'    # zie de opdrachtbeschrijving
mvn test                          # alle web-tests, headless
```

In GitHub Actions starten we beide opdrachten met de knop **Run workflow** onder het tabblad Actions. Meer uitleg in de README van de opdracht.

## Mappenstructuur

```text
.
├── .github/
│   └── workflows/
│       ├── assignment-1-api-tests.yml  # Opdracht 1: Newman manueel starten in GitHub Actions
│       └── assignment-2-web-tests.yml  # Opdracht 2: Playwright-tests (manueel, PR/push, nachtelijk)
├── package.json                        # Newman + reporters, npm-scripts per opdracht
├── package-lock.json
├── tools/
│   └── newman-summary.mjs              # Zet een Newman JSON-rapport om naar een samenvatting voor GitHub Actions
└── assignments/
    ├── assignment-1/                   # API testing (zie de README in die map)
    │   ├── README.md
    │   ├── assignment.md               # Opdrachtbeschrijving
    │   ├── rubrics/                    # Rubric en user stories van de SUT
    │   ├── docs/                       # Logboek en testplan
    │   ├── postman/                    # Collectie en environments
    │   ├── bug-reports/                # Bug reports + template, screenshots in images/
    │   └── reports/                    # Newman-rapporten (niet in git)
    ├── assignment-2/                   # Web testing met Playwright (zie de README in die map)
    │   ├── README.md
    │   ├── docs/                       # Opdracht, stappenplan, logboek
    │   ├── rubrics/                    # Rubric
    │   ├── web-tests/                  # Maven-project: pages, factories, fixtures, tests, scripts
    │   └── bug-reports/                # WEB-BUG-rapporten + template, screenshots in images/
    └── assignment-3/
        ├── docs/logboek.md
        └── rubrics/                    # Volgt zodra de opdracht bekend is
```

## Structuur komt nog niet overeen met de opdracht

De mappenstructuur van deze repository is **nog niet in orde** volgens opdracht 2. Die vraagt een mono-repo met `api-tests/`, `web-tests/` en `bug-reports/` in de root, en `api-tests.yml` en `web-tests.yml` onder `.github/workflows/`. Bij ons staan de tests, het logboek en de bug reports nog per opdracht apart onder `assignments/`, en de workflows heten `assignment-N-...yml`. De deadline van opdracht 1 is al voorbij, en we willen de ingeleverde opdracht niet zomaar verplaatsen. We passen de structuur daarom **binnenkort aan, na toestemming van de docent**.

De gewenste structuur, zoals in de opdracht:

```text
<repo>/
├── README.md                  # overzicht, CI-badge(s), hoe alles lokaal en in CI draait
├── .github/workflows/
│   ├── api-tests.yml
│   └── web-tests.yml
├── api-tests/                 # je bestaande API-tests (verplaatst, niet herschreven)
├── web-tests/                 # nieuw: Playwright
│   ├── README.md
│   └── src/test/java/...      # pages/, factories/, tests/ (of gelijkwaardig)
└── bug-reports/               # bugrapporten (API én web), per bug een rij/bestand
```

Bij de verhuizing gebruiken we `git mv`, zodat de historiek van de API-tests bewaard blijft, en passen we de paden in de workflows en de links in de README's aan.

## Afspraken

- Elke opdracht heeft haar eigen map met een README, `rubrics/`, `docs/` (logboek en testplan) en, waar nodig, `bug-reports/` en `reports/`.
- Het logboek van een opdracht vullen we aan na elke werksessie: datum, wie, wat.
- Bug reports volgen het template van de opdracht. Screenshots horen in `bug-reports/images/` en worden gelinkt in het report.
- Gegenereerde rapporten komen in de `reports/`-map van de opdracht en gaan niet in git. In GitHub Actions worden ze als artifact bewaard.
- Workflows staan onder `.github/workflows/` en hebben het opdrachtnummer in hun naam.
- Geen tokens of persoonlijke secrets in git. Uitzondering: het wachtwoord van de gedeelde testaccounts van de schoolomgeving staat in de environment van team 1, zodat de tests lokaal en in Postman na een clone meteen werken. GitHub Actions gebruikt die waarde niet, maar haalt het wachtwoord uit de repository secret `QACADEMY_PASSWORD`.
- Dependencies krijgen een vaste versie in `package-lock.json`. Installeer altijd met `npm ci`.
- Opdracht 2: de web-tests lezen het wachtwoord enkel uit `QACADEMY_PASSWORD` (omgevingsvariabele of GitHub-secret), nooit uit een bestand in de repository. Maven-dependencies hebben een vaste versie in de `pom.xml`.
- We werken op branches en openen pull requests; de web-pipeline hoort groen te zijn voor een merge. Tests die een bekende bug van de SUT aantonen, hebben de tag `known-bug` en draaien in een aparte, niet-blokkerende job.
