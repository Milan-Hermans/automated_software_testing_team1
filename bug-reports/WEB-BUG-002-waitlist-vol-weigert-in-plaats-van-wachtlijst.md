# WEB-BUG-002: Volle WAITLIST-cursus weigert de student in plaats van hem op de wachtlijst te zetten

| | |
|---|---|
| User story | S3 (wachtlijst bij WAITLIST) en S4 (vrijgekomen plaats gaat naar de wachtlijst) |
| Testcase | `CapacityPolicyTest.fullWaitlistCourseQueuesNextStudent` en `CancelSubscriptionTest.cancellingConfirmedSeatPromotesOldestWaitlisted` (tag `known-bug`) |
| Ernst | Hoog |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 5 nov 2026, handmatig verkend met Playwright en daarna als test vastgelegd |
| Gemeld door | Milan |
| Reproduceerbaar | 3 van 3 pogingen |
| Gerelateerd | BUG-004 uit de API-tests |

## Stappen om te reproduceren

1. Maak als admin een gratis cursus met capaciteitsbeleid `WAITLIST`, maximum 1 deelnemer, en publiceer ze.
2. Schrijf `student.fresh` in (status `CONFIRMED`, de cursus is nu vol).
3. Log in als `student.third`, open de detailpagina van de cursus en klik op **Subscribe**.

## Verwacht resultaat

De student komt op de wachtlijst: "Subscribed - status: WAITLISTED." Annuleert `student.fresh` later, dan wordt de oudste wachtende student automatisch `CONFIRMED` (gratis cursus) of `PENDING_PAYMENT` (betaalde cursus).

## Werkelijk resultaat

De inschrijving wordt geweigerd met de melding **"Course has reached capacity"** (HTTP 409). Er is geen enkele manier om op de wachtlijst te komen, dus het doorschuiven van een vrijgekomen plaats (S4) kan niet getest of gebruikt worden.

## Impact

Het hele wachtlijstmechanisme van WAITLIST-cursussen werkt niet. Studenten verliezen hun plek en de organisator vult geannuleerde plaatsen niet meer vanzelf.

## Bewijs

![Foutmelding bij een volle WAITLIST-cursus](images/WEB-BUG-002-waitlist-vol-capaciteitsfout.png)

Deze bug is de spiegel van WEB-BUG-001: het lijkt alsof de twee capaciteitsbeleiden in de back-end omgewisseld zijn.
