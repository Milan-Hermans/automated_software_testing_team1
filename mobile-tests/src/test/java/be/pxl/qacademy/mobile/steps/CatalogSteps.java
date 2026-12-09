package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.CourseFactory;
import be.pxl.qacademy.mobile.factories.RunId;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.screens.CatalogScreen.Paging;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.screens.TopBar;
import be.pxl.qacademy.mobile.support.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Catalogus: gast (M5), bladeren (M8), zoeken (M9), offline (M13). Auteur: Niek. */
public class CatalogSteps {

	private static final int PAGE_SIZE = 5;

	private final TestData testData;
	private final CatalogScreen catalog = new CatalogScreen();
	private final CourseDetailScreen detail = new CourseDetailScreen();
	private final TopBar topBar = new TopBar();
	private int totalBeforePaging;
	private Paging paging;
	private String series;
	private int seriesSize;

	public CatalogSteps(TestData testData) {
		this.testData = testData;
	}

	// ---- zoeken ----

	@When("I search the catalog for this course")
	public void iSearchTheCatalogForThisCourse() {
		catalog.waitUntilShown().search(testData.lastCourse().title());
	}

	@When("I search the catalog for this course using the keyboard")
	public void iSearchTheCatalogForThisCourseUsingTheKeyboard() {
		catalog.waitUntilShown().searchWithKeyboard(testData.lastCourse().title());
	}

	@When("I search the catalog for {string}")
	public void iSearchTheCatalogFor(String text) {
		catalog.waitUntilShown().search(text);
	}

	@Then("the catalog shows only this course")
	public void theCatalogShowsOnlyThisCourse() {
		catalog.waitForCourse(testData.lastCourse().slug());
		assertEquals(1, catalog.totalCount());
		assertEquals(List.of(testData.lastCourse().title()), catalog.visibleTitles());
	}

	@Then("the catalog says {string}")
	public void theCatalogSays(String message) {
		assertEquals(message, catalog.emptyMessage());
	}

	@When("I open this course")
	public void iOpenThisCourse() {
		catalog.openCourse(testData.lastCourse().slug());
		detail.waitUntilShown();
	}

	// ---- gast (M5) ----

	@Then("the title bar shows {string} with a Log in button")
	public void theTitleBarShowsWithALogInButton(String title) {
		assertEquals(title, topBar.title());
		assertTrue(topBar.hasLoginButton());
	}

	@Then("I see {string} instead of a Subscribe button")
	public void iSeeInsteadOfASubscribeButton(String text) {
		assertTrue(detail.showsLoginToSubscribe(), "Knop '" + text + "' ontbreekt");
		assertFalse(detail.hasSubscribeButton(), "Een gast mag geen Subscribe-knop zien");
	}

	@Then("the title bar still shows a Log in button")
	public void theTitleBarStillShowsALogInButton() {
		assertTrue(topBar.hasLoginButton());
	}

	// ---- bladeren (M8) ----

	/**
	 * Eigen cursussen met een gemeenschappelijk, uniek label. Zoeken op dat label geeft een lijst die enkel deze cursussen
	 * bevat, zodat cursussen van andere tests of pipelines de paginering niet kunnen verschuiven.
	 */
	@Given("{int} published courses of one series exist")
	public void publishedCoursesOfOneSeriesExist(int count) {
		series = "reeks " + RunId.next().replace("-", "");
		seriesSize = count;
		for (int i = 0; i < count; i++) {
			testData.course(CourseFactory.free().label(series));
		}
	}

	@When("I search the catalog for this series")
	public void iSearchTheCatalogForThisSeries() {
		catalog.waitUntilShown().search(series);
	}

	@Then("the first page shows {int} courses")
	public void theFirstPageShowsCourses(int expected) {
		totalBeforePaging = catalog.totalCount();
		Set<String> firstPage = catalog.firstPageTitles();
		assertEquals(Math.min(expected, totalBeforePaging), firstPage.size(), "Titels op pagina 1: " + firstPage);
	}

	@When("I load all pages")
	public void iLoadAllPages() {
		paging = catalog.loadAllPages();
	}


	@Then("I have seen every course exactly once")
	public void iHaveSeenEveryCourseExactlyOnce() {
		assertFalse(paging.duplicateOnScreen(), "Dezelfde cursus stond twee keer in de lijst");
		if (series != null) {
			assertEquals(seriesSize, totalBeforePaging, "Teller bovenaan na zoeken op de reeks");
		}
		assertEquals(totalBeforePaging, paging.titles().size(), "Aantal verschillende cursussen vs. teller bovenaan; gezien: " + paging.titles());
		assertTrue(totalBeforePaging > PAGE_SIZE, "De test vraagt meer dan 1 pagina; de lijst heeft er " + totalBeforePaging);
	}

	@Then("the list ends with {string}")
	public void theListEndsWith(String text) {
		assertEquals(text, catalog.endOfListText());
	}

	// ---- offline (M13) ----

	@Then("the banner {string} is shown")
	public void theBannerIsShown(String text) {
		assertEquals(text, topBar.offlineBanner());
	}

	@Then("the catalog shows the error {string}")
	public void theCatalogShowsTheError(String message) {
		assertEquals(message, catalog.errorMessage());
	}

	@Then("the offline banner disappears")
	public void theOfflineBannerDisappears() {
		topBar.waitUntilOfflineBannerGone();
	}

	@Then("the catalog shows courses again")
	public void theCatalogShowsCoursesAgain() {
		assertTrue(catalog.totalCount() > 0, "De catalogus is leeg na Retry");
	}

	@When("I tap Retry")
	public void iTapRetry() {
		catalog.retry();
	}
}
