package be.pxl.qacademy.tests.student;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CourseDetailPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US S3: als student kan ik me niet inschrijven voor een volle cursus (HARD_CAP) of kom ik op de wachtlijst (WAITLIST). */
@WebTest
@Author("Niek")
@Tag("story-S3")
@LoginAs(Role.STUDENT_THIRD)
class CapacityPolicyTest {

	@Test
	@DisplayName("HARD_CAP met nog een vrije plaats: de laatste student kan zich nog inschrijven")
	void lastSeatOfHardCapCourseCanBeTaken(Page page, TestData data) {
		Course course = data.course(CourseFactory.fullAfter(2));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeSuccessAlert()).containsText("CONFIRMED");
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG-003: HARD_CAP vol (2 van 2): de derde student wordt geweigerd en komt niet op een wachtlijst")
	void fullHardCapCourseRejectsThirdStudent(Page page, TestData data) {
		Course course = data.course(CourseFactory.fullAfter(2));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().subscribe(Role.STUDENT_SECOND, course.id(), false);
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeErrorAlert()).containsText("capacity");
		assertThat(detail.subscribeSuccessAlert()).hasCount(0);
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG-004: WAITLIST vol (1 van 1): de volgende student komt op de wachtlijst (WAITLISTED)")
	void fullWaitlistCourseQueuesNextStudent(Page page, TestData data) {
		Course course = data.course(CourseFactory.waitlistAfter(1));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeSuccessAlert()).containsText("WAITLISTED");
	}

	@Test
	@DisplayName("Enkel CONFIRMED telt mee: onbetaalde inschrijvingen vullen een HARD_CAP-cursus niet")
	void pendingPaymentDoesNotFillTheCourse(Page page, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("pending telt niet").price(80).hardCap(1));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		CourseDetailPage detail = new CourseDetailPage(page).open(course.id());

		detail.subscribeButton().click();

		assertThat(detail.subscribeSuccessAlert()).containsText("PENDING_PAYMENT");
	}
}
