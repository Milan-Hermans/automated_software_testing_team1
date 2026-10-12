# QAcademy API testing

Deze repository bevat de testoplossingen voor drie opdrachten. Elke opdracht
heeft een eigen rubricbestand. Opdracht 1 heeft al een uitgewerkte basisstructuur;
opdrachten 2 en 3 blijven voorlopig leeg totdat hun vereisten bekend zijn.

## Mappenstructuur

```text
.
├── .github/
│   └── workflows/                 # Workflows voor alle opdrachten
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
