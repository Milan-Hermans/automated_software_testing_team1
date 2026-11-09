package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** Inschrijvingen van een cursus voor de instructor; e-mailadressen worden verborgen. */
public class SubscribersPage extends BasePage {

	public SubscribersPage(Page page) {
		super(page);
	}

	public SubscribersPage open(String courseId) {
		goTo("/courses/" + courseId + "/subscribers");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("course-subscribers-page");
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^subscriber-row-"));
	}

	public Locator row(String name) {
		return rows().filter(new Locator.FilterOptions().setHasText(name));
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-subscribers-message");
	}
}
