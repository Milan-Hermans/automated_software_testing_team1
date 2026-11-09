package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** "My courses" van een instructor: de cursussen waaraan hij is toegewezen, met links naar de beheerpagina's. */
public class MyCoursesPage extends BasePage {

	public MyCoursesPage(Page page) {
		super(page);
	}

	public MyCoursesPage open() {
		goTo("/my-courses");
		return this;
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^my-course-row-"));
	}

	public Locator row(String courseTitle) {
		return rows().filter(new Locator.FilterOptions().setHasText(courseTitle));
	}

	public Locator subscribersLink(String courseTitle) {
		return row(courseTitle).getByTestId(Pattern.compile("^my-course-subscribers-link-"));
	}

	public Locator attendanceLink(String courseTitle) {
		return row(courseTitle).getByTestId(Pattern.compile("^my-course-attendance-link-"));
	}

	public Locator examResultsLink(String courseTitle) {
		return row(courseTitle).getByTestId(Pattern.compile("^my-course-exam-results-link-"));
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-my-courses-message");
	}
}
