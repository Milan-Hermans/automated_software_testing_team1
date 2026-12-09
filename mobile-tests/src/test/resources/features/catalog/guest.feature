@author-niek @M5
Feature: M5 - Catalogus bekijken als gast
  Als gast wil ik de catalogus bekijken zonder account.

  Scenario: Een gast ziet catalogus en detail, maar kan niet inschrijven
    Given a published free course exists
    And I browse the catalog as a guest
    Then the title bar shows "Catalog (guest)" with a Log in button
    When I search the catalog for this course
    And I open this course
    Then I see "Log in to subscribe" instead of a Subscribe button
    And the title bar still shows a Log in button
