# QAcademy API testing

Deze repository bevat de testoplossingen voor drie opdrachten. Elke opdracht
heeft een eigen rubricbestand. Opdracht 1 heeft al een uitgewerkte basisstructuur;
opdrachten 2 en 3 blijven voorlopig leeg totdat hun vereisten bekend zijn.

## Logboeken
| assignment | logboek |
|---|---|
| assignment 1 | [`assignments/assignment-1/docs/logboek.md`](assignments/assignment-1/docs/logboek.md) |
| assignment 2 | [`assignments/assignment-2/docs/logboek.md`](assignments/assignment-2/docs/logboek.md) |
| assignment 3 | [`assignments/assignment-3/docs/logboek.md`](assignments/assignment-3/docs/logboek.md) |


## Mappenstructuur

```text
.
├── .github/
│   └── workflows/                 # Workflows voor alle opdrachten
├── package.json                   # Newman + reporters, npm-scripts per opdracht
├── tools/                         # Hulpscripts (samenvatting van Newman-rapporten)
└── assignments/
    ├── assignment-1/
    │   ├── assignment.md          # Opdrachtbeschrijving
    │   ├── rubrics/               # Rubric voor deze opdracht (.xlsx, enz.)
    │   ├── bug-reports/
    │   │   └── images/            # Screenshots bij bugrapporten
    │   ├── docs/
    │   │   └── test-plan/         # Testplan
    │   ├── postman/
    │   │   ├── collections/       # Postman-collecties (.json)
    │   │   ├── environments/      # Postman-environments (.json)
    │   │   └── data/              # CSV/JSON-data voor data-driven runs
    │   └── reports/               # Newman-rapporten
    ├── assignment-2/
    │   └── rubrics/               # Rubric; overige mappen volgen later
    └── assignment-3/
        └── rubrics/               # Rubric; overige mappen volgen later
```

## Belangrijke afspraken

- Voeg geen wachtwoorden, tokens of andere secrets toe aan Git.
- Bewaar de rubric van elke opdracht in de bijbehorende `rubrics/`-map.
- Gebruik voor elke opdracht een eigen structuur zodra de vereisten bekend zijn.
- Gebruik environment-templates zonder echte credentials; gevoelige waarden
  worden via Newman/GitHub Actions aangeleverd.
- Afbeeldingen bij bugrapporten horen in
  `assignments/assignment-x/bug-reports/images/`.
- Gegenereerde rapporten horen in de `reports/`-map van de juiste opdracht.
- GitHub Actions-workflows blijven onder `.github/workflows/`, maar krijgen een
  duidelijke naam met het opdrachtnummer.

## Opdracht 1: API-tests uitvoeren

Testplan: [`assignments/assignment-1/docs/test-plan/testplan.md`](assignments/assignment-1/docs/test-plan/testplan.md).

### Lokaal met Newman

Eenmalig de dependencies (Newman en de htmlextra-reporter) installeren:

```bash
npm ci
```

Daarna de hele collectie tegen de server van team 1 draaien. Het wachtwoord van de
testaccounts geef je mee op de command line; het staat nergens in de repo:

```bash
npm run test:a1 -- --env-var "password=<wachtwoord>"
```

Het HTML-rapport komt in `assignments/assignment-1/reports/newman-report.html`.
`npm run test:a1:team2` draait dezelfde collectie tegen de server van team 2.

### In Postman

1. Importeer de collectie uit `assignments/assignment-1/postman/collections/` en
   beide environments uit `assignments/assignment-1/postman/environments/`.
2. Kies de environment "QAcademy - team 1" en vul bij `password` het wachtwoord in
   als *current value*, niet als *initial value* (die wordt gedeeld en mee geëxporteerd).
3. Run de hele collectie: latere folders gebruiken data uit eerdere folders.

Exporteer je de collectie of environment opnieuw, controleer dan of er geen
wachtwoord of token in het bestand staat.

### In GitHub Actions

Actions > **Assignment 1 - API tests (Newman)** > **Run workflow**, kies de server.
Het testrapport (HTML, JUnit en JSON) staat daarna bij de run onder *Artifacts*,
ook als de build rood is. Een rode build betekent dat een test een afwijking van
de user stories vond.

De workflow heeft de repository secret `QACADEMY_PASSWORD` nodig (Settings >
Secrets and variables > Actions). Enkel de eigenaar van de repo kan die toevoegen.
