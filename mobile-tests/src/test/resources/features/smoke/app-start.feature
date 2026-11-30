@smoke
Feature: App starten
  Rooktest voor de opzet: de app installeert, start vanuit een bekende toestand
  en de test-id's zijn vindbaar.

  Scenario: Een vers gestarte app toont het loginscherm
    Given the app is freshly started
    Then the login screen shows the title "QAcademy"
    And the app version is shown
