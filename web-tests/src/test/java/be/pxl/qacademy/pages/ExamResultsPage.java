package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

/** Het eindresultaat (score en geslaagd) van een student van de cursus registreren. */
public class ExamResultsPage extends BasePage {

	public ExamResultsPage(Page page) {
		super(page);
	}

	public ExamResultsPage open(String courseId) {
		goTo("/courses/" + courseId + "/exam-results");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("course-exam-results-page");
	}

	public Locator studentSelect() {
		return page.getByTestId("exam-result-student-select");
	}

	public Locator scoreInput() {
		return page.getByTestId("exam-result-score-input");
	}

	public Locator passedCheckbox() {
		return page.getByTestId("exam-result-passed-checkbox");
	}

	public Locator submitButton() {
		return page.getByTestId("submit-exam-result-button");
	}

	public Locator savedMessage() {
		return page.getByTestId("exam-result-save-message");
	}

	public Locator noSubscribersMessage() {
		return page.getByTestId("no-confirmed-subscribers-message");
	}

	public ExamResultsPage record(String studentName, int score, boolean passed) {
		studentSelect().selectOption(new SelectOption().setLabel(studentName));
		scoreInput().fill(Integer.toString(score));
		passedCheckbox().setChecked(passed);
		submitButton().click();
		return this;
	}
}
