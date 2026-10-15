# BUG-XXX: <korte, concrete titel>

| Veld                | Waarde                                              |
| ------------------- | --------------------------------------------------- |
| **ID**              | BUG-XXX                                             |
| **Datum gevonden**  | DD-MM-YYYY                                          |
| **Gevonden door**   | <naam>                                              |
| **Omgeving**        | https://qacademya.duckdns.org (team 1)              |
| **Endpoint**        | `METHOD /api/...`                                   |
| **Rol / account**   | ADMIN / INSTRUCTOR / STUDENT (`username`)           |
| **Type**            | Functioneel / Autorisatie / Validatie / Performance |
| **Ernst**           | Kritiek / Hoog / Middel / Laag                      |
| **Prioriteit**      | Hoog / Middel / Laag                                |
| **Reproduceerbaar** | Altijd / Soms (x van y keer)                        |
| **Postman-test**    | `<folder> / <request> / <testnaam>`                 |
| **Testplan-ID**     | TC-XXX                                              |
| **Status**          | Open / Bevestigd / Opgelost                         |

## Samenvatting

<1–2 zinnen: wat gaat er mis en waarom is dat een probleem?>

## Precondities

- <bv. testdata gereset via `POST /api/admin/reset-test-data`>
- <bv. cursus met id X bestaat en heeft Y vrije plaatsen>

## Stappen om te reproduceren

1. Vraag een token op als `<username>`
2. Stuur het volgende request:

```http
POST /api/... HTTP/1.1
Host: qacademya.duckdns.org
Authorization: Bearer {{token}}
Content-Type: application/json
```

```json
{
  "veld": "waarde"
}
```

3. <eventuele volgende stap>

## Verwacht resultaat

- Statuscode: `XXX`
- <verwachte body / gedrag, met verwijzing naar Swagger of business rule>

## Werkelijk resultaat

- Statuscode: `XXX`

```json
{
  "werkelijke": "response"
}
```

## Bewijs

### Screenshot(s)

![Beschrijving van screenshot](./images/BUG-XXX-1.png)

![Beschrijving van screenshot](./images/BUG-XXX-2.png)

### Newman-output

```text
<plak hier de relevante falende assertion uit de Newman-run>
```

## Impact

<Wat is het gevolg voor gebruikers of het systeem? bv. student kan zich dubbel inschrijven, data-integriteit in gevaar.>

## Performance-metingen (enkel bij performance-bugs)

| Run            | Responstijd (ms) |
| -------------- | ---------------- |
| 1              |                  |
| 2              |                  |
| 3              |                  |
| 4              |                  |
| 5              |                  |
| **Gemiddelde** |                  |
| **Min / Max**  | /                |

Drempelwaarde: `{{maxResponseTimeMs}}` = 2000 ms

## Opmerkingen

<workarounds, vermoedelijke oorzaak, gerelateerde bugs>
