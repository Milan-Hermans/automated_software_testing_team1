package be.pxl.qacademy.tests.catalog;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CatalogPage;
import be.pxl.qacademy.pages.CourseDetailPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US C4: als bezoeker bekijk ik het detail van een cursus, inclusief modules. */
@WebTest
@Author("Milan")
@Tag("story-C4")
class CourseDetailTest {

	@Test
	@DisplayName("Het detail toont titel, status, prijs, capaciteitsbeleid en omschrijving")
	void detailShowsCourseData(Page page, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("detail").price(100).hardCap(7)
				.description("Omschrijving voor het detail"));

		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		assertThat(detail.title()).hasText(course.title());
		assertThat(detail.statusBadge()).hasText("PUBLISHED");
		assertThat(detail.price()).hasText("100 EUR");
		assertThat(detail.description()).hasText("Omschrijving voor het detail");
		assertThat(detail.detail("Capacity policy")).hasText("HARD_CAP (7 seats)");
	}

	@Test
	@DisplayName("De modules staan in de volgorde van hun sequenceIndex, niet alfabetisch")
	void modulesFollowSequenceOrder(Page page, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("modules").modules("Zeta start", "Alpha midden", "Mu einde"));

		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		assertThat(detail.modules()).hasCount(3);
		assertThat(detail.modules()).containsText(new String[] {"Zeta start", "Alpha midden", "Mu einde"});
	}

	@Test
	@DisplayName("Een cursus zonder modules toont een lege curriculumlijst")
	void courseWithoutModules(Page page, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("zonder modules").modules());

		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		assertThat(detail.title()).hasText(course.title());
		assertThat(detail.modules()).hasCount(0);
	}

	@Test
	@DisplayName("Vanuit de catalogus klik ik door naar het detail van die cursus")
	void clickingCardOpensDetail(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("doorklik"));

		CatalogPage catalog = new CatalogPage(page).open().search(course.title());
		catalog.openCourse(course.title());

		assertThat(page).hasURL(Pattern.compile(".*/courses/" + course.id()));
		assertThat(new CourseDetailPage(page).title()).hasText(course.title());
	}

	@Test
	@DisplayName("Een onbestaande cursus toont 'Course not found.'")
	void unknownCourseShowsNotFound(Page page) {
		CourseDetailPage detail = new CourseDetailPage(page).open("00000000-0000-0000-0000-00000000dead");

		assertThat(page.getByTestId("error-alert")).hasText("Course not found.");
		assertThat(detail.title()).hasCount(0);
	}

	@Test
	@DisplayName("Een bezoeker ziet geen Subscribe-knop")
	void visitorHasNoSubscribeButton(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("bezoeker"));

		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		assertThat(detail.title()).isVisible();
		assertThat(detail.subscribeButton()).hasCount(0);
	}

	@Test
	@LoginAs(Role.STUDENT_FRESH)
	@DisplayName("Een student ziet wel een Subscribe-knop")
	void studentSeesSubscribeButton(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("student"));

		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		assertThat(detail.subscribeButton()).isVisible();
	}
}
