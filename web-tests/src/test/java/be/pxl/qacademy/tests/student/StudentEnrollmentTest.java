package be.pxl.qacademy.tests.student;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.Response;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CourseDetailPage;
import be.pxl.qacademy.pages.MySubscriptionsPage;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US S1: als student schrijf ik me in voor een cursus (betaald en gratis). */
@WebTest
@Author("Niek")
@Tag("story-S1")
@LoginAs(Role.STUDENT_FRESH)
class StudentEnrollmentTest {

	@Test
	@DisplayName("Inschrijven voor een gratis cursus is meteen CONFIRMED")
	void enrollInFreeCourse(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("gratis inschrijven"));
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeSuccessAlert()).containsText("CONFIRMED");
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();
		assertThat(subscriptions.status(course.title())).hasText("CONFIRMED");
		assertThat(subscriptions.payWithCardButton(course.title())).hasCount(0);
	}

	@Test
	@DisplayName("Inschrijven voor een betaalde cursus wacht op betaling; betalen met de kaart bevestigt")
	void enrollInPaidCourseAndPay(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("betaald inschrijven"));
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeSuccessAlert()).containsText("PENDING_PAYMENT");
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();
		assertThat(subscriptions.status(course.title())).hasText("PENDING_PAYMENT");
		assertThat(subscriptions.item(course.title())).containsText("€100.00");

		subscriptions.payWithCardButton(course.title()).click();

		assertThat(subscriptions.status(course.title())).hasText("CONFIRMED");
		assertThat(subscriptions.payWithCardButton(course.title())).hasCount(0);
		assertThat(subscriptions.message(course.title())).isVisible();
	}

	@Test
	@DisplayName("Betalen met de wallet mislukt (saldo 0): de inschrijving blijft PENDING_PAYMENT")
	void walletPaymentIsRejected(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("wallet"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();

		subscriptions.payWithWalletButton(course.title()).click();

		assertThat(subscriptions.message(course.title())).isVisible();
		assertThat(subscriptions.status(course.title())).hasText("PENDING_PAYMENT");
	}

	@Test
	@DisplayName("Twee keer inschrijven voor dezelfde cursus wordt geweigerd")
	void duplicateEnrollmentIsRejected(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("dubbel"));
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());
		detail.subscribeButton().click();
		assertThat(detail.subscribeSuccessAlert()).isVisible();

		detail.subscribeButton().click();

		assertThat(detail.subscribeErrorAlert()).isVisible();
		long active = 0;
		for (JsonElement element : data.api().subscriptionsOf(Role.STUDENT_FRESH).array()) {
			if (course.id().equals(element.getAsJsonObject().get("courseId").getAsString())) {
				active++;
			}
		}
		Assertions.assertEquals(1, active, "Er mag maar één inschrijving per cursus bestaan");
	}

	@Test
	@DisplayName("Een geannuleerde cursus is niet meer te openen: geen Subscribe-knop, en ook via de API geen inschrijving")
	void cannotEnrollInCancelledCourse(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("geannuleerd"));
		data.api().asAdmin("POST", "/api/admin/courses/" + course.id() + "/cancel", null);

		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		assertThat(detail.errorAlert()).hasText("Course not found.");
		assertThat(detail.subscribeButton()).hasCount(0);
		JsonObject body = new JsonObject();
		body.addProperty("courseId", course.id());
		Response response = data.api().asUser(Role.STUDENT_FRESH, "POST", "/api/subscriptions", body);
		Assertions.assertTrue(response.status() >= 400 && response.status() < 500,
				"Inschrijven via de API op een geannuleerde cursus moet een 4xx geven, kreeg " + response.status());
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();
		assertThat(subscriptions.item(course.title())).hasCount(0);
	}
}
