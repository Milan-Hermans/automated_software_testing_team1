package be.pxl.qacademy.pages;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** "My certificates": één kaart per geslaagde cursus, met PDF-download. */
public class MyCertificatesPage extends BasePage {

	public MyCertificatesPage(Page page) {
		super(page);
	}

	public MyCertificatesPage open() {
		goTo("/my-certificates");
		return this;
	}

	public Locator cards() {
		return page.getByTestId(Pattern.compile("^certificate-card-"));
	}

	public Locator card(String courseTitle) {
		return cards().filter(new Locator.FilterOptions().setHasText(courseTitle));
	}

	public Locator score(String courseTitle) {
		return card(courseTitle).getByTestId(Pattern.compile("^certificate-score-"));
	}

	public Locator modules(String courseTitle) {
		return card(courseTitle).getByTestId(Pattern.compile("^certificate-modules-"));
	}

	public Locator instructors(String courseTitle) {
		return card(courseTitle).getByTestId(Pattern.compile("^certificate-instructors-"));
	}

	public Locator downloadButton(String courseTitle) {
		return card(courseTitle).getByTestId(Pattern.compile("^certificate-download-"));
	}

	public Download downloadPdf(String courseTitle) {
		return page.waitForDownload(() -> downloadButton(courseTitle).click());
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-certificates-message");
	}
}
