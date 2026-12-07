@author-niek @M8
Feature: M8 - Door de catalogus bladeren
  5 cursussen per pagina, het totaal staat bovenaan ("N courses"). Load more laadt de volgende
  pagina zonder dubbels; op de laatste pagina staat "End of list".

  Scenario: Alle pagina's laden toont elke cursus precies één keer
    # Eigen cursussen + zoeken op hun reeks: andere tests en pipelines verschuiven de paginering dan niet.
    Given 7 published courses of one series exist
    And I browse the catalog as a guest
    When I search the catalog for this series
    Then the first page shows 5 courses
    When I load all pages
    Then I have seen every course exactly once
    And the list ends with "End of list"
