package be.pxl.qacademy.tests.catalog;

import be.pxl.qacademy.api.QAcademyApi;
import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.RunId;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CatalogPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * US C2: als bezoeker filter ik de catalogus op zoekterm, prijs, gratis, leeftijd en "upcoming", ook gecombineerd,
 * zonder resultaat en met ongeldige grenswaarden.
 * <p>
 * De vijf cursussen worden eenmalig voor de klasse aangemaakt en door geen enkele test gewijzigd; alle tests beperken
 * hun resultaten tot die cursussen via een unieke zoekterm in de omschrijving.
 */
@WebTest
@Author("Milan")
@Tag("story-C2")
class CatalogFilterTest {

	private static final TestData DATA = new TestData(new QAcademyApi());
	private static String token;
	private static Course cheap;
	private static Course mid;
	private static Course free;
	private static Course expensive;
	private static Course past;

	@BeforeAll
	static void createCourses() {
		token = "filter" + RunId.next();
		cheap = DATA.course(base("goedkoop").price(10).minAge(0));
		mid = DATA.course(base("midden").price(50).minAge(12));
		free = DATA.course(base("gratis").free().minAge(18));
		expensive = DATA.course(base("duur").price(200).minAge(0));
		past = DATA.course(base("verleden").price(30).minAge(0).startsInDays(-30));
	}

	@AfterAll
	static void deleteCourses() {
		DATA.cleanUp();
	}

	private static CourseBuilder base(String label) {
		return CourseBuilder.aCourse().label(label).modules().description("Filtertest " + token);
	}

	private static void showsExactly(CatalogPage catalog, Course... expected) {
		assertThat(catalog.cards()).hasCount(expected.length);
		for (Course course : expected) {
			assertThat(catalog.card(course.title())).isVisible();
		}
	}

	private static void hides(CatalogPage catalog, Course... hidden) {
		for (Course course : hidden) {
			assertThat(catalog.card(course.title())).hasCount(0);
		}
	}

	@Test
	@DisplayName("Zoeken op een term uit de omschrijving vindt precies de eigen cursussen")
	void searchTermFindsOnlyMatchingCourses(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, null, null, null);

		showsExactly(catalog, cheap, mid, free, expensive, past);
	}

	@Test
	@DisplayName("Zoeken op een term die nergens voorkomt geeft de melding 'geen cursussen'")
	void searchWithoutMatchShowsEmptyMessage(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter("zzz-" + token, null, null, null);

		assertThat(catalog.emptyMessage()).isVisible();
		assertThat(catalog.cards()).hasCount(0);
	}

	@Test
	@DisplayName("Minimumprijs 50 is inclusief: 50 en 200 blijven, 10 en 30 verdwijnen")
	void minPriceIsInclusive(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, "50", null, null);

		showsExactly(catalog, mid, expensive);
		hides(catalog, cheap, past);
	}

	@Test
	@DisplayName("Maximumprijs 50 is inclusief: 10, 30 en 50 blijven, 200 verdwijnt")
	void maxPriceIsInclusive(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, null, "50", null);

		assertThat(catalog.card(cheap.title())).isVisible();
		assertThat(catalog.card(past.title())).isVisible();
		assertThat(catalog.card(mid.title())).isVisible();
		hides(catalog, expensive);
	}

	@Test
	@DisplayName("Prijsbereik 20 tot 100 toont enkel de cursussen van 30 en 50")
	void priceRange(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, "20", "100", null);

		showsExactly(catalog, mid, past);
	}

	@Test
	@DisplayName("'Free only' toont enkel de gratis cursus")
	void freeOnly(Page page) {
		CatalogPage catalog = new CatalogPage(page).open();
		catalog.searchInput().fill(token);
		catalog.freeCheckbox().check();
		catalog.applyButton().click();

		showsExactly(catalog, free);
	}

	@Test
	@DisplayName("Leeftijd 15 toont cursussen zonder of met minimumleeftijd tot 15, niet die vanaf 18")
	void ageFilter(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, null, null, "15");

		showsExactly(catalog, cheap, mid, expensive, past);
		hides(catalog, free);
	}

	@Test
	@DisplayName("Leeftijd 12 is inclusief voor een cursus vanaf 12, leeftijd 11 niet")
	void ageBoundary(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, null, null, "12");
		assertThat(catalog.card(mid.title())).isVisible();

		catalog.filter(token, null, null, "11");
		assertThat(catalog.card(mid.title())).hasCount(0);
	}

	@Test
	@DisplayName("Grenswaarden 0 en 120 voor leeftijd zijn geldig en geven geen foutmelding")
	void ageLimitsAreAccepted(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, null, null, "0");
		showsExactly(catalog, cheap, expensive, past);
		assertThat(catalog.errorAlert()).hasCount(0);

		catalog.filter(token, null, null, "120");
		showsExactly(catalog, cheap, mid, free, expensive, past);
		assertThat(catalog.errorAlert()).hasCount(0);
	}

	@Test
	@DisplayName("'Upcoming only' verbergt een cursus die al gestart is")
	void upcomingOnly(Page page) {
		CatalogPage catalog = new CatalogPage(page).open();
		catalog.searchInput().fill(token);
		catalog.upcomingCheckbox().check();
		catalog.applyButton().click();

		showsExactly(catalog, cheap, mid, free, expensive);
		hides(catalog, past);
	}

	@Test
	@DisplayName("Gecombineerde filters (zoekterm, prijs, leeftijd) werken met AND")
	void combinedFilters(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, "20", "100", "15");
		showsExactly(catalog, mid, past);

		catalog.upcomingCheckbox().check();
		catalog.applyButton().click();
		showsExactly(catalog, mid);
	}

	@Test
	@DisplayName("Gecombineerde filters zonder resultaat tonen de melding 'geen cursussen'")
	void combinedFiltersWithoutResult(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, "1000", null, "15");

		assertThat(catalog.emptyMessage()).isVisible();
		assertThat(catalog.cards()).hasCount(0);
	}

	@ParameterizedTest(name = "{0}")
	@CsvSource(value = {
			"minimum boven maximum,100,50,",
			"negatieve minimumprijs,-1,,",
			"negatieve maximumprijs,,-1,",
			"leeftijd boven 120,,,121",
			"negatieve leeftijd,,,-1"})
	@DisplayName("Ongeldige grenswaarden geven een foutmelding en geen cursussen")
	void invalidBoundsShowError(String name, String min, String max, String age, Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, min, max, age);

		assertThat(catalog.errorAlert()).isVisible();
		assertThat(catalog.cards()).hasCount(0);
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG: de foutmelding bij een ongeldige filter beweert dat de backend niet draait")
	void invalidFilterMessageDoesNotBlameBackend(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter(token, "100", "50", null);

		assertThat(catalog.errorAlert()).isVisible();
		assertThat(catalog.errorAlert()).not().containsText("backend");
	}

	@Test
	@DisplayName("'Clear' wist de filters en toont de volledige catalogus opnieuw")
	void clearResetsFilters(Page page) {
		CatalogPage catalog = new CatalogPage(page).open().filter("zzz-" + token, "1000", null, null);
		assertThat(catalog.emptyMessage()).isVisible();

		catalog.clearButton().click();

		assertThat(catalog.searchInput()).hasValue("");
		assertThat(catalog.minPriceInput()).hasValue("");
		assertThat(catalog.emptyMessage()).hasCount(0);
		assertThat(catalog.cards().first()).isVisible();
	}
}
