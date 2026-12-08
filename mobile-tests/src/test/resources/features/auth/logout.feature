@author-milan @M4
Feature: M4 - Uitloggen
  Profile > Log out brengt me op het loginscherm. Als ik daarna als iemand anders inlog,
  zie ik geen gegevens van de vorige gebruiker.

  Scenario: Na uitloggen ziet een andere student niets van de vorige
    Given a published free course exists
    And the second student has a subscription for this course
    And a new student account exists
    And I am logged in as second student
    When I open the My courses tab
    Then my subscriptions include this course
    When I open the Profile tab
    And I log out
    Then I am still on the login screen
    When I log in as the new student
    And I open the My courses tab
    Then my subscriptions are empty with "You have no subscriptions yet."
    When I open the Profile tab
    Then the profile shows the new student
