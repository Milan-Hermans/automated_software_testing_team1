# Rubrics - API Testing (PE 1)

_Bron: Google Sheet [Rubrics and Details PE Automated Software Testing](https://docs.google.com/spreadsheets/d/1wabGt8lVW0Q-ohVcPIkAHB0eQVL9ihDfg33ARVYdnkM/edit?usp=sharing), tab "API Testing". Overgenomen op 12 okt 2026._

## Testplan and Test Case Design (20%)

| Niveau | Criteria |
|---|---|
| **Uitstekend (20 - 18)** | Goed gedocumenteerd testplan met testcases. De cases dekken positieve, negatieve en randgevallen.<br>Het testplan is volledig. |
| **Goed (16 - 13)** | Het testplan is gedocumenteerd, maar mist enkele details. Het beschrijft minstens 10 testcases, waaronder 2 langere scenario's. |
| **Voldoende (~10)** | Het testplan is aanwezig, maar mist belangrijke details. Het beschrijft minstens 8 testcases, inclusief 2 langere scenario's. |
| **Onvoldoende (8 - 0)** | Het testplan is zeer gebrekkig of ontbreekt bijna volledig, met minder dan 8 testcases en geen langere scenario's. Deliverables ontbreken en/of richtlijnen zijn niet opgevolgd. |

## Test implementation (60%)

| Niveau | Criteria |
|---|---|
| **Uitstekend (20 - 18)** | Tests zijn herbruikbaar in verschillende omgevingen (door gebruik van omgevingsvariabelen).<br>De tests gebruiken relevante data.<br>De tests zijn geschreven volgens best practices en coding guidelines.<br>De tests zijn duidelijk georganiseerd in mappen.<br>Alle testcases beschreven in het testplan zijn geïmplementeerd. |
| **Goed (16 - 13)** | De tests zijn herbruikbaar in verschillende omgevingen, maar er zijn kleine problemen met het gebruik van omgevingsvariabelen.<br>De tests gebruiken over het algemeen relevante data, maar sommige testdata zijn niet optimaal.<br>De tests volgen over het algemeen best practices, maar sommige codeer-richtlijnen zijn niet volledig gevolgd.<br>De tests zijn georganiseerd, maar er is ruimte voor verbetering in de structuur van mappen/bestanden.<br>Minstens 8 testcases waaronder de 2 langere scenario's beschreven in het testplan zijn geïmplementeerd. |
| **Voldoende (~10)** | Tests zijn gedeeltelijk herbruikbaar in verschillende omgevingen, maar niet alle omgevingsvariabelen zijn consequent toegepast.<br>Er zijn onvolledigheden in de gebruikte testdata.<br>Best practices zijn niet consistent gevolgd en er zijn overtredingen tegen de coding guidelines.<br>De organisatie van tests in mappen/bestanden is aanwezig, maar vrij chaotisch en moeilijk te navigeren.<br>Een deel van de testcases beschreven in het testplan is geïmplementeerd, maar er missen enkele cases. |
| **Onvoldoende (8 - 0)** | Tests zijn niet herbruikbaar in verschillende omgevingen, en er wordt geen gebruik gemaakt van omgevingsvariabelen.<br>De tests gebruiken irrelevante of verkeerde testdata, waardoor de resultaten onbetrouwbaar zijn.<br>Best practices en coding guidelines zijn grotendeels genegeerd in de testimplementatie.<br>De organisatie van de tests is chaotisch, zonder duidelijke structuur van mappen/bestanden.<br>Minder dan de helft van de testcases in het testplan zijn geïmplementeerd. |

## Test execution and Reporting (20%)

| Niveau | Criteria |
|---|---|
| **Uitstekend (20 - 18)** | De tests kunnen vanuit de github actions via CLI worden uitgevoerd.<br>Alle tests worden succesvol uitgevoerd of falen vanwege een bug in het SUT.<br>Er is een duidelijk testrapport beschikbaar na het uitvoeren van de testen.<br>Voor alle falende tests is er een bugrapport dat de details van de test, de verwachte resultaten en de daadwerkelijke resultaten vermeldt. |
| **Goed (16 - 13)** | De tests kunnen vanuit github actions via CLI (newman) worden uitgevoerd.<br>Er is een testrapport beschikbaar na het uitvoeren van de testen.<br>De tests worden succesvol uitgevoerd of falen vanwege bugs, maar niet alle falende tests hebben een bugrapport met alle vereiste details. |
| **Voldoende (~10)** | De testen kunnen vanuit github actions worden uitgevoerd.<br>Een minimaal testrapport is beschikbaar.<br>De tests worden succesvol uitgevoerd of falen vanwege bugs, maar bugrapport ontbreekt grotendeels. |
| **Onvoldoende (8 - 0)** | De testen falen omwille van fouten in de testcode. De testen worden niet uitgevoerd vanuit github actions.<br>Testrapport ontbreekt. |
