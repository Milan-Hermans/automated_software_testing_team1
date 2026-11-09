package be.pxl.qacademy.tests.instructor;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.Response;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.AttendancePage;
import be.pxl.qacademy.pages.ExamResultsPage;
import be.pxl.qacademy.pages.MyAttendancePage;
import be.pxl.qacademy.pages.MyExamResultsPage;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US I3: als instructor registreer ik aanwezigheid en examenresultaten van mijn cursus, en niet die van andermans cursus. */
@WebTest
@Author("Niek")
@Tag("story-I3")
@LoginAs(Role.INSTRUCTOR)
class InstructorAttendanceAndResultsTest {

	@Test
	@DisplayName("Aanwezigheid registreren is daarna zichtbaar voor elke student bij My attendance")
	void markedAttendanceIsVisibleToStudents(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.free().label("aanwezigheid"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().subscribe(Role.STUDENT_SECOND, course.id(), false);
		AttendancePage attendance = new AttendancePage(page).open(course.id());

		attendance.mark("Student Fresh", "PRESENT").mark("Student Second", "ABSENT").save();

		assertThat(attendance.savedMessage()).hasText("Attendance saved.");
		MyAttendancePage fresh = new MyAttendancePage(sessions.page(Role.STUDENT_FRESH)).open();
		assertThat(fresh.row(course.title())).containsText("PRESENT");
		MyAttendancePage second = new MyAttendancePage(sessions.page(Role.STUDENT_SECOND)).open();
		assertThat(second.row(course.title())).containsText("ABSENT");
	}

	@Test
	@DisplayName("Aanwezigheid opnieuw opslaan past het bestaande record aan en maakt geen tweede")
	void attendanceIsUpdatedNotDuplicated(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.free().label("aanwezigheid wijzigen"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		AttendancePage attendance = new AttendancePage(page).open(course.id());
		attendance.mark("Student Fresh", "PRESENT").save();
		assertThat(attendance.savedMessage()).isVisible();

		attendance.open(course.id()).mark("Student Fresh", "EXCUSED").save();
		assertThat(attendance.savedMessage()).isVisible();

		MyAttendancePage mine = new MyAttendancePage(sessions.page(Role.STUDENT_FRESH)).open();
		assertThat(mine.row(course.title())).hasCount(1);
		assertThat(mine.row(course.title())).containsText("EXCUSED");
	}

	@Test
	@DisplayName("Een eindresultaat registreren is daarna zichtbaar voor de student bij My exam results")
	void recordedExamResultIsVisibleToStudent(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.free().label("resultaat"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		ExamResultsPage results = new ExamResultsPage(page).open(course.id());

		results.record("Student Fresh", 88, true);

		assertThat(results.savedMessage()).hasText("Exam result recorded.");
		MyExamResultsPage mine = new MyExamResultsPage(sessions.page(Role.STUDENT_FRESH)).open();
		assertThat(mine.row(course.title())).containsText("88");
		assertThat(mine.row(course.title())).containsText("Passed");
	}

	@Test
	@DisplayName("Een resultaat corrigeren vervangt het vorige: de student heeft één resultaat per cursus")
	void correctedResultReplacesPreviousOne(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.free().label("resultaat corrigeren"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		ExamResultsPage results = new ExamResultsPage(page).open(course.id());
		results.record("Student Fresh", 40, false);
		assertThat(results.savedMessage()).isVisible();

		results.open(course.id()).record("Student Fresh", 90, true);
		assertThat(results.savedMessage()).isVisible();

		MyExamResultsPage mine = new MyExamResultsPage(sessions.page(Role.STUDENT_FRESH)).open();
		assertThat(mine.row(course.title())).hasCount(1);
		assertThat(mine.row(course.title())).containsText("90");
	}

	@Test
	@DisplayName("Een student met een onbetaalde inschrijving kan geen aanwezigheid of resultaat krijgen")
	void unconfirmedStudentIsNotListed(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("onbevestigd"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);

		AttendancePage attendance = new AttendancePage(page).open(course.id());
		assertThat(attendance.emptyMessage()).isVisible();
		assertThat(attendance.rows()).hasCount(0);

		ExamResultsPage results = new ExamResultsPage(page).open(course.id());
		assertThat(results.noSubscribersMessage()).isVisible();
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG-001: de aanwezigheden van een cursus waaraan ik niet ben toegewezen zijn niet leesbaar (403)")
	void cannotReadAttendanceOfForeignCourse(TestData data) {
		Course foreign = data.course(CourseBuilder.aCourse().label("vreemd lezen").free().withoutInstructor());
		data.api().subscribe(Role.STUDENT_FRESH, foreign.id(), false);

		Response response = data.api().asUser(Role.INSTRUCTOR, "GET", "/api/admin/courses/" + foreign.id() + "/attendance", null);

		Assertions.assertEquals(403, response.status());
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG-001: de pagina Attendance van een vreemde cursus toont de studenten niet")
	void attendancePageOfForeignCourseShowsNoStudents(Page page, TestData data) {
		Course foreign = data.course(CourseBuilder.aCourse().label("vreemd pagina").free().withoutInstructor());
		data.api().subscribe(Role.STUDENT_FRESH, foreign.id(), false);

		AttendancePage attendance = new AttendancePage(page).open(foreign.id());

		assertThat(attendance.rows()).hasCount(0);
	}

	@Test
	@Tag("known-bug")
	@DisplayName("BUG-002: een examenresultaat voor een cursus waaraan ik niet ben toegewezen wordt geweigerd (403)")
	void cannotRecordExamResultForForeignCourse(TestData data) {
		Course foreign = data.course(CourseBuilder.aCourse().label("vreemd resultaat").free().withoutInstructor());
		data.api().subscribe(Role.STUDENT_FRESH, foreign.id(), false);
		JsonObject body = new JsonObject();
		body.addProperty("userId", data.api().userId(Role.STUDENT_FRESH));
		body.addProperty("courseId", foreign.id());
		body.addProperty("score", 50);
		body.addProperty("passed", true);

		Response response = data.api().asUser(Role.INSTRUCTOR, "POST", "/api/admin/exam-results", body);

		Assertions.assertEquals(403, response.status());
	}
}
