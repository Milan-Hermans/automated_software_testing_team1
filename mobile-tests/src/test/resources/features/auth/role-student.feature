@author-milan @M24
Feature: M24 - Geen instructor- of admin-functies als student
  Een student ziet enkel de tabs Catalog, My courses, Progress en Profile.

  Scenario: Een student ziet enkel de studenten-tabs
    Given I am logged in as student
    Then the visible tabs are "Catalog, My courses, Progress, Profile"
