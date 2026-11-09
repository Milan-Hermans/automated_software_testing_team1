package be.pxl.qacademy.tests.e2e;

import be.pxl.qacademy.api.QAcademyApi.Response;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.RunId;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.AdminCourseEditPage;
import be.pxl.qacademy.pages.AdminCoursesPage;
import be.pxl.qacademy.pages.AttendancePage;
import be.pxl.qacademy.pages.CourseDetailPage;
import be.pxl.qacademy.pages.ExamResultsPage;
import be.pxl.qacademy.pages.MyAttendancePage;
import be.pxl.qacademy.pages.MyCertificatesPage;
import be.pxl.qacademy.pages.MyCoursesPage;
import be.pxl.qacademy.pages.MyExamResultsPage;
import be.pxl.qacademy.pages.MySubscriptionsPage;
import be.pxl.qacademy.pages.SubscribersPage;
import be.pxl.qacademy.pdf.CertificatePdf;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Het end-to-end scenario van de hele levenscyclus van een cursus, volledig via de UI van de verschillende rollen:
 * admin maakt en publiceert, twee studenten schrijven in en betalen, een derde krijgt geen plaats, de instructor
 * registreert aanwezigheid en resultaat, en de geslaagde student downloadt zijn certificaat.
 */
@WebTest
@Author("Milan en Niek")
@Tag("e2e")
class CourseLifecycleTest {

