@author-milan @M14
Feature: M14 - Een cursus openen via een link
  qacademy://course/<id> opent het detail van de cursus, ook zonder in te loggen (dan als gast).
  Een onbestaand id toont "Course not found" met Retry, en de app crasht niet.

  Scenario: Een link opent het detail van een cursus als gast
    Given a published free course exists
    When I open this course via its link
    Then the course detail of this course is shown
    And instead of Subscribe the detail offers "Log in to subscribe"

  Scenario: Een link met een onbestaand id toont "Course not found" met Retry
    When I open a course link with an unknown id
    Then the app shows "Course not found" with a Retry button
