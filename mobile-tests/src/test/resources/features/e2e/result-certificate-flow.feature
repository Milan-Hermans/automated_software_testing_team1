@author-milan @e2e @M28 @M21 @M22
Feature: End-to-end - van examenresultaat tot certificaat
  Het vervolg op attendance-flow.feature: de instructor registreert het examenresultaat in de app (M28), met de
  controles op de score; de student ziet zijn resultaat in Progress (M21) en downloadt zijn certificaat als PDF (M22).
  Inschrijving en aanwezigheid zijn setup via de API.

  Scenario: Instructor registreert een geslaagd resultaat, student ziet het en downloadt zijn certificaat
    Given a new instructor teaches a published free course with a new student who was present
    When I log in as the instructor of this course
    And I open the results of this course
    And I save a result with score "" that is passed
    Then the result form says "Enter a score."
    When I save a result with score "101" that is passed
    Then the result form says "Score must be between 0 and 100."
    When I save a result with score "85" that is passed
    Then the result form says "Result saved."
    When I go back to the main screen
    And I open the Profile tab
    And I log out
    And I log in as the student of this course
    Then Progress shows my result for this course as 85 and "Passed"
    And Progress shows a certificate for this course with score 85, its modules and its instructor
    And downloading the certificate saves a PDF

  Scenario: Zonder geslaagd examen is er geen certificaat
    Given a new instructor teaches a published free course with a new student who was present
    And the instructor recorded a score of 40 that is not passed
    When I log in as the student of this course
    Then Progress shows my result for this course as 40 and "Not passed"
    And Progress shows no certificate for this course
