package be.pxl.qacademy.tests.instructor;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.SubscribersPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** US I2: als instructor bekijk ik de inschrijvingen van mijn cursus; e-mailadressen van studenten zijn niet zichtbaar. */
@WebTest
@Author("Niek")
@Tag("story-I2")
@LoginAs(Role.INSTRUCTOR)
class InstructorSubscribersTest {

	@Test
	@DisplayName("De inschrijvingen tonen naam en status van elke student")
	void subscribersShowNameAndStatus(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("deelnemers"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().subscribe(Role.STUDENT_SECOND, course.id(), false);

		SubscribersPage subscribers = new SubscribersPage(page).open(course.id());

		assertThat(subscribers.rows()).hasCount(2);
		assertThat(subscribers.row("Student Fresh")).containsText("CONFIRMED");
		assertThat(subscribers.row("Student Second")).containsText("CONFIRMED");
	}

	@Test
	@DisplayName("Een onbetaalde inschrijving staat als PENDING_PAYMENT in de lijst")
	void pendingPaymentIsListed(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("onbetaald"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);

		SubscribersPage subscribers = new SubscribersPage(page).open(course.id());

		assertThat(subscribers.row("Student Fresh")).containsText("PENDING_PAYMENT");
	}

	@Test
	@DisplayName("E-mailadressen van studenten zijn nergens op de pagina zichtbaar")
	void emailAddressesAreHidden(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("verborgen e-mail"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		SubscribersPage subscribers = new SubscribersPage(page).open(course.id());
		assertThat(subscribers.row("Student Fresh")).isVisible();

		assertThat(subscribers.row("Student Fresh")).containsText("(hidden)");
		String html = page.content();
		assertFalse(html.contains(Role.STUDENT_FRESH.email()), "Het e-mailadres staat in de pagina");
		assertFalse(html.contains("@qacademy.local"), "Er staat een e-mailadres van de testomgeving in de pagina");
	}

	@Test
	@DisplayName("Een cursus zonder inschrijvingen toont een lege-staatmelding")
	void courseWithoutSubscribers(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("leeg"));

		SubscribersPage subscribers = new SubscribersPage(page).open(course.id());

		assertThat(subscribers.emptyMessage()).isVisible();
		assertThat(subscribers.rows()).hasCount(0);
	}
}
