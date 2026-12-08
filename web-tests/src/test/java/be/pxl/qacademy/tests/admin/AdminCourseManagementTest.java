package be.pxl.qacademy.tests.admin;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.CourseFactory;
import be.pxl.qacademy.factories.RunId;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.Sessions;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.AdminCourseEditPage;
import be.pxl.qacademy.pages.AdminCoursesPage;
import be.pxl.qacademy.pages.CatalogPage;
import be.pxl.qacademy.pages.CourseDetailPage;
import be.pxl.qacademy.pages.MyCoursesPage;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US AD1: als admin beheer ik cursussen (aanmaken, wijzigen, publiceren, annuleren, verwijderen) en modules. */
@WebTest
@Author("Milan")
@Tag("story-AD1")
@LoginAs(Role.ADMIN)
class AdminCourseManagementTest {

	private static String dateTime(int daysFromNow, int hour) {
		return LocalDateTime.now().plusDays(daysFromNow).truncatedTo(ChronoUnit.DAYS).withHour(hour).toString();
	}

	@Test
	@DisplayName("Een nieuwe cursus via het formulier staat als DRAFT in de lijst")
	void createCourseViaForm(Page page, TestData data) {
		String run = RunId.next();
		String title = "W " + run + " nieuw";
		String slug = "w-" + run + "-nieuw";
		data.cleanUpCourseWithSlug(slug);
		AdminCoursesPage courses = new AdminCoursesPage(page).open();

		courses.createCourse(title, slug, "Aangemaakt via de UI", "25", "WAITLIST");

		assertThat(courses.row(slug)).containsText(title);
		assertThat(courses.row(slug)).containsText("€25.00");
		assertThat(courses.row(slug)).containsText("WAITLIST");
		assertThat(courses.row(slug)).containsText("DRAFT");
	}

	@Test
	@DisplayName("Een lege titel en een slug met hoofdletters of spaties worden geweigerd")
	void invalidFormIsRejected(Page page) {
		AdminCoursesPage courses = new AdminCoursesPage(page).open();

		courses.createCourse("", "Bad Slug", "x", "10", "HARD_CAP");

		assertThat(courses.createForm()).containsText("A title is required");
		assertThat(courses.createForm()).containsText("Lowercase letters, digits and single hyphens only.");
		assertThat(courses.row("Bad Slug")).hasCount(0);
	}

	@Test
	@DisplayName("Een slug die al bestaat geeft een foutmelding")
	void duplicateSlugIsRejected(Page page, TestData data) {
		Course existing = data.course(CourseBuilder.aCourse().label("bestaand").unscheduled());
		AdminCoursesPage courses = new AdminCoursesPage(page).open();

		courses.createCourse("Andere titel " + RunId.next(), existing.slug(), "x", "10", "HARD_CAP");

		assertThat(courses.formError()).containsText("already exists");
		assertThat(courses.row(existing.slug())).hasCount(1);
	}

	@Test
	@DisplayName("Publiceren van een cursus zonder planning wordt geweigerd; de cursus blijft DRAFT")
	void publishNeedsSchedule(Page page, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("ongepland").unscheduled());
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.publishButton().click();

