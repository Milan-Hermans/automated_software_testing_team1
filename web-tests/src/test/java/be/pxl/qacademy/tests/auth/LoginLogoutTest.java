package be.pxl.qacademy.tests.auth;

import be.pxl.qacademy.api.QAcademyApi.User;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.factories.RunId;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CatalogPage;
import be.pxl.qacademy.pages.LoginPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** US A1: als gebruiker log ik in en uit via Keycloak, met geldige én ongeldige credentials. */
@WebTest
@Author("Milan")
@Tag("story-A1")
class LoginLogoutTest {

	@ParameterizedTest(name = "{0}")
	@EnumSource(value = Role.class, names = {"ADMIN", "INSTRUCTOR", "STUDENT_FRESH"})
	@Tag("smoke")
	@DisplayName("Inloggen met geldige gegevens toont de gebruikersnaam en het menu van die rol")
	void validLoginShowsUserAndMenu(Role role, Page page) {
		LoginPage login = new LoginPage(page).open();

		login.signInAndWaitForApp(role.username(), TestConfig.password());

		assertThat(login.currentUsername()).hasText(role.username());
		assertThat(login.loginButton()).hasCount(0);
		switch (role) {
			case ADMIN -> assertThat(login.navAdmin()).isVisible();
			case INSTRUCTOR -> assertThat(login.navMyCourses()).isVisible();
			default -> assertThat(login.navMySubscriptions()).isVisible();
		}
	}

	@Test
	@DisplayName("Uitloggen brengt de gebruiker terug naar de catalogus als bezoeker")
	void logoutReturnsToVisitor(Page page) {
		LoginPage login = new LoginPage(page).open();
		login.signInAndWaitForApp(Role.STUDENT_FRESH.username(), TestConfig.password());

		login.logout();

		assertThat(login.loginButton()).isVisible();
		assertThat(login.currentUsername()).hasCount(0);
		assertThat(login.navMySubscriptions()).hasCount(0);
	}

	@Test
	@DisplayName("Na uitloggen geeft een privé-URL geen toegang meer")
	void privatePageIsClosedAfterLogout(Page page) {
		assumeFalse(TestConfig.isWebKit(), TestConfig.WEBKIT_DRIVER_CRASH);
		LoginPage login = new LoginPage(page).open();
		login.signInAndWaitForApp(Role.STUDENT_FRESH.username(), TestConfig.password());
		login.logout();

		page.navigate(TestConfig.baseUrl() + "/my-subscriptions");
		// Eerst de redirect laten afronden: de app stuurt door naar de catalogus of naar Keycloak.
		page.waitForURL(url -> !url.endsWith("/my-subscriptions"));
		page.waitForLoadState();

		// Geen toegang meer: ofwel terug naar de catalogus met "Log in", ofwel (sinds half november 2026) meteen
		// het loginformulier van Keycloak. In beide gevallen is de gebruiker uitgelogd.
		assertThat(login.loginButton().or(login.usernameInput())).isVisible();
		assertThat(login.logoutButton()).hasCount(0);
	}

	@Test
	@DisplayName("De sessie blijft behouden na het herladen van de pagina")
	void sessionSurvivesReload(Page page) {
		LoginPage login = new LoginPage(page).open();
		login.signInAndWaitForApp(Role.INSTRUCTOR.username(), TestConfig.password());

		page.reload();
		login.waitForApp();

		assertThat(login.currentUsername()).hasText(Role.INSTRUCTOR.username());
	}

	@Test
	@DisplayName("Een fout wachtwoord geeft een foutmelding en laat niet binnen")
	void wrongPasswordIsRejected(Page page) {
		LoginPage login = new LoginPage(page).open();

		login.signIn(Role.STUDENT_FRESH.username(), "fout-" + RunId.next());

		assertThat(login.errorMessage()).hasText("Invalid username or password.");
		assertThat(page).hasURL(Pattern.compile(".*/protocol/openid-connect/.*|.*/login-actions/.*"));
		assertThat(login.logoutButton()).hasCount(0);
	}

	@Test
	@DisplayName("Een onbekende gebruiker geeft dezelfde foutmelding")
	void unknownUserIsRejected(Page page) {
		LoginPage login = new LoginPage(page).open();

		login.signIn("bestaat.niet." + RunId.next(), TestConfig.password());

		assertThat(login.errorMessage()).hasText("Invalid username or password.");
	}

	@Test
	@DisplayName("Lege velden geven een foutmelding")
	void emptyCredentialsAreRejected(Page page) {
		LoginPage login = new LoginPage(page).open();

		login.signIn("", "");

		assertThat(login.errorMessage()).hasText("Invalid username or password.");
	}

	@Test
	@DisplayName("Een uitgeschakeld account kan niet inloggen")
	void disabledAccountCannotLogIn(Page page, TestData data) {
		User user = data.user("STUDENT");
		data.api().disableUser(user.id());
		LoginPage login = new LoginPage(page).open();

		login.signIn(user.username(), TestConfig.password());

		assertThat(login.errorMessage()).isVisible();
		assertThat(login.logoutButton()).hasCount(0);
	}

	@Test
	@DisplayName("Een nieuw aangemaakte student kan meteen inloggen")
	void newlyCreatedStudentCanLogIn(Page page, TestData data) {
		User user = data.user("STUDENT");
		LoginPage login = new LoginPage(page).open();

		login.signInAndWaitForApp(user.username(), TestConfig.password());

		assertThat(new CatalogPage(page).currentUsername()).hasText(user.username());
	}
}
