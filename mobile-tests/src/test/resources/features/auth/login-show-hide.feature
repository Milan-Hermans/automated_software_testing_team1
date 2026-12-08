@author-milan @M3
Feature: M3 - Mijn wachtwoord tijdelijk tonen
  De knop wisselt tussen Show password en Hide password; de ingetypte tekst blijft behouden.

  Scenario: Wachtwoord tonen en weer verbergen
    Given the app is freshly started
    When I type "Zichtbaar-123" in the password field
    Then the password does not read "Zichtbaar-123"
    And the password button says "Show password"
    When I toggle the password visibility
    Then the password field reads "Zichtbaar-123"
    And the password button says "Hide password"
    When I toggle the password visibility
    Then the password does not read "Zichtbaar-123"
    And the password button says "Show password"
    When I toggle the password visibility
    Then the password field reads "Zichtbaar-123"
