# Logboek opdracht 4

Wat we wanneer deden voor de eindopdracht (één testsuite, rapport en presentatie). Deadline: maandag 14 december 2026, 16:00.

| Datum | Wie | Wat we gedaan hebben |
|---|---|---|
| 09/12/2026 | Milan | `full-suite.yml` toegevoegd: API, web en mobiel na elkaar in één run met een overzicht. De drie pipelines kregen een `workflow_call`-trigger en blijven los te starten. |
| 09/12/2026 | Milan | Poort per niveau: enkel fouten zonder bugrapport maken een pipeline rood. API: `api-tests/known-bugs.json`, `tools/classify.mjs` en `tools/newman-gate.mjs` (lokaal getest met een nagebootst rapport van de run van 8/12: 11 bekende assertions, 0 onverwacht). Web en mobiel: `known-bugs.json` en `scripts/test-summary.py --bugs`. De samenvatting toont bij elke bekende bug een link naar het bugrapport. |
| 09/12/2026 | Milan | Smoke per niveau (`suite = smoke`): API-folders Setup, Autorisatie, Publieke catalogus en Opruimen; web `@Tag("smoke")` (login per rol, publieke catalogus); mobiel `@smoke`. READMEs en `bug-reports/README.md` bijgewerkt. |
| 09/12/2026 | Milan | Full suite run #1 op `main` geslaagd (37 min, poort groen op alle niveaus): API 11 assertions rood door BUG-001 tot 005, web 120 stabiele tests groen en 27 bug-tests rood, mobiel 21 groen en 1 bug-scenario (MOB-BUG-001) rood. Rubrics nagelopen tegen testplan, stories en auteurschap, en de bugrapporten gecontroleerd. "Rooktest" overal hernoemd naar "smoketest". Mobiele samenvatting toont de koppeling met bekende bugs nu enkel in de ronde bekende-bugs. `releaseadvies.md` toegevoegd met spreekpunten voor de presentatie. |
