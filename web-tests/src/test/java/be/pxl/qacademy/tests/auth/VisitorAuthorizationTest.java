package be.pxl.qacademy.tests.auth;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Autorisatie voor een anonieme bezoeker: geen enkele privé-pagina en geen enkele beveiligde API is bereikbaar. */
@WebTest
@Author("Milan")
@Tag("story-A2")
class VisitorAuthorizationTest {

	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"/my-subscriptions", "/my-exam-results", "/my-attendance", "/my-certificates", "/my-courses",
			"/admin", "/admin/users", "/admin/courses", "/admin/locations"})
	@DisplayName("Een bezoeker krijgt geen enkele privé-pagina te zien (catalogus of loginformulier)")
	void privatePagesRedirectToCatalog(String path, Page page) {
		AccessAssertions.assertVisitorHasNoAccess(page, path);
	}

	@ParameterizedTest(name = "{0}")
	@ValueSource(strings = {"subscribers", "attendance", "exam-results"})
	@DisplayName("Een bezoeker krijgt de beheerpagina's van een cursus niet te zien (catalogus of loginformulier)")
	void coursePagesRedirectToCatalog(String section, Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("bezoeker " + section));

		AccessAssertions.assertVisitorHasNoAccess(page, "/courses/" + course.id() + "/" + section);
	}

	@Test
	@DisplayName("De API weigert een aanvraag zonder token met 401")
	void apiRejectsRequestWithoutToken(TestData data) {
		int status = data.api().call("GET", "/api/admin/courses", null, null).status();

		Assertions.assertEquals(401, status);
	}
}
