@author-milan @M29
Feature: M29 - Een instructor blijft binnen zijn rol
  Een instructor ziet geen Catalog- en Progress-tab, enkel zijn eigen cursussen en zijn profiel. Op het detail van
  een cursus kan hij zich niet inschrijven. Dat hij geen gegevens van andermans cursus kan opvragen, testen we op
  API-niveau (TC-14, BUG-001 en BUG-002): de app biedt daar geen scherm voor.

  Scenario: Een instructor ziet geen Catalog- en Progress-tab
    Given I am logged in as instructor
    Then the visible tabs are "My courses, Profile"

  Scenario: Op een cursusdetail kan een instructor zich niet inschrijven
    Given a published free course exists
    And I am logged in as instructor
    When I open this course via its link
    Then the course detail of this course is shown
    And the detail says "Only students can subscribe to courses." without a Subscribe button
