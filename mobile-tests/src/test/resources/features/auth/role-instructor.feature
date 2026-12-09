@author-milan @M29
Feature: M29 - Een instructor blijft binnen zijn rol
  Een instructor ziet geen Catalog- en Progress-tab, enkel zijn eigen cursussen en zijn profiel.

  Scenario: Een instructor ziet geen Catalog- en Progress-tab
    Given I am logged in as instructor
    Then the visible tabs are "My courses, Profile"
