package be.pxl.qacademy.tests.student;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.Response;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CourseDetailPage;
import be.pxl.qacademy.pages.MySubscriptionsPage;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US S4: als student kan ik een inschrijving annuleren; een vrijgekomen plaats gaat naar de wachtlijst (bij WAITLIST). */
@WebTest
@Author("Niek")
@Tag("story-S4")
@LoginAs(Role.STUDENT_FRESH)
class CancelSubscriptionTest {

	@Test
	@DisplayName("Een bevestigde inschrijving annuleren zet ze op CANCELLED")
	void cancelConfirmedSubscription(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("annuleren"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		page.onDialog(Dialog::accept);
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();

		subscriptions.cancelButton(course.title()).click();

		assertThat(subscriptions.status(course.title())).hasText("CANCELLED");
		assertThat(subscriptions.message(course.title())).hasText("Subscription cancelled.");
	}

	@Test
	@Tag("known-bug")
	@DisplayName("WEB-BUG-006: een onbetaalde inschrijving (PENDING_PAYMENT) heeft geen Cancel-knop")
	void cancelPendingPaymentSubscription(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("annuleren onbetaald"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		page.onDialog(Dialog::accept);
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();
		assertThat(subscriptions.status(course.title())).hasText("PENDING_PAYMENT");

		// US-06: elke status behalve CANCELLED kan geannuleerd worden. De UI toont de knop enkel bij CONFIRMED.
		subscriptions.cancelButton(course.title()).click();

		assertThat(subscriptions.status(course.title())).hasText("CANCELLED");
	}

	@Test
	@DisplayName("WEB-BUG-006 is een UI-fout: dezelfde PENDING_PAYMENT-inschrijving annuleren via de API lukt wel")
	void pendingPaymentCanBeCancelledThroughApi(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("onbetaald via api"));
		String subscriptionId = data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);

		Response response = data.api().asUser(Role.STUDENT_FRESH, "DELETE", "/api/subscriptions/" + subscriptionId, null);

		Assertions.assertTrue(response.status() >= 200 && response.status() < 300, "Annuleren via de API gaf " + response.status());
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();
		assertThat(subscriptions.status(course.title())).hasText("CANCELLED");
	}

	@Test
	@DisplayName("Een geannuleerde inschrijving kan niet opnieuw geannuleerd worden")
	void cancelledSubscriptionCannotBeCancelledAgain(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("dubbel annuleren"));
		String subscriptionId = data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().cancelSubscription(Role.STUDENT_FRESH, subscriptionId);
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();

		assertThat(subscriptions.status(course.title())).hasText("CANCELLED");
		assertThat(subscriptions.cancelButton(course.title())).hasCount(0);
		Response again = data.api().asUser(Role.STUDENT_FRESH, "DELETE", "/api/subscriptions/" + subscriptionId, null);
		Assertions.assertEquals(409, again.status());
	}

	@Test
	@DisplayName("Na annuleren kan de student zich opnieuw inschrijven")
	void canEnrollAgainAfterCancelling(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("opnieuw inschrijven"));
		String subscriptionId = data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().cancelSubscription(Role.STUDENT_FRESH, subscriptionId);
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeSuccessAlert()).containsText("CONFIRMED");
	}

	@Test
	@DisplayName("Een student kan de inschrijving van een andere student niet annuleren (404)")
	void cannotCancelSomeoneElsesSubscription(TestData data) {
		Course course = data.course(CourseFactory.free().label("andermans"));
		String subscriptionId = data.api().subscribe(Role.STUDENT_SECOND, course.id(), false);

		Response response = data.api().asUser(Role.STUDENT_FRESH, "DELETE", "/api/subscriptions/" + subscriptionId, null);

		Assertions.assertEquals(404, response.status());
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG-004: een vrijgekomen plaats gaat naar de oudste student op de wachtlijst")
	void cancellingConfirmedSeatPromotesOldestWaitlisted(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.waitlistAfter(1));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		JsonObject body = new JsonObject();
		body.addProperty("courseId", course.id());
		Response waiting = data.api().asUser(Role.STUDENT_SECOND, "POST", "/api/subscriptions", body);
		Assertions.assertEquals(201, waiting.status(), "Een volle WAITLIST-cursus moet een WAITLISTED-inschrijving aanmaken");
		Assertions.assertEquals("WAITLISTED", waiting.object().get("status").getAsString());
		page.onDialog(Dialog::accept);

		new MySubscriptionsPage(page).open().cancelButton(course.title()).click();

		MySubscriptionsPage second = new MySubscriptionsPage(sessions.page(Role.STUDENT_SECOND)).open();
		assertThat(second.status(course.title())).hasText("CONFIRMED");
	}
}
