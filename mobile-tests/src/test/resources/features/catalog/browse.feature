@author-niek @M8
Feature: M8 - Door de catalogus bladeren
  5 cursussen per pagina, het totaal staat bovenaan. Load more laadt de volgende pagina
  zonder dubbels; op de laatste pagina staat "End of list".

  Scenario: Alle pagina's laden toont elke cursus precies één keer
    Given I browse the catalog as a guest
    Then the first page shows 5 courses
    When I load all pages
    Then I have seen every course exactly once
    And the list ends with "End of list"
