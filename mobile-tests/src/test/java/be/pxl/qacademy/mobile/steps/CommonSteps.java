package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.config.Role;
import be.pxl.qacademy.mobile.factories.CourseBuilder;
import be.pxl.qacademy.mobile.factories.CourseFactory;
import be.pxl.qacademy.mobile.screens.BottomNav;
import be.pxl.qacademy.mobile.screens.BottomNav.Tab;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.support.Network;
import be.pxl.qacademy.mobile.support.TestData;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

/**
 * Stappen die elk teamlid gebruikt: inloggen per rol, als gast starten, tabs openen, testdata via de API en het netwerk.
 * Story-specifieke stappen horen in een eigen step-klasse per domein.
 */
public class CommonSteps {

	private final TestData testData;
	private final LoginScreen loginScreen = new LoginScreen();
	private final BottomNav bottomNav = new BottomNav();

	public CommonSteps(TestData testData) {
		this.testData = testData;
	}

	// ---- parametertypes: leesbare Gherkin, getypeerde Java ----

	@ParameterType("student|second student|third student|instructor|admin")
	public Role role(String name) {
		return switch (name) {
			case "student" -> Role.STUDENT_FRESH;
			case "second student" -> Role.STUDENT_SECOND;
			case "third student" -> Role.STUDENT_THIRD;
			case "instructor" -> Role.INSTRUCTOR;
			case "admin" -> Role.ADMIN;
			default -> throw new IllegalArgumentException("Onbekende rol: " + name);
		};
	}

	@ParameterType("Catalog|My courses|Progress|Profile")
	public String tabName(String name) {
		return name;
	}

	@ParameterType("free|paid|hard-cap|waitlist")
	public CourseBuilder courseKind(String kind) {
		return switch (kind) {
			case "free" -> CourseFactory.free();
			case "paid" -> CourseFactory.paid();
			case "hard-cap" -> CourseFactory.fullAfter(1);
			case "waitlist" -> CourseFactory.waitlistAfter(1);
			default -> throw new IllegalArgumentException("Onbekend cursustype: " + kind);
		};
	}

	// ---- begintoestand ----

	/** Inloggen via de UI en wachten tot het startscherm van die rol er staat. */
	@Given("I am logged in as {role}")
	public void iAmLoggedInAs(Role role) {
		loginScreen.waitUntilShown().loginAs(role);
		switch (role) {
			case INSTRUCTOR -> bottomNav.waitUntilShown(Tab.MY_COURSES_INSTRUCTOR);
			case ADMIN -> Waits.visible("unsupported-role-message");
			default -> bottomNav.waitUntilShown(Tab.CATALOG);
		}
	}

	@Given("I browse the catalog as a guest")
	public void iBrowseTheCatalogAsAGuest() {
		loginScreen.waitUntilShown().browseAsGuest();
		// Lijst óf foutmelding: offline toont de catalogus enkel een foutmelding (M13).
		Waits.anyVisible("catalog-list", "catalog-error");
	}

	/** Maakt via de API een gepubliceerde cursus aan; die wordt na het scenario opgeruimd. */
	@Given("a published {courseKind} course exists")
	public void aPublishedCourseExists(CourseBuilder builder) {
		testData.course(builder);
	}

	/** Inschrijving via de API (een betaalde cursus wordt meteen betaald), dus zonder de UI van de app. */
	@Given("the {role} is subscribed to this course")
	public void isSubscribedToThisCourse(Role role) {
		testData.api().subscribe(role, testData.lastCourse().id(), true);
	}

	// ---- navigatie en toestel ----

	@When("I open the {tabName} tab")
	public void iOpenTheTab(String tabName) {
		Tab tab = switch (tabName) {
			case "Catalog" -> Tab.CATALOG;
			case "Progress" -> Tab.PROGRESS;
			case "Profile" -> Tab.PROFILE;
			// "My courses" heeft een andere test-id voor student en instructor
			default -> Waits.isPresent(Tab.MY_COURSES_INSTRUCTOR.testId()) ? Tab.MY_COURSES_INSTRUCTOR : Tab.MY_COURSES_STUDENT;
		};
		bottomNav.open(tab);
	}

	@When("the device loses its connection")
	public void theDeviceLosesItsConnection() {
		Network.offline();
	}

	@When("the connection is restored")
	public void theConnectionIsRestored() {
		Network.online();
	}
}
