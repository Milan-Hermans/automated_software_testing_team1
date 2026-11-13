# Logboek opdracht 1

Hier houden we bij wat we wanneer gedaan hebben voor de eerste opdracht, het testen van de API van QAcademy met Postman. We vullen het aan na elke werksessie.

| Datum | Wie | Wat we gedaan hebben |
|---|---|---|
| 12/10/2026 | Niek | Opdracht, rubric en user stories van Blackboard gehaald en doorgenomen. |
| 12/10/2026 | Milan | Repository aangemaakt op GitHub, met de mappenstructuur en onze afspraken in de README. Docent (`custersnele`) en Niek toegevoegd als collaborator. |
| 13/10/2026 | Milan + Niek | Swagger van onze server (team 1) doorlopen en de endpoints per domein opgelijst: cursussen, modules, inschrijvingen, aanwezigheden en examenresultaten. Afgesproken wat buiten scope valt (feature flags, reset-endpoint). |
| 13/10/2026 | Milan | Postman-environment opgezet en een Keycloak-tokenrequest per rol (admin, instructor, student) gemaakt. Wachtwoord als variabele, niet in de repo. |
| 13/10/2026 | Niek | Opzet van het testplan: structuur, testtechnieken (equivalentieklassen, grenswaarden, autorisatie per rol) en benodigde testdata. |
| 14/10/2026 | Niek | Testcases uitgeschreven voor cursussen en modules, gekoppeld aan de user stories. |
| 14/10/2026 | Milan | Testcases uitgeschreven voor inschrijvingen, aanwezigheden en examenresultaten, gekoppeld aan de user stories. |
| 14/10/2026 | Milan | Collectie opgebouwd met mappen per domein; pre-request script dat automatisch een geldig token ophaalt. |
| 15/10/2026 | Niek | Eerste tests geïmplementeerd voor cursussen en modules (statuscodes, responsestructuur, validatie van verplichte velden). |
| 15/10/2026 | Milan | Eerste tests geïmplementeerd voor inschrijvingen, inclusief autorisatietests (student mag geen andere studenten inschrijven). |
| 15/10/2026 | Milan + Niek | Collectie lokaal uitgevoerd met Newman en de eerste afwijkingen genoteerd om als bug report uit te werken. |
| 18/10/2026 | Milan + Niek | Bug reports gemaakt. Eerst de run hersteld: wachtwoord in de environment van team 1 gezet, de lege `adminToken` uit de environment en de kapotte request `Login Admin` uit de collectie gehaald. Daarna de 14 rode tests geanalyseerd tegen de user stories en uitgewerkt in BUG-001 tot BUG-005, met screenshots uit het Newman-rapport. Responstijden over 4 runs gemeten en het trage checkout-endpoint gerapporteerd als BUG-006 (performance). |
| 20/10/2026 | Milan | Testcases herbekeken op aanraden van de lector (testplan v1.1): van 66 naar 54 door testcases die dezelfde regel controleren samen te voegen en één dubbele roster-request te schrappen. Alle validatieregels en bug-vindende tests behouden. Collectie, testplan, README en bug reports naar de nieuwe nummering. Hertest (run `t1-mvgscamx`): 178 requests, 422 assertions, dezelfde 14 rode tests. Performance testen uitgewerkt in README en testplan (4.5), samenvatting in GitHub Actions toont nu de responstijden per endpoint. |
