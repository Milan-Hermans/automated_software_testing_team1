package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** "My exam results" van een student: score en geslaagd/niet geslaagd per cursus. */
public class MyExamResultsPage extends BasePage {

	public MyExamResultsPage(Page page) {
		super(page);
	}

	public MyExamResultsPage open() {
		goTo("/my-exam-results");
		return this;
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^exam-result-row-"));
	}

	public Locator row(String courseTitle) {
		return rows().filter(new Locator.FilterOptions().setHasText(courseTitle));
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-exam-results-message");
	}
}
