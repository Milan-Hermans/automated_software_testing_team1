package be.pxl.qacademy.tests.student;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.User;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.MyAttendancePage;
import be.pxl.qacademy.pages.MyCertificatesPage;
import be.pxl.qacademy.pages.MyExamResultsPage;
import be.pxl.qacademy.pages.MySubscriptionsPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** US S2: als student zie ik mijn inschrijvingen, mijn aanwezigheden en mijn examenresultaten. */
@WebTest
@Author("Niek")
@Tag("story-S2")
@LoginAs(Role.STUDENT_FRESH)
class StudentOverviewTest {

	@Test
	@DisplayName("My subscriptions toont enkel mijn eigen inschrijvingen, niet die van een andere student")
	void subscriptionsAreMyOwn(Page page, TestData data) {
		Course mine = data.course(CourseFactory.free().label("van mij"));
		Course theirs = data.course(CourseFactory.free().label("van de andere"));
		data.api().subscribe(Role.STUDENT_FRESH, mine.id(), false);
		data.api().subscribe(Role.STUDENT_SECOND, theirs.id(), false);

		MySubscriptionsPage subscriptions = new MySubscriptionsPage(page).open();

		assertThat(subscriptions.status(mine.title())).hasText("CONFIRMED");
		assertThat(subscriptions.item(theirs.title())).hasCount(0);
	}

	@Test
	@DisplayName("My attendance toont de aanwezigheid die de instructor voor mij registreerde")
	void attendanceIsShown(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("aanwezig"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().subscribe(Role.STUDENT_SECOND, course.id(), false);
		data.api().markAttendance(course.id(), Role.STUDENT_FRESH, "PRESENT");
		data.api().markAttendance(course.id(), Role.STUDENT_SECOND, "ABSENT");

		MyAttendancePage attendance = new MyAttendancePage(page).open();

		assertThat(attendance.row(course.title())).containsText("PRESENT");
		assertThat(attendance.row(course.title())).not().containsText("ABSENT");
	}

	@Test
	@DisplayName("My exam results toont mijn geslaagde en mijn niet-geslaagde resultaat met score")
	void examResultsAreShown(Page page, TestData data) {
		Course passed = data.course(CourseFactory.free().label("geslaagd"));
		Course failed = data.course(CourseFactory.free().label("gezakt"));
		for (Course course : new Course[] {passed, failed}) {
			data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		}
		data.api().recordExamResult(passed.id(), Role.STUDENT_FRESH, 85, true);
		data.api().recordExamResult(failed.id(), Role.STUDENT_FRESH, 30, false);

		MyExamResultsPage results = new MyExamResultsPage(page).open();

		assertThat(results.row(passed.title())).containsText("85");
		assertThat(results.row(passed.title())).containsText("Passed");
		assertThat(results.row(failed.title())).containsText("30");
		assertThat(results.row(failed.title())).not().containsText("Passed");
	}

	@Test
	@DisplayName("Een student zonder activiteit ziet overal een lege-staatmelding")
	void emptyStates(Sessions sessions, TestData data) {
		assumeFalse(TestConfig.isWebKit(), TestConfig.WEBKIT_DRIVER_CRASH);
		User user = data.user("STUDENT");
		Page page = sessions.signInAs(user.username());

		assertThat(new MySubscriptionsPage(page).open().emptyMessage()).isVisible();
		assertThat(new MyAttendancePage(page).open().emptyMessage()).isVisible();
		assertThat(new MyExamResultsPage(page).open().emptyMessage()).isVisible();
		assertThat(new MyCertificatesPage(page).open().emptyMessage()).isVisible();
	}
}
