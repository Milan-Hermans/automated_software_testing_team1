package be.pxl.qacademy.tests.instructor;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.User;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.AttendancePage;
import be.pxl.qacademy.pages.ExamResultsPage;
import be.pxl.qacademy.pages.LoginPage;
import be.pxl.qacademy.pages.MyCoursesPage;
import be.pxl.qacademy.pages.SubscribersPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US I1: als instructor zie ik enkel de cursussen waaraan ik ben toegewezen (pagina My courses). */
@WebTest
@Author("Niek")
@Tag("story-I1")
@LoginAs(Role.INSTRUCTOR)
class InstructorMyCoursesTest {

	@Test
	@DisplayName("My courses toont de eigen cursus met status, maar geen cursus zonder deze instructor")
	void showsOnlyAssignedCourses(Page page, TestData data) {
		Course mine = data.course(CourseFactory.paid().label("van mij"));
		Course notMine = data.course(CourseBuilder.aCourse().label("niet van mij").withoutInstructor());

		MyCoursesPage courses = new MyCoursesPage(page).open();

		assertThat(courses.row(mine.title())).isVisible();
		assertThat(courses.row(mine.title())).containsText("PUBLISHED");
		assertThat(courses.row(notMine.title())).hasCount(0);
	}

	@Test
	@DisplayName("Een cursus van een andere docent staat bij die docent in My courses, niet bij mij")
	void courseOfAnotherInstructorIsNotListed(Page page, Sessions sessions, TestData data) {
		User other = data.user("INSTRUCTOR");
		Course theirs = data.course(CourseBuilder.aCourse().label("andere docent").withoutInstructor().instructor(other));

		assertThat(new MyCoursesPage(page).open().row(theirs.title())).hasCount(0);

		Page otherPage = sessions.page(Role.ANONYMOUS);
		new LoginPage(otherPage).open().signInAndWaitForApp(other.username(), TestConfig.password());
		assertThat(new MyCoursesPage(otherPage).open().row(theirs.title())).isVisible();
	}

	@Test
	@DisplayName("De links bij een cursus openen de pagina's voor inschrijvingen, aanwezigheid en examenresultaten")
	void courseLinksOpenManagementPages(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("links"));
		MyCoursesPage courses = new MyCoursesPage(page).open();

		courses.subscribersLink(course.title()).click();
		assertThat(new SubscribersPage(page).pageRoot()).isVisible();

		courses.open();
		courses.attendanceLink(course.title()).click();
		assertThat(new AttendancePage(page).pageRoot()).isVisible();

		courses.open();
		courses.examResultsLink(course.title()).click();
		assertThat(new ExamResultsPage(page).pageRoot()).isVisible();
	}

	@Test
	@DisplayName("Een instructor zonder toewijzingen ziet een lege-staatmelding")
	void instructorWithoutCoursesSeesEmptyState(Sessions sessions, TestData data) {
		User instructor = data.user("INSTRUCTOR");
		Page page = sessions.page(Role.ANONYMOUS);
		new LoginPage(page).open().signInAndWaitForApp(instructor.username(), TestConfig.password());

		MyCoursesPage courses = new MyCoursesPage(page).open();

		assertThat(courses.emptyMessage()).isVisible();
		assertThat(courses.rows()).hasCount(0);
	}
}
