package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.api.QAcademyApi.User;
import be.pxl.qacademy.mobile.config.TestConfig;
import be.pxl.qacademy.mobile.factories.CourseFactory;
import be.pxl.qacademy.mobile.screens.BottomNav;
import be.pxl.qacademy.mobile.screens.BottomNav.Tab;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.screens.InstructorScreens;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.screens.ProgressScreen;
import be.pxl.qacademy.mobile.support.TestData;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * End-to-end over twee rollen: student schrijft in, instructor registreert aanwezigheid, student ziet het resultaat.
 * Met een nieuwe student en instructor (via de API, achteraf uitgeschakeld): de vaste testaccounts hebben honderden
 * oude cursussen en inschrijvingen van eerdere runs, wat het zoeken in hun lijsten traag en onbetrouwbaar maakt.
 * Auteur: Niek.
 */
public class EndToEndSteps {

	private final TestData testData;
	private final LoginScreen loginScreen = new LoginScreen();
	private final BottomNav bottomNav = new BottomNav();
	private final CourseDetailScreen detail = new CourseDetailScreen();
	private final InstructorScreens instructorScreens = new InstructorScreens();
	private User student;
	private User instructor;

	public EndToEndSteps(TestData testData) {
		this.testData = testData;
	}

	@Given("a new instructor teaches a published free course and a new student exists")
	public void aNewInstructorTeachesAPublishedFreeCourseAndANewStudentExists() {
		instructor = testData.user("INSTRUCTOR");
		student = testData.user("STUDENT");
		testData.course(CourseFactory.free().label("e2e").withoutInstructor().instructor(instructor));
	}

	/** Eigen tekst: "I log in as the new student" (AuthSteps) gebruikt de student van "a new student account exists". */
	@When("I log in as the new student of this course")
	public void iLogInAsTheNewStudentOfThisCourse() {
		loginScreen.waitUntilShown().enterCredentials(student.username(), TestConfig.password()).submit();
		bottomNav.waitUntilShown(Tab.CATALOG);
	}

	@When("I log in as the new instructor")
	public void iLogInAsTheNewInstructor() {
		loginScreen.waitUntilShown().enterCredentials(instructor.username(), TestConfig.password()).submit();
		bottomNav.waitUntilShown(Tab.MY_COURSES_INSTRUCTOR);
	}

	@When("I subscribe to this course")
	public void iSubscribeToThisCourse() {
		detail.subscribe();
	}

	@Then("the app confirms {string} with status {string}")
	public void theAppConfirmsWithStatus(String message, String status) {
		assertEquals(message, detail.subscribeResult());
		assertEquals("Your subscription: " + status, detail.subscriptionStatus());
	}

	/** Vanuit het cursusdetail terug naar een scherm met tabbalk. Uitloggen zelf: "I log out" (AuthSteps). */
	@When("I go back to the main screen")
	public void iGoBackToTheMainScreen() {
		while (!Waits.isPresent(Tab.PROFILE.testId()) && Waits.isPresent("topbar-back")) {
			Waits.clickable("topbar-back").click();
		}
		bottomNav.waitUntilShown(Tab.PROFILE);
	}

	@When("I mark the new student as {word} in the attendance of this course")
	public void iMarkTheNewStudentInTheAttendanceOfThisCourse(String status) {
		instructorScreens.openCourse(testData.lastCourse().slug());
		instructorScreens.openAttendanceTab();
		instructorScreens.markAttendance(student.id(), status.toUpperCase(Locale.ROOT));
		instructorScreens.saveAttendance();
	}

	@Then("the app says {string}")
	public void theAppSays(String message) {
		assertEquals(message, instructorScreens.attendanceMessage());
	}

	@Then("Progress shows my attendance for this course as {string}")
	public void progressShowsMyAttendanceForThisCourseAs(String status) {
		bottomNav.open(Tab.PROGRESS);
		assertEquals(status, new ProgressScreen().attendanceStatus(testData.lastCourse().title()));
	}
}