		assertThat(editor.actionMessage()).isVisible();
		assertThat(editor.statusBadge()).hasText("DRAFT");
	}

	@Test
	@DisplayName("Een cursus plannen en publiceren maakt ze zichtbaar in de catalogus")
	void scheduleAndPublishMakesCourseVisible(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("plannen").unscheduled());
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.schedule("Antwerp Training Center", dateTime(40, 9), dateTime(41, 17), 5);
		assertThat(editor.actionMessage()).hasText("Saved.");
		editor.publishButton().click();

		assertThat(editor.statusBadge()).hasText("PUBLISHED");
		CatalogPage visitor = new CatalogPage(sessions.page(Role.ANONYMOUS)).open().search(course.title());
		assertThat(visitor.card(course.title())).isVisible();
	}

	@Tag("known-bug") // WEB-BUG-008: de publieke detailpagina toont na het wijzigen nog de oude prijs
	@Test
	@DisplayName("Titel en prijs wijzigen is meteen zichtbaar op de publieke detailpagina")
	void editTitleAndPrice(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.paid().label("wijzigen"));
		String newTitle = course.title() + " gewijzigd";
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.titleInput().fill(newTitle);
		editor.priceInput().fill("75");
		editor.saveButton().click();
		assertThat(editor.actionMessage()).hasText("Saved.");

		CourseDetailPage detail = new CourseDetailPage(sessions.page(Role.ANONYMOUS)).open(course.id());
		assertThat(detail.title()).hasText(newTitle);
		assertThat(detail.price()).hasText("75 EUR");
	}

	@Test
	@DisplayName("Depubliceren haalt de cursus uit de catalogus en zet ze terug op DRAFT")
	void unpublishRemovesFromCatalog(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.paid().label("depubliceren"));
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.unpublishButton().click();

		assertThat(editor.statusBadge()).hasText("DRAFT");
		CatalogPage visitor = new CatalogPage(sessions.page(Role.ANONYMOUS)).open().search(course.title());
		assertThat(visitor.emptyMessage()).isVisible();
	}

	@Test
	@DisplayName("Annuleren zet de cursus op CANCELLED en haalt ze uit de catalogus")
	void cancelCourse(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseFactory.paid().label("annuleren"));
		page.onDialog(Dialog::accept);
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.cancelCourseButton().click();

		assertThat(editor.statusBadge()).hasText("CANCELLED");
		CatalogPage visitor = new CatalogPage(sessions.page(Role.ANONYMOUS)).open().search(course.title());
		assertThat(visitor.emptyMessage()).isVisible();
	}

	@Test
	@DisplayName("Verwijderen van een cursus zonder inschrijvingen verwijdert ze uit de lijst en de API")
	void deleteCourseWithoutSubscriptions(Page page, TestData data) {
		Course course = data.course(CourseFactory.paid().label("verwijderen"));
		page.onDialog(Dialog::accept);
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.deleteButton().click();

		AdminCoursesPage courses = new AdminCoursesPage(page);
		assertThat(courses.pageRoot()).isVisible();
		assertThat(courses.row(course.slug())).hasCount(0);
		Assertions.assertEquals(404, data.api().asAdmin("GET", "/api/admin/courses/" + course.id(), null).status());
	}

	@Test
	@DisplayName("Een cursus met een inschrijving kan niet verwijderd worden")
	void deleteCourseWithSubscriptionIsBlocked(Page page, TestData data) {
		Course course = data.course(CourseFactory.free().label("blokkade"));
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		page.onDialog(Dialog::accept);
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());

		editor.deleteButton().click();

		assertThat(editor.actionMessage()).isVisible();
		assertThat(editor.pageRoot()).isVisible();
		Assertions.assertEquals(200, data.api().asAdmin("GET", "/api/admin/courses/" + course.id(), null).status());
	}

	@Test
	@DisplayName("Een module toevoegen en verwijderen werkt en is zichtbaar op de publieke detailpagina")
	void addAndDeleteModule(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("modules beheren").modules());
		page.onDialog(Dialog::accept);
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());
		assertThat(editor.noModulesMessage()).isVisible();

		editor.addModule("Eerste module", "Uitleg", 1).addModule("Tweede module", "Meer uitleg", 2);

		assertThat(editor.moduleRows()).hasCount(2);
		CourseDetailPage detail = new CourseDetailPage(sessions.page(Role.ANONYMOUS)).open(course.id());
		assertThat(detail.modules()).containsText(new String[] {"Eerste module", "Tweede module"});

		editor.deleteModuleButton("Eerste module").click();

		assertThat(editor.moduleRows()).hasCount(1);
		assertThat(editor.moduleRow("Tweede module")).isVisible();
	}

	@Test
	@DisplayName("Een instructor toewijzen maakt de cursus zichtbaar onder My courses van die instructor")
	void assignInstructor(Page page, Sessions sessions, TestData data) {
		Course course = data.course(CourseBuilder.aCourse().label("toewijzen").withoutInstructor());
		AdminCourseEditPage editor = new AdminCourseEditPage(page).open(course.id());
		MyCoursesPage before = new MyCoursesPage(sessions.page(Role.INSTRUCTOR)).open();
		assertThat(before.row(course.title())).hasCount(0);

		editor.instructorCheckbox("Instructor Test").check();
		editor.saveButton().click();
		assertThat(editor.actionMessage()).hasText("Saved.");

		MyCoursesPage after = new MyCoursesPage(sessions.page(Role.INSTRUCTOR)).open();
		assertThat(after.row(course.title())).isVisible();
	}
}
