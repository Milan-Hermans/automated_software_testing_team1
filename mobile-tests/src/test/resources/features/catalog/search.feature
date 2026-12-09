@author-niek @M9
Feature: M9 - Zoeken in de catalogus
  Zoeken (toets of knop) toont enkel overeenkomende cursussen.

  Background:
    Given a published free course exists
    And I browse the catalog as a guest

  Scenario: Zoeken met de knop vindt enkel de gezochte cursus
    When I search the catalog for this course
    Then the catalog shows only this course

  Scenario: Zoeken met de zoektoets van het toetsenbord
    When I search the catalog for this course using the keyboard
    Then the catalog shows only this course

  Scenario: Geen resultaat
    When I search the catalog for "zz-bestaat-niet-qq"
    Then the catalog says "No courses match your search."
