package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.screens.MyCoursesScreen;
import be.pxl.qacademy.mobile.support.TestData;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** My courses van een student, met pull-to-refresh (M19). Auteur: Niek. */
public class MyCoursesSteps {

	private final TestData testData;
	private final MyCoursesScreen myCourses = new MyCoursesScreen();

	public MyCoursesSteps(TestData testData) {
		this.testData = testData;
	}

	@Then("this course is not in my list yet")
	public void thisCourseIsNotInMyListYet() {
		assertFalse(myCourses.waitUntilShown().contains(testData.lastCourse().slug()),
				"De lijst toont de nieuwe inschrijving al zonder vernieuwen");
	}

	@When("I pull down to refresh my courses")
	public void iPullDownToRefreshMyCourses() {
		myCourses.pullToRefresh();
	}

	@Then("this course is in my list with status {string}")
	public void thisCourseIsInMyListWithStatus(String status) {
		assertEquals(status, myCourses.status(testData.lastCourse().slug()));
	}
}
