# WEB-BUG-006: Een onbetaalde inschrijving (PENDING_PAYMENT) heeft geen Cancel-knop

| | |
|---|---|
| User story | S4: als student kan ik een inschrijving annuleren (US-06: elke status behalve CANCELLED kan geannuleerd worden) |
| Testcase | `CancelSubscriptionTest.cancelPendingPaymentSubscription` (tag `known-bug`); `CancelSubscriptionTest.pendingPaymentCanBeCancelledThroughApi` toont dat de API het wel toelaat |
| Ernst | Midden |
| Omgeving | Team 1, https://qacademya.duckdns.org |
| Browser | Chromium (Playwright) |
| Gevonden op | 9 nov 2026, eerste run van de web-suite |
| Gemeld door | Niek |
| Reproduceerbaar | Altijd, bij elke betaalde cursus waar de student nog niet betaald heeft |

## Stappen om te reproduceren

1. Log in als `student.fresh`.
2. Schrijf je in voor een gepubliceerde, betaalde cursus. De status wordt `PENDING_PAYMENT`.
3. Open **My subscriptions**.

## Verwacht resultaat

Naast **Pay with wallet** en **Pay with card** staat een **Cancel**-knop. Volgens US-06 kan elke inschrijving behalve een CANCELLED geannuleerd worden.

## Werkelijk resultaat

Bij `PENDING_PAYMENT` staan enkel de betaalknoppen. De **Cancel**-knop verschijnt alleen bij `CONFIRMED`. De student kan een onbetaalde inschrijving dus niet annuleren via de webinterface.

Via de API (`DELETE /api/subscriptions/{id}`) lukt het annuleren van dezelfde inschrijving wel. De fout zit dus in de frontend.

## Impact

Een student die van gedachten verandert, blijft vastzitten met een openstaande inschrijving die hij niet wil betalen. Bij een HARD_CAP-cursus telt die inschrijving niet mee voor de capaciteit, maar ze blijft wel in zijn overzicht staan.

## Bewijs

![Geen Cancel-knop bij PENDING_PAYMENT](images/WEB-BUG-006-geen-cancel-bij-pending-payment.png)

Bovenste kaart: `PENDING_PAYMENT` met enkel betaalknoppen. Daaronder: `CONFIRMED` met de knop **Cancel**.
