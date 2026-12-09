package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.api.QAcademyApi.User;
import be.pxl.qacademy.mobile.config.Role;
import be.pxl.qacademy.mobile.config.TestConfig;
import be.pxl.qacademy.mobile.screens.AdminNoticeScreen;
import be.pxl.qacademy.mobile.screens.BottomNav;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.screens.ProfileScreen;
import be.pxl.qacademy.mobile.screens.SubscriptionsScreen;
import be.pxl.qacademy.mobile.support.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Aanmelden, uitloggen en rollen (M1, M2, M3, M4, M6, M24, M29). Auteur: Milan. */
public class AuthSteps {

	private final TestData testData;
	private final LoginScreen login = new LoginScreen();
	private final BottomNav nav = new BottomNav();
	private final ProfileScreen profile = new ProfileScreen();
	private final SubscriptionsScreen subscriptions = new SubscriptionsScreen();
	private final AdminNoticeScreen adminNotice = new AdminNoticeScreen();
	private User newStudent;

	public AuthSteps(TestData testData) {
		this.testData = testData;
	}

	@Given("the second student has a subscription for this course")
	public void theSecondStudentHasASubscriptionForThisCourse() {
		testData.api().subscribe(Role.STUDENT_SECOND, testData.lastCourse().id(), false);
	}

	@Given("a new student account exists")
	public void aNewStudentAccountExists() {
		newStudent = testData.user("STUDENT");
	}

	@When("I log in as {string} with a wrong password")
	public void iLogInWithAWrongPassword(String username) {
		login.enterCredentials(username, "wrong-" + System.nanoTime()).submit();
	}

	@When("I submit the login form without credentials")
	public void iSubmitTheLoginFormWithoutCredentials() {
		login.submit();
	}

	@When("I log in as the new student")
	public void iLogInAsTheNewStudent() {
		login.enterCredentials(newStudent.username(), TestConfig.password()).submit();
		nav.waitUntilShown(BottomNav.Tab.CATALOG);
	}

	@When("I type {string} in the password field")
	public void iTypeInThePasswordField(String text) {
		login.enterPassword(text);
	}

	@When("I toggle the password visibility")
	public void iToggleThePasswordVisibility() {
		login.togglePassword();
	}

	@When("I log out")
	public void iLogOut() {
		profile.logOut();
	}

	@When("I log out from the admin notice")
	public void iLogOutFromTheAdminNotice() {
		adminNotice.logOut();
	}

	@Then("the top bar title is {string}")
	public void theTopBarTitleIs(String title) {
		assertEquals(title, nav.screenTitle());
	}

	@Then("the menu shows exactly {string}")
	public void theMenuShowsExactly(String tabs) {
		assertEquals(tabs, nav.visibleTabs().stream().map(BottomNav.Tab::label).collect(Collectors.joining(", ")));
	}

	@Then("no menu is shown")
	public void noMenuIsShown() {
		assertTrue(nav.visibleTabs().isEmpty(), () -> "Menu zichtbaar: " + nav.visibleTabs());
	}

	@Then("the login error is {string}")
	public void theLoginErrorIs(String message) {
		assertEquals(message, login.error());
	}

	@Then("I am still on the login screen")
	public void iAmStillOnTheLoginScreen() {
		login.waitUntilShown();
		noMenuIsShown();
	}

	@Then("the password does not read {string}")
	public void thePasswordDoesNotRead(String text) {
		assertNotEquals(text, login.passwordText());
	}

	@Then("the password field reads {string}")
	public void thePasswordFieldReads(String text) {
		assertEquals(text, login.passwordText());
	}

	@Then("the password button says {string}")
	public void thePasswordButtonSays(String label) {
		assertEquals(label, login.passwordToggleLabel());
	}

	@Then("my subscriptions include this course")
	public void mySubscriptionsIncludeThisCourse() {
		assertTrue(subscriptions.shows(testData.lastCourse().slug()));
	}

	@Then("my subscriptions are empty with {string}")
	public void mySubscriptionsAreEmptyWith(String message) {
		assertEquals(message, subscriptions.emptyMessage());
	}

	@Then("the profile shows the new student")
	public void theProfileShowsTheNewStudent() {
		assertTrue(profile.username().contains(newStudent.username()), profile.username());
	}

	@Then("I am told that admins use the web application")
	public void iAmToldThatAdminsUseTheWebApplication() {
		String message = adminNotice.message();
		assertTrue(message.toLowerCase().contains("web"), message);
	}

	@Then("the visible tabs are {string}")
	public void theVisibleTabsAre(String expected) {
		String actual = nav.visibleTabs().stream().map(BottomNav.Tab::label).collect(Collectors.joining(", "));
		assertEquals(expected, actual);
	}
}
