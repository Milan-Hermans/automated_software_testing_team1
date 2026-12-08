@author-milan @M2
Feature: M2 - Duidelijke fout bij ongeldige gegevens
  Verkeerd wachtwoord: "Invalid username or password" en je blijft op het loginscherm.
  Lege velden: "Enter your username and password"; er wordt niets naar de server gestuurd.

  Scenario: Een verkeerd wachtwoord wordt geweigerd
    Given the app is freshly started
    When I log in as "student.fresh" with a wrong password
    Then the login error is "Invalid username or password"
    And I am still on the login screen

  # Offline: een verzoek naar de server zou "No connection" tonen in plaats van de veldmelding.
  Scenario: Lege velden worden in de app zelf afgekeurd
    Given the app is freshly started
    When the device loses its connection
    And I submit the login form without credentials
    Then the login error is "Enter your username and password"
    And I am still on the login screen
