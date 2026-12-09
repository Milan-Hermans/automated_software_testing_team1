@author-niek @M19 @gesture-pull-to-refresh
Feature: M19 - Mijn inschrijvingen zien
  Lijst met titel, status, prijs en datum; slepen naar beneden (pull-to-refresh) herlaadt.

  Scenario: Pull-to-refresh toont een inschrijving die buiten de app werd gemaakt
    Given I am logged in as student
    And I open the My courses tab
    And a published free course exists
    And the student is subscribed to this course
    Then this course is not in my list yet
    When I pull down to refresh my courses
    Then this course is in my list with status "Confirmed"
