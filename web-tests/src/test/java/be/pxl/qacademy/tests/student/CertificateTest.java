package be.pxl.qacademy.tests.student;

import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.Response;
import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.LoginAs;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.MyCertificatesPage;
import be.pxl.qacademy.pdf.CertificatePdf;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** US CE1: als geslaagde student zie ik mijn certificaat en download ik het als PDF; bij een niet-geslaagd examen is er geen certificaat. */
@WebTest
@Author("Niek")
@Tag("story-CE1")
@LoginAs(Role.STUDENT_FRESH)
class CertificateTest {

	private static CourseBuilder courseWithTwoModules() {
		return CourseBuilder.aCourse().label("certificaat").free().modules("Basis van testen", "Testautomatisatie");
	}

	@Test
	@DisplayName("Een geslaagde student ziet een certificaat met cursus, score, modules en instructor")
	void passedStudentSeesCertificate(Page page, TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 85, true);

		MyCertificatesPage certificates = new MyCertificatesPage(page).open();

		assertThat(certificates.card(course.title())).isVisible();
		assertThat(certificates.score(course.title())).containsText("85");
		assertThat(certificates.modules(course.title())).containsText("Basis van testen");
		assertThat(certificates.modules(course.title())).containsText("Testautomatisatie");
		assertThat(certificates.instructors(course.title())).containsText("Instructor Test");
	}

	@Test
	@DisplayName("De gedownloade PDF bevat naam, cursus, modules, instructor en score")
	void downloadedPdfContainsAllData(Page page, TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 85, true);
		MyCertificatesPage certificates = new MyCertificatesPage(page).open();

		Download download = certificates.downloadPdf(course.title());

		assertTrue(download.suggestedFilename().endsWith(".pdf"), "Bestandsnaam: " + download.suggestedFilename());
		CertificatePdf pdf = CertificatePdf.from(download);
		assertEquals(1, pdf.pages());
		String text = pdf.text();
		assertTrue(text.contains("Certificate of Completion"), text);
		assertTrue(text.contains("Student Fresh"), "studentnaam ontbreekt: " + text);
		assertTrue(text.contains(course.title()), "cursusnaam ontbreekt: " + text);
		assertTrue(text.contains("Basis van testen") && text.contains("Testautomatisatie"), "modules ontbreken: " + text);
		assertTrue(text.contains("Instructor Test"), "instructor ontbreekt: " + text);
		assertTrue(text.contains("Score: 85"), "score ontbreekt: " + text);
	}

	@Test
	@DisplayName("Een student die niet geslaagd is, ziet geen certificaat")
	void failedStudentHasNoCertificate(Page page, TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 30, false);

		MyCertificatesPage certificates = new MyCertificatesPage(page).open();

		assertThat(certificates.card(course.title())).hasCount(0);
	}

	@Test
	@DisplayName("Voor een niet-geslaagde student is het PDF-endpoint niet bereikbaar")
	void pdfEndpointIsClosedForFailedStudent(TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 30, false);

		Response response = data.api().asUser(Role.STUDENT_FRESH, "GET", "/api/certificates/me/" + course.id() + "/pdf", null);

		assertTrue(response.status() >= 400 && response.status() < 500, "Verwacht een 4xx, kreeg " + response.status());
	}

	@Test
	@DisplayName("Zonder examenresultaat is er geen certificaat")
	void noExamResultMeansNoCertificate(Page page, TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);

		MyCertificatesPage certificates = new MyCertificatesPage(page).open();

		assertThat(certificates.card(course.title())).hasCount(0);
	}

	@Test
	@DisplayName("Een gecorrigeerd resultaat (eerst gezakt, dan geslaagd) levert alsnog een certificaat op")
	void correctedResultCreatesCertificate(Page page, TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 40, false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 70, true);

		MyCertificatesPage certificates = new MyCertificatesPage(page).open();

		assertThat(certificates.card(course.title())).hasCount(1);
		assertThat(certificates.score(course.title())).containsText("70");
	}

	@Test
	@DisplayName("Een student kan het certificaat van een andere student niet downloaden")
	void cannotDownloadSomeoneElsesCertificate(TestData data) {
		Course course = data.course(courseWithTwoModules());
		data.api().subscribe(Role.STUDENT_FRESH, course.id(), false);
		data.api().recordExamResult(course.id(), Role.STUDENT_FRESH, 85, true);

		Response response = data.api().asUser(Role.STUDENT_SECOND, "GET", "/api/certificates/me/" + course.id() + "/pdf", null);

		assertTrue(response.status() >= 400 && response.status() < 500, "Verwacht een 4xx, kreeg " + response.status());
	}
}
