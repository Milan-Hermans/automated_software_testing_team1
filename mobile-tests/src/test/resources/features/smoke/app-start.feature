@author-niek @smoke
Feature: App starten
  Smoketest voor de opzet: de app installeert, start vanuit een bekende toestand
  en de test-id's zijn vindbaar.

  Scenario: Een vers gestarte app toont het loginscherm
    Given the app is freshly started
    Then the login screen shows the title "QAcademy"
    And the app version is shown

  Scenario: Gebaren werken: als gast scrollen in de catalogus
    Given I browse the catalog as a guest
    Then I can scroll the catalog down to the Load more button
