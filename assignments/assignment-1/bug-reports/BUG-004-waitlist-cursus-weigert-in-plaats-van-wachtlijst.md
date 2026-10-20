# BUG-004: Volle WAITLIST-cursus weigert de inschrijving (409) in plaats van de student op de wachtlijst te zetten

| | |
|---|---|
| User story | US-04 (gevolg voor US-06) |
| Testcase | TC-52 (request: `TC-52 Stap 6 - Student 2 komt op de wachtlijst`), TC-53 (request: `TC-53 Stap 5 - Student 2 komt op de wachtlijst`); in testplan v1.0 waren dit TC-64 en TC-65 |
| Ernst | Hoog |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, run `t1-mvdjnrav` (lokaal, Newman) |
| Hertest | 2026-10-20, run `t1-mvgscamx` (lokaal, Newman, testplan v1.1): nog steeds `409` in plaats van `WAITLISTED`, met dezelfde vervolgfouten |
| Gemeld door | Milan Hermans, Niek Herrebout |

## Stappen om te reproduceren

Betalende cursus (TC-52):

1. Admin: `POST /api/admin/courses` met `"price": 60, "capacityPolicy": "WAITLIST"`. Daarna `PUT` met `"maxSubscribers": 1` en publiceren. De response van publish bevestigt `"capacityPolicy": "WAITLIST"` en `"status": "PUBLISHED"` (cursus `b5d93fa2-cba5-4028-903c-c5c12cbc7590`).
2. Student 1 (`student.fresh`) schrijft in (`PENDING_PAYMENT`) en betaalt met `EXTERNAL`. Resultaat: `CONFIRMED`, de cursus is vol.
3. Student 2 (`student.second`): `POST /api/subscriptions` met `{"courseId": "b5d93fa2-cba5-4028-903c-c5c12cbc7590"}`.

Gratis cursus (TC-53), dezelfde fout:

1. Admin: cursus met `"price": 0, "capacityPolicy": "WAITLIST"` en `"maxSubscribers": 1`, gepubliceerd (cursus `f72e3b7e-8620-4d2d-a6b0-ccf62703599a`).
2. Student 1 schrijft in. Resultaat: meteen `CONFIRMED`, de cursus is vol.
3. Student 2: `POST /api/subscriptions` met `{"courseId": "f72e3b7e-8620-4d2d-a6b0-ccf62703599a"}`.

## Verwacht resultaat

`201 Created` met `"status": "WAITLISTED"`. Wanneer student 1 annuleert, schuift de oudste wachtende door: naar `PENDING_PAYMENT` bij een betalende cursus, naar `CONFIRMED` bij een gratis cursus. Volgens [US-04](../rubrics/user-stories-sut.md#us-04-post-apisubscriptions):

> If CONFIRMED count has reached maxSubscribers: HARD_CAP courses reject; WAITLIST courses set status WAITLISTED instead.

en [US-06](../rubrics/user-stories-sut.md#us-06-delete-apisubscriptionsid):

> Cancelling a CONFIRMED seat on a course with a waitlist promotes the single oldest WAITLISTED subscriber (by subscribedAt) - that subscriber moves to PENDING_PAYMENT if the course is paid, CONFIRMED if free.

## Werkelijk resultaat

`409 Conflict` voor student 2 (en in TC-52 ook voor student 3):

```json
{
  "timestamp": "2026-10-18T08:09:20.180397933Z",
  "status": 409,
  "error": "Conflict",
  "message": "Course has reached capacity"
}
```

Gevolg: er staat niemand op de wachtlijst. Wanneer student 1 annuleert (`204`), schuift er dus niemand door. `GET /api/subscriptions/me` van student 2 en 3 bevat geen inschrijving voor deze cursussen. Daardoor falen ook de vervolgstappen TC-52 stap 7, 9 en 10 en TC-53 stap 7. Die vervolgfouten komen allemaal uit deze ene bug voort.

Een WAITLIST-cursus gedraagt zich dus als een HARD_CAP-cursus. Bij HARD_CAP gebeurt net het omgekeerde, zie [BUG-003](BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md). Het lijkt erop dat de twee capaciteitsregels in de code verwisseld zijn.

## Impact

De wachtlijstfunctie werkt niet. Studenten kunnen zich niet op de wachtlijst zetten voor een volle cursus. Een plaats die vrijkomt door een annulering wordt niet automatisch aan een wachtende gegeven, dus de cursus blijft half leeg terwijl er wel interesse was.

## Bijlagen

- Screenshots uit de run van 18/10, nog met de nummering van testplan v1.0 (TC-64 is nu TC-52, TC-65 is nu TC-53).
- TC-52 stap 3, de cursus is gepubliceerd als WAITLIST met `maxSubscribers: 1`: ![TC-52 stap 3](images/BUG-004-tc64-stap3-waitlist-gepubliceerd.png)
- TC-52 stap 6, `409` in plaats van `WAITLISTED` (betalende cursus): ![TC-52 stap 6](images/BUG-004-tc64-stap6-409-ipv-waitlisted.png)
- TC-53 stap 5, `409` in plaats van `WAITLISTED` (gratis cursus): ![TC-53 stap 5](images/BUG-004-tc65-stap5-409-ipv-waitlisted.png)
- Volledig rapport (lokaal): `reports/newman-report.html`
