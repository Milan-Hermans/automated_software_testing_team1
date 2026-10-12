# Opdracht 1 - Automated API Testing (PE 1)

_Bron: Blackboard, 43SWM3230 Automated Software Testing, Evaluaties › Permanente Evaluatie (60%) › Deel 1: API testing (15%). De wachtwoorden van de testaccounts staan bewust niet in deze repo (zie [Inloggen](#inloggen))._

| | |
|---|---|
| **Deadline** | maandag 26 oktober 2026, 23:59 |
| Gewicht | 15% (deel 1 van de permanente evaluatie, die 60% telt) |
| Team | Team 1: Milan Hermans, Niek Herrebout |
| Rubric | [rubrics/rubric-api-testing.md](rubrics/rubric-api-testing.md) |
| User stories van de SUT | [rubrics/user-stories-sut.md](rubrics/user-stories-sut.md) |

## Doel

Als test automation engineer ben je verantwoordelijk voor het grondig testen van een toepassing voor een opleidingsplatform (QAcademy): cursussen, modules, inschrijvingen, aanwezigheden en examenresultaten. In deze opdracht test je de REST API van deze toepassing met behulp van **Postman**.

De backend is gebouwd in Spring Boot, authenticatie loopt via Keycloak, en de gegevens worden opgeslagen in een PostgreSQL-database.

## Vereisten

In deze eerste fase test je de API met **Postman**. Zorg ervoor dat je testoplossing voldoet aan de eisen die in de rubrics worden gesteld.

Je stelt een testplan op waarin je de uit te voeren testen beschrijft en nadenkt over de data die je nodig hebt om de testen uit te voeren. Vervolgens implementeer je de testen. Tenslotte neem je je testen op in een **GitHub Actions-pipeline** die manueel uitgevoerd kan worden en een testrapport genereert.

## Het systeem: QAcademy

| | Team 1 | Team 2 |
|---|---|---|
| API | https://qacademya.duckdns.org | https://qacademyb.duckdns.org |
| Swagger | https://qacademya.duckdns.org/swagger-ui.html | https://qacademyb.duckdns.org/swagger-ui.html |
| Keycloak | https://qacademy-auth.duckdns.org | https://qacademy-auth.duckdns.org |

Keycloak is gedeeld tussen beide teams.

## Inloggen

Een bearer-token verkrijg je met een POST-verzoek naar Keycloak:

```
POST https://qacademy-auth.duckdns.org/realms/qacademy/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

grant_type=password
client_id=qacademy-test-tools
username=<username>
password=<wachtwoord>
```

`qacademy-test-tools` is een public client (geen client secret). De respons bevat een `access_token` (JWT, ca. 5 minuten geldig) en een `refresh_token`.

| Username | Rol |
|---|---|
| admin.test | ADMIN |
| instructor.test | INSTRUCTOR |
| student.fresh | STUDENT |
| student.second | STUDENT |
| student.third | STUDENT |

Het wachtwoord staat in de opdracht op Blackboard. In deze repo zit het nergens: lokaal geef je het mee aan Newman met `--env-var "password=..."`, in GitHub Actions komt het uit de repository secret `QACADEMY_PASSWORD`.

## Testdata resetten

`POST /api/admin/reset-test-data` (met een ADMIN-token) verwijdert inschrijvingen, betalingen, aanwezigheden en examenresultaten. Cursussen, modules en locaties blijven bestaan. Dit endpoint is operationeel gereedschap, geen onderdeel van de functionaliteit die getest moet worden.

## Deliverables

Eén teamlid maakt een private GitHub-repository aan, voegt de docent (`custersnele`) en de andere teamleden toe als collaborator, en plaatst daarin:

- **Testplan** (xls of ander formaat)
- **Bug reports**
- **Postman-collectie + environment** (`.json`-bestanden), command-line uitvoerbaar via Newman
- **CI/CD-pipeline:** een GitHub Actions-workflow (`.github/workflows/`) die manueel gestart kan worden, de Postman-collectie via Newman uitvoert tegen de eigen server en een testrapport publiceert als build-artifact. Een rode build omdat een test een bug opvangt is normaal en verwacht; het testrapport moet ook bij een rode build gegenereerd en gepubliceerd worden.

## Belangrijke opmerkingen

1. **Scope:** test de API voor cursussen, modules, inschrijvingen, aanwezigheden en examenresultaten. Test **niet** de feature-flag-endpoints (`/api/admin/feature-flags`); een 403 daarop is verwacht gedrag, geen bug.
2. **Elk team heeft een eigen combinatie van bugs actief.** Vergelijk dus geen bugrapporten met andere teams.
3. **Niet-functionele observatie:** één van de endpoints kan opvallend trage en wisselende responstijden vertonen. Noteer dit als bevinding (performance-issue).
4. **Problemen met de SUT:** stuit je op een bug die verder testen onmogelijk maakt, of werkt de server niet, stuur dan zo snel mogelijk een bericht naar de docent.
