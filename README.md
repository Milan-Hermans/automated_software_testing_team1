# QAcademy API testing

Testoplossingen van team 1 (Milan Hermans, Niek Herrebout) voor de permanente evaluatie van het vak Automated Software Testing (PXL, 43SWM3230). We testen QAcademy, een opleidingsplatform met een Spring Boot-API achter Keycloak.

Elke opdracht heeft een eigen map onder `assignments/` met een eigen README. Daar staat de uitleg over hoe je de tests draait, waar het testplan en de bug reports staan, enzovoort.

## Opdrachten

| Opdracht | Onderwerp | Uitleg | Logboek |
|---|---|---|---|
| Opdracht 1 | API-tests met Postman en Newman | [`assignments/assignment-1/README.md`](assignments/assignment-1/README.md) | [`logboek.md`](assignments/assignment-1/docs/logboek.md) |
| Opdracht 2 | Nog niet bekend | - | [`logboek.md`](assignments/assignment-2/docs/logboek.md) |
| Opdracht 3 | Nog niet bekend | - | [`logboek.md`](assignments/assignment-3/docs/logboek.md) |

## Snel starten

Vereist: Node.js 22 (dezelfde versie als in GitHub Actions).

```bash
npm ci            # Newman en de htmlextra-reporter installeren (versies vast in package-lock.json)
npm run test:a1   # opdracht 1: Postman-collectie tegen de server van team 1
```

Meer uitleg in de README van de opdracht.

## Mappenstructuur

```text
.
├── .github/
│   └── workflows/
│       └── assignment-1-api-tests.yml  # Opdracht 1: Newman manueel starten in GitHub Actions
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
    ├── assignment-2/
    │   ├── docs/logboek.md
    │   └── rubrics/                    # Volgt zodra de opdracht bekend is
    └── assignment-3/
        ├── docs/logboek.md
        └── rubrics/                    # Volgt zodra de opdracht bekend is
```

## Afspraken

- Elke opdracht heeft haar eigen map met een README, `rubrics/`, `docs/` (logboek en testplan) en, waar nodig, `bug-reports/` en `reports/`.
- Het logboek van een opdracht vullen we aan na elke werksessie: datum, wie, wat.
- Bug reports volgen het template van de opdracht. Screenshots horen in `bug-reports/images/` en worden gelinkt in het report.
- Gegenereerde rapporten komen in de `reports/`-map van de opdracht en gaan niet in git. In GitHub Actions worden ze als artifact bewaard.
- Workflows staan onder `.github/workflows/` en hebben het opdrachtnummer in hun naam.
- Geen tokens of persoonlijke secrets in git. Uitzondering: het wachtwoord van de gedeelde testaccounts van de schoolomgeving staat in de environment van team 1, zodat de tests lokaal en in Postman na een clone meteen werken. GitHub Actions gebruikt die waarde niet, maar haalt het wachtwoord uit de repository secret `QACADEMY_PASSWORD`.
- Dependencies krijgen een vaste versie in `package-lock.json`. Installeer altijd met `npm ci`.
