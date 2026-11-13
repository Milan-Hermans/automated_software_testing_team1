package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** "My attendance" van een student: aanwezigheidsstatus per cursus. */
public class MyAttendancePage extends BasePage {

	public MyAttendancePage(Page page) {
		super(page);
	}

	public MyAttendancePage open() {
		goTo("/my-attendance");
		return this;
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^my-attendance-row-"));
	}

	public Locator row(String courseTitle) {
		return rows().filter(new Locator.FilterOptions().setHasText(courseTitle));
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-attendance-message");
	}
}
