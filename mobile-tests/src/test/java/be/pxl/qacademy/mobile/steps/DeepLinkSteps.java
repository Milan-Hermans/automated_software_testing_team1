package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.config.TestConfig;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.support.DriverFactory;
import be.pxl.qacademy.mobile.support.TestData;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Een cursus openen via een link qacademy://course/&lt;id&gt; (M14), en wat een instructor op dat detail ziet (M29).
 * Auteur: Milan.
 */
public class DeepLinkSteps {

	private final TestData testData;
	private final CourseDetailScreen detail = new CourseDetailScreen();

	public DeepLinkSteps(TestData testData) {
		this.testData = testData;
	}

	@When("I open this course via its link")
	public void iOpenThisCourseViaItsLink() {
		openLink(testData.lastCourse().id());
	}

	@When("I open a course link with an unknown id")
	public void iOpenACourseLinkWithAnUnknownId() {
		openLink(UUID.randomUUID().toString());
	}

	@Then("the course detail of this course is shown")
	public void theCourseDetailOfThisCourseIsShown() {
		assertEquals(testData.lastCourse().title(), detail.waitUntilShown().title());
	}

	@Then("instead of Subscribe the detail offers {string}")
	public void insteadOfSubscribeTheDetailOffers(String label) {
		assertTrue(detail.showsLoginToSubscribe(), "Geen '" + label + "' op het detail");
		assertFalse(detail.hasSubscribeButton(), "Een gast mag geen Subscribe-knop zien");
	}

	@Then("the detail says {string} without a Subscribe button")
	public void theDetailSaysWithoutASubscribeButton(String message) {
		assertEquals(message, detail.notStudentMessage());
		assertFalse(detail.hasSubscribeButton(), "Een instructor mag geen Subscribe-knop zien");
	}

	@Then("the app shows {string} with a Retry button")
	public void theAppShowsWithARetryButton(String message) {
		String error = detail.errorMessage();
		assertTrue(error.contains(message), "Verwacht '" + message + "', maar het detail toont: " + error);
		assertTrue(detail.showsRetry(), "Geen Retry-knop bij een onbestaande cursus");
	}

	/** Zoals een link in een mail of browser: Android opent de app via de intent-filter voor qacademy://course. */
	private static void openLink(String courseId) {
		DriverFactory.driver().executeScript("mobile: deepLink",
				Map.of("url", "qacademy://course/" + courseId, "package", TestConfig.APP_PACKAGE));
	}
}
