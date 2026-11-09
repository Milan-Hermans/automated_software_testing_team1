package be.pxl.qacademy.tests.admin;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.User;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.RunId;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.AdminCourseEditPage;
import be.pxl.qacademy.pages.AdminLocationsPage;
import be.pxl.qacademy.pages.AdminUsersPage;
import be.pxl.qacademy.pages.LoginPage;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US AD2: als admin beheer ik locaties en gebruikers (aanmaken van student/instructor, nooit een admin). */
@WebTest
@Author("Milan")
@Tag("story-AD2")
@LoginAs(Role.ADMIN)
class AdminLocationsAndUsersTest {

	// ---- locaties ----

	@Test
	@DisplayName("Een locatie aanmaken via het formulier toont ze in de lijst")
	void createLocation(Page page, TestData data) {
		String name = "W " + RunId.next() + " lokaal";
		data.cleanUpLocationWithName(name);
		AdminLocationsPage locations = new AdminLocationsPage(page).open();

		locations.createLocation(name, "Teststraat 1", "Gent", "Belgium", 15);

		assertThat(locations.row(name)).containsText("Teststraat 1");
		assertThat(locations.row(name)).containsText("Gent");
		assertThat(locations.row(name)).containsText("15");
	}

	@Test
	@DisplayName("Een leeg locatieformulier wordt niet bewaard")
	void emptyLocationFormIsNotSaved(Page page) {
		AdminLocationsPage locations = new AdminLocationsPage(page).open();
		int before = locations.rows().count();

		locations.newLocationButton().click();
		locations.saveButton().click();

		assertThat(locations.form()).isVisible();
		assertThat(locations.rows()).hasCount(before);
	}

	@Test
	@DisplayName("Een locatie verwijderen vraagt een bevestiging en verwijdert ze daarna")
	void deleteLocationNeedsConfirmation(Page page, TestData data) {
		String name = "W " + RunId.next() + " weg";
		data.cleanUpLocationWithName(name);
		AdminLocationsPage locations = new AdminLocationsPage(page).open();
		locations.createLocation(name, "Teststraat 2", "Gent", "Belgium", 10);
		assertThat(locations.row(name)).isVisible();

		locations.deleteButton(name).click();
		assertThat(locations.confirmDeleteButton(name)).isVisible();
		assertThat(locations.row(name)).isVisible();

		locations.confirmDeleteButton(name).click();
		assertThat(locations.row(name)).hasCount(0);
	}

	@Test
	@DisplayName("Een locatie die door een cursus gebruikt wordt, kan niet verwijderd worden")
	void locationInUseCannotBeDeleted(Page page, TestData data) {
		String name = "W " + RunId.next() + " gebruikt";
		data.cleanUpLocationWithName(name);
		Course course = data.course(CourseBuilder.aCourse().label("op locatie").unscheduled());
		AdminLocationsPage locations = new AdminLocationsPage(page).open();
		locations.createLocation(name, "Teststraat 3", "Gent", "Belgium", 10);
		assertThat(locations.row(name)).isVisible();

		String start = LocalDateTime.now().plusDays(50).truncatedTo(ChronoUnit.DAYS).withHour(9).toString();
		String end = LocalDateTime.now().plusDays(51).truncatedTo(ChronoUnit.DAYS).withHour(17).toString();
		new AdminCourseEditPage(page).open(course.id()).schedule(name, start, end, 5);
		assertThat(new AdminCourseEditPage(page).actionMessage()).hasText("Saved.");

		locations.open();
		locations.deleteButton(name).click();
		locations.confirmDeleteButton(name).click();

		assertThat(locations.row(name)).isVisible();
	}

	// ---- gebruikers ----

	@Test
	@DisplayName("Een nieuwe student aanmaken via het formulier: hij staat in de lijst en kan inloggen")
	void createStudentWhoCanLogIn(Page page, Sessions sessions, TestData data) {
		String username = "wt" + RunId.next().replace("-", "");
		String email = username + "@example.com";
		data.cleanUpUserWithEmail(email);
		AdminUsersPage users = new AdminUsersPage(page).open();

		users.createUser(username, email, "Nieuwe", "Student", TestConfig.password(), "STUDENT");

		assertThat(users.row(email)).containsText("STUDENT");
		assertThat(users.row(email)).containsText("Enabled");
		LoginPage login = new LoginPage(sessions.page(Role.ANONYMOUS)).open();
		login.signInAndWaitForApp(username, TestConfig.password());
		assertThat(login.currentUsername()).hasText(username);
		assertThat(login.navMySubscriptions()).isVisible();
	}

