@author-niek @e2e @M15 @M27 @M21
Feature: End-to-end - van inschrijving tot aanwezigheid
  Over twee rollen en drie stories heen: een student schrijft zich in voor een gratis cursus (M15),
  de instructor van die cursus registreert de aanwezigheid (M27), en de student ziet die
  aanwezigheid in Progress (M21). Alles via de app, tegen de echte backend.

  Scenario: Student schrijft in, instructor registreert aanwezigheid, student ziet "Present"
    Given a new instructor teaches a published free course and a new student exists
    When I log in as the new student of this course
    And I search the catalog for this course
    And I open this course
    And I subscribe to this course
    Then the app confirms "You are subscribed." with status "Confirmed"
    When I go back to the main screen
    And I open the Profile tab
    And I log out
    And I log in as the new instructor
    And I mark the new student as present in the attendance of this course
    # De story schrijft "N student(s)"; voor 1 student toont de app correct het enkelvoud.
    Then the app says "Attendance saved for 1 student."
    When I go back to the main screen
    And I open the Profile tab
    And I log out
    And I log in as the new student of this course
    Then Progress shows my attendance for this course as "Present"
