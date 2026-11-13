package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** Detailpagina van een cursus: gegevens, modules en de knop "Subscribe" voor studenten. */
public class CourseDetailPage extends BasePage {

	public CourseDetailPage(Page page) {
		super(page);
	}

	public CourseDetailPage open(String courseId) {
		goTo("/courses/" + courseId);
		return this;
	}

	public Locator title() {
		return page.getByTestId("course-title");
	}

	public Locator statusBadge() {
		return page.getByTestId("course-status-badge");
	}

	public Locator description() {
		return page.getByTestId("course-description");
	}

	public Locator price() {
		return page.getByTestId("course-price");
	}

	/** De waarde naast een label in de gegevenslijst, bv. "Location" of "Capacity policy". */
	public Locator detail(String label) {
		return page.locator("dt", new Page.LocatorOptions().setHasText(label)).locator("xpath=following-sibling::dd[1]");
	}

	public Locator modules() {
		return page.getByTestId(Pattern.compile("^module-item-"));
	}

	/** Foutmelding van de pagina zelf, bv. "Course not found." voor een geannuleerde of onbestaande cursus. */
	public Locator errorAlert() {
		return page.getByTestId("error-alert");
	}

	public Locator subscribeButton() {
		return page.getByTestId("subscribe-button");
	}

	public Locator subscribeSuccessAlert() {
		return page.getByTestId("subscribe-success-alert");
	}

	public Locator subscribeErrorAlert() {
		return page.getByTestId("subscribe-error-alert");
	}

	/** Alle meldingen (succes of fout) na het inschrijven. */
	public Locator subscribeAlerts() {
		return page.getByTestId(Pattern.compile("^subscribe-.*alert$"));
	}
}
