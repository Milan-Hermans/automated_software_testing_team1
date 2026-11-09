# WEB-BUG-001: Volle HARD_CAP-cursus zet de volgende student op een wachtlijst in plaats van hem te weigeren

| | |
|---|---|
| User story | S3: als student kan ik me niet inschrijven voor een volle cursus (HARD_CAP) |
| Testcase | `CapacityPolicyTest.fullHardCapCourseRejectsThirdStudent` (tag `known-bug`) |
| Ernst | Hoog |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 5 nov 2026, handmatig verkend met Playwright en daarna als test vastgelegd |
| Gemeld door | Milan |
| Reproduceerbaar | 2 van 2 pogingen |
| Gerelateerd | BUG-003 uit de API-tests (zelfde oorzaak, nu zichtbaar in de UI) |

## Stappen om te reproduceren

1. Maak als admin een gratis cursus met capaciteitsbeleid `HARD_CAP`, maximum 2 deelnemers, en publiceer ze.
2. Schrijf `student.fresh` en `student.second` in (beide worden meteen `CONFIRMED`).
3. Log in als `student.third`, open de detailpagina van de cursus en klik op **Subscribe**.

## Verwacht resultaat

De cursus is vol en heeft het beleid HARD_CAP: de inschrijving wordt geweigerd met een melding zoals "Course has reached capacity". De student komt niet op een wachtlijst; dat is enkel voor `WAITLIST`.

## Werkelijk resultaat

De pagina toont een succesmelding: **"Subscribed - status: WAITLISTED."** De derde student staat dus op een wachtlijst van een cursus die er geen heeft.

## Impact

Een HARD_CAP-cursus kan oneindig veel studenten aannemen en de maximumcapaciteit van een zaal is niet af te dwingen. Studenten denken dat ze een plaats in de wachtrij hebben die nooit doorschuift.

## Bewijs

![Derde student krijgt WAITLISTED op een volle HARD_CAP-cursus](images/WEB-BUG-001-hardcap-vol-waitlisted.png)
