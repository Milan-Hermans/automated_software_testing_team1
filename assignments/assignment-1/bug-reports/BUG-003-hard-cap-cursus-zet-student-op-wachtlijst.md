# BUG-003: Volle HARD_CAP-cursus zet een student op de wachtlijst in plaats van te weigeren

| | |
|---|---|
| User story | US-04 |
| Testcase | TC-48 (request: `TC-48 Stap 7 - Student 3 schrijft in op de volle cursus`) |
| Ernst | Hoog |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, run `t1-mvdjnrav` (lokaal, Newman) |
| Hertest | 2026-10-19, run `t1-mvff6b4x` (lokaal, Newman, testplan v1.1 met de nieuwe TC-nummers): de bug is er nog. De screenshots komen uit deze run |
| Gemeld door | Milan Hermans, Niek Herrebout |

## Stappen om te reproduceren

1. Admin: `POST /api/admin/courses` met `"price": 50, "capacityPolicy": "HARD_CAP"`. Daarna `PUT` met `"maxSubscribers": 1` en publiceren. De response van publish bevestigt `"capacityPolicy": "HARD_CAP"` en `"status": "PUBLISHED"` (cursus `076e75e7-fc9f-4c62-91ee-ab1e4e476045`).
2. Student 1 (`student.fresh`): `POST /api/subscriptions`. Resultaat: `PENDING_PAYMENT`.
3. Student 2 (`student.second`): `POST /api/subscriptions`. Resultaat: `PENDING_PAYMENT`. Dat klopt, want onbetaalde inschrijvingen tellen niet mee.
4. Student 1: `POST /api/payments/{subscriptionId}/checkout` met `{"method": "EXTERNAL"}`. Resultaat: `CONFIRMED`. De cursus zit nu vol (1/1 CONFIRMED).
5. Student 3 (`student.third`): `POST /api/subscriptions` met `{"courseId": "076e75e7-fc9f-4c62-91ee-ab1e4e476045"}`.

## Verwacht resultaat

`409 Conflict`, de inschrijving wordt geweigerd. Volgens [US-04](../rubrics/user-stories-sut.md#us-04-post-apisubscriptions):

> If CONFIRMED count has reached maxSubscribers: HARD_CAP courses reject; WAITLIST courses set status WAITLISTED instead.
>
> **Errors:** 409 - course not PUBLISHED, course at HARD_CAP capacity, or already actively subscribed.

## Werkelijk resultaat

`201 Created`, en de student staat op de wachtlijst:

```json
{
  "id": "f28b8ca0-2000-409d-943d-293b68975182",
  "courseId": "076e75e7-fc9f-4c62-91ee-ab1e4e476045",
  "courseTitle": "t1-mvdjnrav-s2 Scenario 2",
  "price": 50.00,
  "status": "WAITLISTED",
  "subscribedAt": "2026-10-18T08:09:19.465879669Z"
}
```

Een HARD_CAP-cursus gedraagt zich dus als een WAITLIST-cursus. Bij een WAITLIST-cursus gebeurt net het omgekeerde, zie [BUG-004](BUG-004-waitlist-cursus-weigert-in-plaats-van-wachtlijst.md). Het lijkt erop dat de twee capaciteitsregels in de code verwisseld zijn.

## Impact

Bij een cursus met een harde limiet (bv. door de grootte van het lokaal) komen studenten op een wachtlijst die er niet hoort te zijn. Als iemand annuleert, schuiven ze door. De student denkt nog kans te maken op een plaats, terwijl de admin die cursus net zonder wachtlijst wilde.

## Bijlagen

- Stap 3 in Newman, de cursus is gepubliceerd als HARD_CAP met `maxSubscribers: 1`: ![TC-48 stap 3](images/BUG-003-tc48-stap3-hardcap-gepubliceerd.png)
- Stap 7 in Newman, `201 WAITLISTED` in plaats van `409`: ![TC-48 stap 7](images/BUG-003-tc48-stap7-waitlisted-ipv-409.png)
- Volledig rapport (lokaal): `reports/newman-report.html`
