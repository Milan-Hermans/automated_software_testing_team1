package be.pxl.qacademy.tests.catalog;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CatalogPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US C1: als bezoeker bekijk ik de gepubliceerde cursussen. */
@WebTest
@Author("Milan")
@Tag("story-C1")
class CatalogBrowseTest {

	@Test
	@DisplayName("Een gepubliceerde betaalde cursus staat in de catalogus met titel, prijs en capaciteitsbeleid")
	void publishedPaidCourseIsListed(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid());

		CatalogPage catalog = new CatalogPage(page).open().search(course.title());

		assertThat(catalog.cards()).hasCount(1);
		assertThat(catalog.card(course.title())).isVisible();
		assertThat(catalog.cardPrice(course.title())).containsText("€100.00");
		assertThat(catalog.card(course.title())).containsText("HARD_CAP");
	}

	@Test
	@DisplayName("Een gratis cursus toont 'Free' in plaats van een prijs")
	void freeCourseShowsFree(Page page, TestData data) {
		Course course = data.course(CourseFactory.free());

		CatalogPage catalog = new CatalogPage(page).open().search(course.title());

		assertThat(catalog.cardPrice(course.title())).hasText("Free");
	}

	@Test
	@DisplayName("Een cursus met WAITLIST toont dat beleid op de kaart")
	void waitlistPolicyIsShown(Page page, TestData data) {
		Course course = data.course(CourseFactory.waitlistAfter(5));

		CatalogPage catalog = new CatalogPage(page).open().search(course.title());

		assertThat(catalog.card(course.title())).containsText("WAITLIST");
	}

	@Test
	@DisplayName("Een DRAFT-cursus staat niet in de catalogus")
	void draftCourseIsNotListed(Page page, TestData data) {
		Course course = data.course(CourseFactory.draft());

		CatalogPage catalog = new CatalogPage(page).open().search(course.title());

		assertThat(catalog.emptyMessage()).isVisible();
		assertThat(catalog.cards()).hasCount(0);
	}

	@Test
	@DisplayName("Een geannuleerde cursus verdwijnt uit de catalogus")
	void cancelledCourseIsNotListed(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid());
		data.api().asAdmin("POST", "/api/admin/courses/" + course.id() + "/cancel", null);

		CatalogPage catalog = new CatalogPage(page).open().search(course.title());

		// Eerst wachten tot de zoekopdracht klaar is (de melding verschijnt), dan pas controleren dat de cursus ontbreekt:
		// een controle op "niet zichtbaar" alleen zou ook slagen terwijl de catalogus nog laadt.
		assertThat(catalog.emptyMessage()).isVisible();
		assertThat(catalog.card(course.title())).hasCount(0);
	}

	@Test
	@Tag("smoke")
	@DisplayName("Een bezoeker ziet de catalogus zonder in te loggen en zonder privé-menu's")
	void visitorSeesCatalogWithoutPrivateMenus(Page page) {
		CatalogPage catalog = new CatalogPage(page).open();

		assertThat(catalog.loginButton()).isVisible();
		assertThat(catalog.logoutButton()).hasCount(0);
		assertThat(catalog.navMySubscriptions()).hasCount(0);
		assertThat(catalog.navAdmin()).hasCount(0);
		assertThat(catalog.navMyCourses()).hasCount(0);
	}

	@Test
	@DisplayName("De demo-cursussen uit de database staan in de catalogus (enkel lezen)")
	void demoCoursesAreListed(Page page) {
		CatalogPage catalog = new CatalogPage(page).open();

		assertThat(catalog.card("API Test Automation")).containsText("€1,200.00");
		assertThat(catalog.card("End-to-End Testing with Playwright")).containsText("€980.00");
		assertThat(catalog.card("Foundations of Software Testing")).containsText("WAITLIST");
	}
}
