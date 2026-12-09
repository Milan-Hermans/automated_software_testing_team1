package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.api.QAcademyApi.Course;
import be.pxl.qacademy.mobile.factories.CourseFactory;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.support.DriverFactory;
import be.pxl.qacademy.mobile.support.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Cursusdetail (M11), met scrollen tot een module buiten beeld. Auteur: Niek. */
public class CourseDetailSteps {

	/** Zoals de app datums toont, bv. "31 Dec 2026, 14:00". */
	private static final DateTimeFormatter APP_DATE = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

	private final TestData testData;
	private final CourseDetailScreen detail = new CourseDetailScreen();

	public CourseDetailSteps(TestData testData) {
		this.testData = testData;
	}

	@Given("a published paid course for ages {int} and up exists")
	public void aPublishedPaidCourseForAgesAndUpExists(int minAge) {
		testData.course(CourseFactory.paid().minAge(minAge));
	}

	@Given("a published course with {int} modules exists")
	public void aPublishedCourseWithModulesExists(int count) {
		String[] modules = IntStream.rangeClosed(1, count).mapToObj(i -> "Module " + i).toArray(String[]::new);
		testData.course(CourseFactory.free().label("modules").modules(modules));
	}

	@Then("the detail shows the title, price {string} and capacity {string}")
	public void theDetailShowsTitlePriceAndCapacity(String price, String capacity) {
		assertEquals(testData.lastCourse().title(), detail.title());
		assertEquals(price, detail.price());
		assertEquals(capacity, detail.capacity());
	}

	@Then("the detail shows the start and end date in the time zone of the device")
	public void theDetailShowsTheDatesInTheTimeZoneOfTheDevice() {
		// Toestel-tijdzone opvragen i.p.v. aan te nemen: de emulator in CI staat op UTC, lokaal mogelijk niet.
		String offset = (String) DriverFactory.driver().executeScript("mobile: getDeviceTime", Map.of("format", "Z"));
		// "+0100" of "+01:00", afhankelijk van de driver
		ZoneOffset zone = ZoneOffset.of(offset.contains(":") ? offset : offset.substring(0, 3) + ":" + offset.substring(3));
		var spec = testData.lastCourseSpec();
		String expected = APP_DATE.format(spec.start().atOffset(zone)) + " - " + APP_DATE.format(spec.end().atOffset(zone));
		assertEquals(expected, detail.dates());
	}

	@Then("the detail shows the location, the description and minimum age {int}")
	public void theDetailShowsLocationDescriptionAndMinimumAge(int minAge) {
		assertEquals("Location: " + testData.api().defaultLocationName(), detail.location());
		assertEquals(testData.lastCourseSpec().description(), detail.description());
		assertTrue(detail.minAge().contains(String.valueOf(minAge)), "Minimumleeftijd: " + detail.minAge());
	}

	@Then("the modules are numbered in order")
	public void theModulesAreNumberedInOrder() {
		Course course = testData.lastCourse();
		for (int i = 0; i < course.moduleTitles().size(); i++) {
			assertEquals((i + 1) + ". " + course.moduleTitles().get(i), detail.module(i + 1));
		}
	}

	@Then("after scrolling down I see module {int} as {string}")
	public void afterScrollingDownISeeModule(int number, String text) {
		assertEquals(text, detail.module(number));
	}
}
