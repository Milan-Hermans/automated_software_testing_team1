# BUG-004: Volle WAITLIST-cursus weigert de inschrijving (409) in plaats van de student op de wachtlijst te zetten

| | |
|---|---|
| User story | US-04 (gevolg voor US-06) |
| Testcase | TC-19 (request: `TC-19 Stap 6 - Student 2 komt op de wachtlijst`); eerder TC-52 en daarvoor TC-64. De gratis variant (eerder TC-53, daarvoor TC-65) is geschrapt: dezelfde fout, al gevonden door TC-19 |
| Ernst | Hoog |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Gevonden op | 2026-10-18, run `t1-mvdjnrav` (lokaal, Newman) |
| Hertest | 2026-10-20, run `t1-mvgscamx` (lokaal, Newman, testplan v1.1): nog steeds `409` in plaats van `WAITLISTED`, met dezelfde vervolgfouten |
| Gemeld door | Milan Hermans, Niek Herrebout |

## Stappen om te reproduceren

Betalende cursus (TC-19):

1. Admin: `POST /api/admin/courses` met `"price": 60, "capacityPolicy": "WAITLIST"`. Daarna `PUT` met `"maxSubscribers": 1` en publiceren. De response van publish bevestigt `"capacityPolicy": "WAITLIST"` en `"status": "PUBLISHED"` (cursus `b5d93fa2-cba5-4028-903c-c5c12cbc7590`).
2. Student 1 (`student.fresh`) schrijft in (`PENDING_PAYMENT`) en betaalt met `EXTERNAL`. Resultaat: `CONFIRMED`, de cursus is vol.
3. Student 2 (`student.second`): `POST /api/subscriptions` met `{"courseId": "b5d93fa2-cba5-4028-903c-c5c12cbc7590"}`.

Gratis cursus (eerder TC-53, intussen geschrapt), dezelfde fout:

1. Admin: cursus met `"price": 0, "capacityPolicy": "WAITLIST"` en `"maxSubscribers": 1`, gepubliceerd (cursus `f72e3b7e-8620-4d2d-a6b0-ccf62703599a`).
2. Student 1 schrijft in. Resultaat: meteen `CONFIRMED`, de cursus is vol.
3. Student 2: `POST /api/subscriptions` met `{"courseId": "f72e3b7e-8620-4d2d-a6b0-ccf62703599a"}`.

## Verwacht resultaat

`201 Created` met `"status": "WAITLISTED"`. Wanneer student 1 annuleert, schuift de oudste wachtende door: naar `PENDING_PAYMENT` bij een betalende cursus, naar `CONFIRMED` bij een gratis cursus. Volgens [US-04](../docs/opdracht-1/rubrics/user-stories-sut.md#us-04-post-apisubscriptions):

> If CONFIRMED count has reached maxSubscribers: HARD_CAP courses reject; WAITLIST courses set status WAITLISTED instead.

en [US-06](../docs/opdracht-1/rubrics/user-stories-sut.md#us-06-delete-apisubscriptionsid):

> Cancelling a CONFIRMED seat on a course with a waitlist promotes the single oldest WAITLISTED subscriber (by subscribedAt) - that subscriber moves to PENDING_PAYMENT if the course is paid, CONFIRMED if free.

## Werkelijk resultaat

`409 Conflict` voor student 2 (en in TC-19 ook voor student 3):

```json
{
  "timestamp": "2026-10-18T08:09:20.180397933Z",
  "status": 409,
  "error": "Conflict",
  "message": "Course has reached capacity"
}
```

Gevolg: er staat niemand op de wachtlijst. Wanneer student 1 annuleert (`204`), schuift er dus niemand door. `GET /api/subscriptions/me` van student 2 en 3 bevat geen inschrijving voor deze cursussen. Daardoor falen ook de vervolgstappen TC-19 stap 7, 9 en 10 (en stap 7 van de gratis variant). Die vervolgfouten komen allemaal uit deze ene bug voort.

Een WAITLIST-cursus gedraagt zich dus als een HARD_CAP-cursus. Bij HARD_CAP gebeurt net het omgekeerde, zie [BUG-003](BUG-003-hard-cap-cursus-zet-student-op-wachtlijst.md). Het lijkt erop dat de twee capaciteitsregels in de code verwisseld zijn.

## Impact

De wachtlijstfunctie werkt niet. Studenten kunnen zich niet op de wachtlijst zetten voor een volle cursus. Een plaats die vrijkomt door een annulering wordt niet automatisch aan een wachtende gegeven, dus de cursus blijft half leeg terwijl er wel interesse was.

## Bijlagen

- Screenshots uit de run van 18/10, nog met de oude nummering (TC-64 is nu TC-19; TC-65 was de gratis variant, die geschrapt is).
- TC-19 stap 3, de cursus is gepubliceerd als WAITLIST met `maxSubscribers: 1`: ![TC-19 stap 3](images/BUG-004-tc64-stap3-waitlist-gepubliceerd.png)
- TC-19 stap 6, `409` in plaats van `WAITLISTED` (betalende cursus): ![TC-19 stap 6](images/BUG-004-tc64-stap6-409-ipv-waitlisted.png)
- Gratis variant stap 5, `409` in plaats van `WAITLISTED` (gratis cursus): ![Gratis variant stap 5](images/BUG-004-tc65-stap5-409-ipv-waitlisted.png)
- Volledig rapport (lokaal): `reports/newman-report.html`
