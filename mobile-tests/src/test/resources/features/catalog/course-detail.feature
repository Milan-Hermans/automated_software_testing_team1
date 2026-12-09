@author-niek @M11
Feature: M11 - Het detail van een cursus zien
  Titel, prijs, datums (in de tijdzone van het toestel), locatie, capaciteit/beleid,
  minimumleeftijd, beschrijving en genummerde modules.

  Scenario: Het detail toont alle gegevens van de cursus
    Given a published paid course for ages 16 and up exists
    And I browse the catalog as a guest
    When I search the catalog for this course
    And I open this course
    Then the detail shows the title, price "€100.00" and capacity "10 places - Hard cap"
    And the detail shows the start and end date in the time zone of the device
    And the detail shows the location, the description and minimum age 16
    And the modules are numbered in order

  @gesture-scroll
  Scenario: Scrollen tot een module die buiten beeld staat
    Given a published course with 12 modules exists
    And I browse the catalog as a guest
    When I search the catalog for this course
    And I open this course
    Then after scrolling down I see module 12 as "12. Module 12"
