@author-milan @M1
Feature: M1 - Inloggen met mijn QAcademy-account
  Geldige gegevens: een student komt op Catalog, een instructor op My courses.
  Titel in de balk en menu passen bij de rol.

  Scenario Outline: Een <role> komt na het inloggen op het juiste startscherm
    Given I am logged in as <role>
    Then the top bar title is "<title>"
    And the menu shows exactly "<tabs>"

    Examples:
      | role       | title      | tabs                                   |
      | student    | Catalog    | Catalog, My courses, Progress, Profile |
      | instructor | My courses | My courses, Profile                    |