	@Test
	@DisplayName("Een nieuwe instructor aanmaken geeft het instructor-menu")
	void createInstructorWhoSeesMyCourses(Page page, Sessions sessions, TestData data) {
		String username = "wt" + RunId.next().replace("-", "");
		String email = username + "@example.com";
		data.cleanUpUserWithEmail(email);
		AdminUsersPage users = new AdminUsersPage(page).open();

		users.createUser(username, email, "Nieuwe", "Docent", TestConfig.password(), "INSTRUCTOR");

		assertThat(users.row(email)).containsText("INSTRUCTOR");
		LoginPage login = new LoginPage(sessions.page(Role.ANONYMOUS)).open();
		login.signInAndWaitForApp(username, TestConfig.password());
		assertThat(login.navMyCourses()).isVisible();
	}

	@Test
	@DisplayName("In het formulier kan enkel STUDENT of INSTRUCTOR gekozen worden, nooit ADMIN")
	void adminRoleIsNotOffered(Page page) {
		AdminUsersPage users = new AdminUsersPage(page).open();

		users.newUserButton().click();

		assertThat(users.roleSelect().locator("option")).hasText(new String[] {"STUDENT", "INSTRUCTOR"});
	}

	@Test
	@DisplayName("De API weigert het aanmaken van een admin met 400")
	void apiRejectsAdminCreation(TestData data) {
		JsonObject body = new JsonObject();
		String username = "wt" + RunId.next().replace("-", "");
		body.addProperty("username", username);
		body.addProperty("email", username + "@example.com");
		body.addProperty("firstName", "Geen");
		body.addProperty("lastName", "Admin");
		body.addProperty("password", TestConfig.password());
		body.addProperty("role", "ADMIN");
		data.cleanUpUserWithEmail(username + "@example.com");

		int status = data.api().asAdmin("POST", "/api/admin/users", body).status();

		Assertions.assertEquals(400, status);
	}

	@Test
	@DisplayName("Een te korte gebruikersnaam toont een validatiemelding en maakt geen gebruiker aan")
	void shortUsernameIsRejected(Page page) {
		AdminUsersPage users = new AdminUsersPage(page).open();
		int before = users.rows().count();

		users.createUser("ab", "ab@example.com", "A", "B", TestConfig.password(), "STUDENT");

		assertThat(users.usernameError()).containsText("At least 3 characters");
		assertThat(users.rows()).hasCount(before);
	}

	@Test
	@DisplayName("Een gebruiker uitschakelen blokkeert het inloggen; opnieuw inschakelen herstelt het")
	void disableAndEnableUser(Page page, Sessions sessions, TestData data) {
		User user = data.user("STUDENT");
		AdminUsersPage users = new AdminUsersPage(page).open();
		assertThat(users.row(user.email())).containsText("Enabled");

		users.toggleEnabledButton(user.email()).click();
		assertThat(users.row(user.email())).containsText("Disabled");
		LoginPage blocked = new LoginPage(sessions.page(Role.ANONYMOUS)).open();
		blocked.signIn(user.username(), TestConfig.password());
		assertThat(blocked.errorMessage()).isVisible();

		users.toggleEnabledButton(user.email()).click();
		assertThat(users.row(user.email())).containsText("Enabled");
		LoginPage allowed = new LoginPage(sessions.page(Role.ANONYMOUS)).open();
		allowed.signInAndWaitForApp(user.username(), TestConfig.password());
		assertThat(allowed.currentUsername()).hasText(user.username());
	}

	@Test
	@DisplayName("De naam van een gebruiker wijzigen is zichtbaar in de lijst")
	void editUserName(Page page, TestData data) {
		User user = data.user("STUDENT");
		AdminUsersPage users = new AdminUsersPage(page).open();

		users.editButton(user.email()).click();
		users.editFirstNameInput().fill("Hernoemd");
		users.editLastNameInput().fill("Tester");
		users.saveEditButton().click();

		assertThat(users.row(user.email())).containsText("Hernoemd Tester");
	}
}
