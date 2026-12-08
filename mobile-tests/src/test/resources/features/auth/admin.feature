@author-milan @M6
Feature: M6 - Een admin krijgt een duidelijke melding
  Een admin die inlogt ziet dat admins de webapplicatie gebruiken, en kan uitloggen.

  Scenario: Admin ziet de melding en kan uitloggen
    Given I am logged in as admin
    Then I am told that admins use the web application
    And no menu is shown
    When I log out from the admin notice
    Then I am still on the login screen
