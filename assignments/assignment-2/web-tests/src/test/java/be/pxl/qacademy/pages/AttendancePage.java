package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** Aanwezigheid registreren voor de bevestigde studenten van een cursus. */
public class AttendancePage extends BasePage {

	public AttendancePage(Page page) {
		super(page);
	}

	public AttendancePage open(String courseId) {
		goTo("/courses/" + courseId + "/attendance");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("course-attendance-page");
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^attendance-row-"));
	}

	public Locator row(String studentName) {
		return rows().filter(new Locator.FilterOptions().setHasText(studentName));
	}

	public Locator statusSelect(String studentName) {
		return row(studentName).getByTestId(Pattern.compile("^attendance-select-"));
	}

	public Locator saveButton() {
		return page.getByTestId("save-attendance-button");
	}

	public Locator savedMessage() {
		return page.getByTestId("save-attendance-message");
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-attendance-message");
	}

	/** Zet de status (PRESENT, ABSENT of EXCUSED) van een student; nog niet opgeslagen. */
	public AttendancePage mark(String studentName, String status) {
		statusSelect(studentName).selectOption(status);
		return this;
	}

	public AttendancePage save() {
		saveButton().click();
		return this;
	}
}
