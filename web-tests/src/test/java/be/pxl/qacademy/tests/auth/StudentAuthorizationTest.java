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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US A2: als student zie ik geen admin- of instructor-functionaliteit; open ik die URL's rechtstreeks, dan krijg ik geen toegang. */
@WebTest
@Author("Milan")
@Tag("story-A2")
@LoginAs(Role.STUDENT_FRESH)
class StudentAuthorizationTest {

	@Test
	@DisplayName("Het menu van een student bevat geen Admin, Users of My courses")
	void menuHasNoAdminOrInstructorLinks(Page page) {
		CatalogPage catalog = new CatalogPage(page);

		assertThat(catalog.navMySubscriptions()).isVisible();
		assertThat(catalog.navAdmin()).hasCount(0);
		assertThat(catalog.navAdminUsers()).hasCount(0);
		assertThat(catalog.navMyCourses()).hasCount(0);
	}

	@Tag("known-bug") // WEB-BUG-007: na de redirect blijft de pagina leeg i.p.v. de catalogus te tonen
	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"/admin", "/admin/users", "/admin/courses", "/admin/locations", "/my-courses"})
	@DisplayName("Admin- en instructor-pagina's zijn voor een student niet bereikbaar via de URL")
	void adminAndInstructorPagesRedirectToCatalog(String path, Page page) {
		AccessAssertions.assertRedirectedToCatalog(page, path);
	}

	@Tag("known-bug") // WEB-BUG-007: na de redirect blijft de pagina leeg i.p.v. de catalogus te tonen
	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"subscribers", "attendance", "exam-results"})
	@DisplayName("Beheerpagina's van een cursus zijn voor een student niet bereikbaar via de URL")
	void coursePagesRedirectToCatalog(String section, Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("student " + section));

		AccessAssertions.assertRedirectedToCatalog(page, "/courses/" + course.id() + "/" + section);
	}

	@Tag("known-bug") // WEB-BUG-007: na de redirect blijft de pagina leeg i.p.v. de catalogus te tonen
	@Test
	@DisplayName("Het bewerkscherm van een cursus is voor een student niet bereikbaar via de URL")
	void courseEditorRedirectsToCatalog(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("student editor"));

		AccessAssertions.assertRedirectedToCatalog(page, "/admin/courses/" + course.id() + "/edit");
	}

	@Test
	@DisplayName("De API weigert een student op admin-endpoints met 403")
	void apiRejectsStudentOnAdminEndpoints(TestData data) {
		int status = data.api().asUser(Role.STUDENT_FRESH, "GET", "/api/admin/users", null).status();

		org.junit.jupiter.api.Assertions.assertEquals(403, status, "Student mag Admin > Users niet lezen");
	}
}
