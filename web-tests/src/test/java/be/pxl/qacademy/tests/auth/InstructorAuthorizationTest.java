package be.pxl.qacademy.tests.auth;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CatalogPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US A3: als instructor zie ik geen admin-functionaliteit. */
@WebTest
@Author("Milan")
@Tag("story-A3")
@LoginAs(Role.INSTRUCTOR)
class InstructorAuthorizationTest {

	@Test
	@DisplayName("Het menu van een instructor bevat My courses maar geen Admin of Users")
	void menuHasNoAdminLinks(Page page) {
		CatalogPage catalog = new CatalogPage(page);

		assertThat(catalog.navMyCourses()).isVisible();
		assertThat(catalog.navAdmin()).hasCount(0);
		assertThat(catalog.navAdminUsers()).hasCount(0);
		assertThat(catalog.navMySubscriptions()).hasCount(0);
	}

	@Tag("known-bug") // WEB-BUG-007: na de redirect blijft de pagina leeg i.p.v. de catalogus te tonen
	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"/admin", "/admin/users", "/admin/courses", "/admin/locations"})
	@DisplayName("Admin-pagina's zijn voor een instructor niet bereikbaar via de URL")
	void adminPagesRedirectToCatalog(String path, Page page) {
		AccessAssertions.assertRedirectedToCatalog(page, path);
	}

	@Tag("known-bug") // WEB-BUG-007: na de redirect blijft de pagina leeg i.p.v. de catalogus te tonen
	@Test
	@DisplayName("Het bewerkscherm van de eigen cursus is voor een instructor niet bereikbaar")
	void courseEditorRedirectsToCatalog(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("instructor editor"));

		AccessAssertions.assertRedirectedToCatalog(page, "/admin/courses/" + course.id() + "/edit");
	}

	@Tag("known-bug") // WEB-BUG-007: na de redirect blijft de pagina leeg i.p.v. de catalogus te tonen
	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"/my-subscriptions", "/my-exam-results", "/my-attendance", "/my-certificates"})
	@DisplayName("Studentpagina's zijn voor een instructor niet bereikbaar via de URL")
	void studentPagesRedirectToCatalog(String path, Page page) {
		AccessAssertions.assertRedirectedToCatalog(page, path);
	}

	// Stabiel: enkel de weigering zelf (niet op de pagina, pagina niet getoond), los van WEB-BUG-007.
	@ParameterizedTest(name = "{0}")
	@CsvSource({"/admin, admin-home-page", "/admin/users, admin-users-page", "/admin/courses, admin-courses-page",
			"/admin/locations, admin-locations-page"})
	@DisplayName("Admin-pagina's: een instructor krijgt via de URL geen toegang")
	void adminPagesDenyAccess(String path, String pageTestId, Page page) {
		AccessAssertions.assertAccessDenied(page, path, pageTestId);
	}

	@Test
	@DisplayName("Het bewerkscherm van de eigen cursus: een instructor krijgt via de URL geen toegang")
	void courseEditorDeniesAccess(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("instructor geen toegang editor"));

		AccessAssertions.assertAccessDenied(page, "/admin/courses/" + course.id() + "/edit", "admin-course-edit-page");
	}

	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"/my-subscriptions", "/my-exam-results", "/my-attendance", "/my-certificates"})
	@DisplayName("Studentpagina's: een instructor krijgt via de URL geen toegang")
	void studentPagesDenyAccess(String path, Page page) {
		AccessAssertions.assertAccessDenied(page, path, "");
	}

	@Test
	@DisplayName("De API weigert een instructor op admin-endpoints met 403")
	void apiRejectsInstructorOnAdminEndpoints(TestData data) {
		int users = data.api().asUser(Role.INSTRUCTOR, "GET", "/api/admin/users", null).status();
		int courses = data.api().asUser(Role.INSTRUCTOR, "GET", "/api/admin/courses", null).status();

		Assertions.assertEquals(403, users, "Instructor mag Admin > Users niet lezen");
		Assertions.assertEquals(403, courses, "Instructor mag de adminlijst met cursussen niet lezen");
	}
}
