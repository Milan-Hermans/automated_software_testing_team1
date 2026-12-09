@author-niek @M13 @network
Feature: M13 - Begrijpen dat ik offline ben
  Zonder verbinding verschijnt "You are offline". Een actie die de server nodig heeft toont
  "No connection. Check your network and try again." en verandert niets. Een scherm dat niets
  kan tonen, biedt Retry. Na het herstellen van de verbinding verdwijnt de balk en lukt opnieuw proberen.
  De Hooks zetten het netwerk na elk scenario altijd terug aan, ook als het faalt.

  Scenario: Zonder verbinding toont de catalogus een foutmelding, Retry na herstel laadt de gegevens
    Given a published free course exists
    And the device loses its connection
    When I browse the catalog as a guest
    Then the banner "You are offline" is shown
    And the catalog shows the error "No connection. Check your network and try again."
    When the connection is restored
    Then the offline banner disappears
    When I tap Retry
    Then the catalog shows courses again
    When I search the catalog for this course
    Then the catalog shows only this course

  # MOB-BUG-001 (bug-reports/): Retry onderaan de lijst herhaalt de zoekopdracht niet.
  @known-bug
  Scenario: Zoeken zonder verbinding in een geladen lijst, Retry na herstel toont het zoekresultaat
    Given a published free course exists
    And I browse the catalog as a guest
    When the device loses its connection
    Then the banner "You are offline" is shown
    When I search the catalog for this course
    Then the catalog shows the error "No connection. Check your network and try again."
    When the connection is restored
    Then the offline banner disappears
    When I tap Retry
    Then the catalog shows only this course