	@Test
	@DisplayName("Cursus aanmaken, publiceren, inschrijven, aanwezigheid, resultaat en certificaat")
	void courseLifecycle(Sessions sessions, TestData data) {
		String run = RunId.next();
		String title = "W " + run + " levenscyclus";
		String slug = "w-" + run + "-levenscyclus";
		String module1 = "Module een " + run;
		String module2 = "Module twee " + run;
		data.cleanUpCourseWithSlug(slug);

		// 1. Admin maakt de cursus aan: 2 modules, locatie, datums, instructor, maximum 2 deelnemers; en publiceert.
		Page admin = sessions.page(Role.ADMIN);
		new AdminCoursesPage(admin).open().createCourse(title, slug, "End-to-end scenario", "50", "HARD_CAP");
		new AdminCoursesPage(admin).openEditor(slug);
		AdminCourseEditPage editor = new AdminCourseEditPage(admin);
		assertThat(editor.statusBadge()).hasText("DRAFT");
		editor.instructorCheckbox("Instructor Test").check();
		editor.schedule("Antwerp Training Center", dateTime(60, 9), dateTime(61, 17), 2);
		assertThat(editor.actionMessage()).hasText("Saved.");
		editor.addModule(module1, "Eerste module", 1).addModule(module2, "Tweede module", 2);
		assertThat(editor.moduleRows()).hasCount(2);
		editor.publishButton().click();
		assertThat(editor.statusBadge()).hasText("PUBLISHED");
		String courseId = data.api().findCourseIdBySlug(slug).orElseThrow();

		// 2. Twee studenten schrijven zich in en betalen; een derde krijgt geen bevestigde plaats.
		enrollAndPay(sessions.page(Role.STUDENT_FRESH), courseId, title);
		enrollAndPay(sessions.page(Role.STUDENT_SECOND), courseId, title);
		Page third = sessions.page(Role.STUDENT_THIRD);
		CourseDetailPage thirdDetail = new CourseDetailPage(third).open(courseId);
		thirdDetail.subscribeButton().click();
		assertThat(thirdDetail.subscribeAlerts()).isVisible();
		assertThat(thirdDetail.subscribeSuccessAlert()).not().containsText("CONFIRMED");
		assertThat(new MySubscriptionsPage(third).open().status(title)).not().hasText("CONFIRMED");

		// 3. De instructor ziet de cursus, bekijkt de inschrijvingen en registreert aanwezigheid van beide studenten.
		Page instructor = sessions.page(Role.INSTRUCTOR);
		MyCoursesPage myCourses = new MyCoursesPage(instructor).open();
		assertThat(myCourses.row(title)).isVisible();
		SubscribersPage subscribers = new SubscribersPage(instructor).open(courseId);
		assertThat(subscribers.row("Student Fresh")).containsText("CONFIRMED");
		assertThat(subscribers.row("Student Second")).containsText("CONFIRMED");
		AttendancePage attendance = new AttendancePage(instructor).open(courseId);
		assertThat(attendance.rows()).hasCount(2);
		attendance.mark("Student Fresh", "PRESENT").mark("Student Second", "PRESENT").save();
		assertThat(attendance.savedMessage()).hasText("Attendance saved.");

		// 4. De instructor registreert het eindresultaat: één geslaagd, één niet geslaagd.
		ExamResultsPage results = new ExamResultsPage(instructor).open(courseId);
		results.record("Student Fresh", 85, true);
		assertThat(results.savedMessage()).hasText("Exam result recorded.");
		results.open(courseId).record("Student Second", 30, false);
		assertThat(results.savedMessage()).hasText("Exam result recorded.");

		// 5. Elke student ziet zijn aanwezigheid en zijn resultaat.
		Page fresh = sessions.page(Role.STUDENT_FRESH);
		assertThat(new MyAttendancePage(fresh).open().row(title)).containsText("PRESENT");
		assertThat(new MyExamResultsPage(fresh).open().row(title)).containsText("85");
		assertThat(new MyExamResultsPage(fresh).row(title)).containsText("Passed");
		Page second = sessions.page(Role.STUDENT_SECOND);
		assertThat(new MyAttendancePage(second).open().row(title)).containsText("PRESENT");
		assertThat(new MyExamResultsPage(second).open().row(title)).containsText("30");
		assertThat(new MyExamResultsPage(second).row(title)).not().containsText("Passed");

		// 6. De geslaagde student downloadt het certificaat; de PDF bevat cursus, modules, instructor en score.
		MyCertificatesPage freshCertificates = new MyCertificatesPage(fresh).open();
		assertThat(freshCertificates.card(title)).isVisible();
		CertificatePdf pdf = CertificatePdf.from(freshCertificates.downloadPdf(title));
		String text = pdf.text();
		assertTrue(text.contains(title), "cursusnaam ontbreekt in de PDF: " + text);
		assertTrue(text.contains(module1) && text.contains(module2), "modules ontbreken in de PDF: " + text);
		assertTrue(text.contains("Instructor Test"), "instructor ontbreekt in de PDF: " + text);
		assertTrue(text.contains("Score: 85"), "score ontbreekt in de PDF: " + text);

		// 7. Negatief: de student die niet geslaagd is, ziet geen certificaat en kan er geen downloaden.
		MyCertificatesPage secondCertificates = new MyCertificatesPage(second).open();
		assertThat(secondCertificates.card(title)).hasCount(0);
		assertThat(secondCertificates.emptyMessage()).isVisible();
		Response response = data.api().asUser(Role.STUDENT_SECOND, "GET", "/api/certificates/me/" + courseId + "/pdf", null);
		assertTrue(response.status() >= 400 && response.status() < 500,
				"Een niet-geslaagde student mag geen PDF krijgen, maar de API antwoordde " + response.status());
		assertEquals(1, pdf.pages());
	}

	private static void enrollAndPay(Page student, String courseId, String title) {
		CourseDetailPage detail = new CourseDetailPage(student).open(courseId);
		detail.subscribeButton().click();
		assertThat(detail.subscribeSuccessAlert()).containsText("PENDING_PAYMENT");
		MySubscriptionsPage subscriptions = new MySubscriptionsPage(student).open();
		subscriptions.payWithCardButton(title).click();
		assertThat(subscriptions.status(title)).hasText("CONFIRMED");
	}

	private static String dateTime(int daysFromNow, int hour) {
		return LocalDateTime.now().plusDays(daysFromNow).truncatedTo(ChronoUnit.DAYS).withHour(hour).toString();
	}
}
