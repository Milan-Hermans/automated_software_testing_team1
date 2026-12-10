package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.api.QAcademyApi.Course;
import be.pxl.qacademy.mobile.api.QAcademyApi.User;
import be.pxl.qacademy.mobile.config.TestConfig;
import be.pxl.qacademy.mobile.factories.CourseFactory;
import be.pxl.qacademy.mobile.screens.BottomNav;
import be.pxl.qacademy.mobile.screens.BottomNav.Tab;
import be.pxl.qacademy.mobile.screens.InstructorScreens;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.screens.ProgressScreen;
import be.pxl.qacademy.mobile.support.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Het tweede deel van de levenscyclus in de app: de instructor registreert het examenresultaat (M28), de student ziet
 * het in Progress (M21) en downloadt zijn certificaat (M22). Inschrijving en aanwezigheid gebeuren via de API: die
 * stappen test het scenario in attendance-flow.feature al via de UI. Nieuwe gebruikers, om dezelfde reden als daar.
 * Auteur: Milan.
 */
public class ResultAndCertificateSteps {

	private static final Pattern SAVED = Pattern.compile("Saved: (.+) \\((\\d+) bytes\\)");

	private final TestData testData;
	private final LoginScreen loginScreen = new LoginScreen();
	private final BottomNav bottomNav = new BottomNav();
	private final InstructorScreens instructorScreens = new InstructorScreens();
	private final ProgressScreen progress = new ProgressScreen();
	private User student;
	private User instructor;

	public ResultAndCertificateSteps(TestData testData) {
		this.testData = testData;
	}

	@Given("a new instructor teaches a published free course with a new student who was present")
	public void aNewInstructorTeachesACourseWithAPresentStudent() {
		instructor = testData.user("INSTRUCTOR");
		student = testData.user("STUDENT");
		Course course = testData.course(CourseFactory.free().label("resultaat").withoutInstructor().instructor(instructor));
		testData.api().subscribe(student, course.id());
		testData.api().markAttendance(instructor, course.id(), student, "PRESENT");
	}

	@Given("the instructor recorded a score of {int} that is not passed")
	public void theInstructorRecordedAScoreThatIsNotPassed(int score) {
		testData.api().recordExamResult(instructor, testData.lastCourse().id(), student, score, false);
	}

	@When("I log in as the instructor of this course")
	public void iLogInAsTheInstructorOfThisCourse() {
		loginScreen.waitUntilShown().enterCredentials(instructor.username(), TestConfig.password()).submit();
		bottomNav.waitUntilShown(Tab.MY_COURSES_INSTRUCTOR);
	}

	@When("I log in as the student of this course")
	public void iLogInAsTheStudentOfThisCourse() {
		loginScreen.waitUntilShown().enterCredentials(student.username(), TestConfig.password()).submit();
		bottomNav.waitUntilShown(Tab.CATALOG);
	}

	@When("I open the results of this course")
	public void iOpenTheResultsOfThisCourse() {
		instructorScreens.openCourse(testData.lastCourse().slug());
		instructorScreens.openResultsTab();
	}

	@When("I save a result with score {string} that is passed")
	public void iSaveAPassedResult(String score) {
		instructorScreens.recordResult(score, true);
	}

	@Then("the result form says {string}")
	public void theResultFormSays(String message) {
		assertEquals(message, instructorScreens.resultFeedback(message));
	}

	@Then("Progress shows my result for this course as {int} and {string}")
	public void progressShowsMyResult(int score, String passed) {
		bottomNav.open(Tab.PROGRESS);
		String row = progress.openResult(testData.lastCourse().title());
		String shownScore = progress.resultScore(row);
		assertTrue(shownScore.matches(".*\\b" + score + "\\b.*"), "Verwacht score " + score + ", getoond: " + shownScore);
		assertEquals(passed, progress.resultPassed(row).trim());
	}

	@Then("Progress shows a certificate for this course with score {int}, its modules and its instructor")
	public void progressShowsACertificate(int score) {
		Course course = testData.lastCourse();
		String row = progress.openCertificate(course.title());

		assertFalse(progress.certificateField(row, "number").isBlank(), "Het certificaat heeft geen nummer");
		String shownScore = progress.certificateField(row, "score");
		assertTrue(shownScore.matches(".*\\b" + score + "\\b.*"), "Verwacht score " + score + ", getoond: " + shownScore);
		String modules = progress.certificateField(row, "modules");
		course.moduleTitles().forEach(module ->
				assertTrue(modules.contains(module), "Module '" + module + "' ontbreekt op het certificaat: " + modules));
		String instructors = progress.certificateField(row, "instructors");
		assertTrue(instructors.contains(instructor.fullName()),
				"Instructor '" + instructor.fullName() + "' ontbreekt op het certificaat: " + instructors);
	}

	@Then("downloading the certificate saves a PDF")
	public void downloadingTheCertificateSavesAPdf() {
		String row = progress.openCertificate(testData.lastCourse().title());
		String message = progress.downloadCertificate(row);

		Matcher saved = SAVED.matcher(message);
		assertTrue(saved.matches(), "Verwacht 'Saved: <naam> (N bytes)', getoond: " + message);
		assertTrue(saved.group(1).toLowerCase().endsWith(".pdf"), "Geen PDF-bestand: " + saved.group(1));
		assertTrue(Long.parseLong(saved.group(2)) > 0, "Het bewaarde bestand is leeg: " + message);
	}

	@Then("Progress shows no certificate for this course")
	public void progressShowsNoCertificate() {
		assertFalse(progress.certificatesEmptyMessage().isBlank(), "Geen melding bij een lege lijst met certificaten");
	}
}
