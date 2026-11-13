package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

import java.util.regex.Pattern;

/** Een cursus wijzigen, publiceren, annuleren of verwijderen, en haar modules beheren. */
public class AdminCourseEditPage extends BasePage {

	public AdminCourseEditPage(Page page) {
		super(page);
	}

	public AdminCourseEditPage open(String courseId) {
		goTo("/admin/courses/" + courseId + "/edit");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("admin-course-edit-page");
	}

	public Locator statusBadge() {
		return page.getByTestId("course-status-badge");
	}

	public Locator publishButton() {
		return page.getByTestId("publish-course-button");
	}

	public Locator unpublishButton() {
		return page.getByTestId("unpublish-course-button");
	}

	public Locator cancelCourseButton() {
		return page.getByTestId("cancel-course-button");
	}

	public Locator deleteButton() {
		return page.getByTestId("delete-course-button");
	}

	/** Bevestiging of fout na een actie, bv. "Saved.". */
	public Locator actionMessage() {
		return page.getByTestId("action-message");
	}

	// ---- velden ----

	public Locator titleInput() {
		return page.getByTestId("course-title-input");
	}

	public Locator priceInput() {
		return page.getByTestId("course-price-input");
	}

	public Locator locationSelect() {
		return page.getByTestId("course-location-select");
	}

	public Locator startInput() {
		return page.getByTestId("course-start-input");
	}

	public Locator endInput() {
		return page.getByTestId("course-end-input");
	}

	public Locator maxSubscribersInput() {
		return page.getByTestId("course-max-subscribers-input");
	}

	public Locator capacityPolicySelect() {
		return page.getByTestId("course-capacity-policy-select");
	}

	/** Vinkvakje van een instructor op naam (bv. "Instructor Test"). */
	public Locator instructorCheckbox(String name) {
		// De checkbox staat naast de label (label for=...), niet erin.
		return page.getByLabel(name, new Page.GetByLabelOptions().setExact(true));
	}

	public Locator saveButton() {
		return page.getByTestId("save-course-edit-button");
	}

	/** Plant de cursus in (locatie op naam, datums als "yyyy-MM-ddTHH:mm") en bewaart. */
	public AdminCourseEditPage schedule(String locationName, String start, String end, int maxSubscribers) {
		// De optie toont "naam (stad)", bv. "Antwerp Training Center (Antwerp)": zoek de volledige label op naam.
		String label = locationSelect().locator("option")
				.filter(new Locator.FilterOptions().setHasText(locationName)).first().textContent().trim();
		locationSelect().selectOption(new SelectOption().setLabel(label));
		startInput().fill(start);
		endInput().fill(end);
		maxSubscribersInput().fill(Integer.toString(maxSubscribers));
		saveButton().click();
		return this;
	}

	// ---- modules ----

	public Locator moduleRows() {
		return page.getByTestId(Pattern.compile("^admin-module-row-"));
	}

	public Locator moduleRow(String title) {
		return moduleRows().filter(new Locator.FilterOptions().setHasText(title));
	}

	public Locator noModulesMessage() {
		return page.getByTestId("no-modules-message");
	}

	public Locator addModuleButton() {
		return page.getByTestId("add-module-button");
	}

	public Locator moduleTitleInput() {
		return page.getByTestId("module-title-input");
	}

	public Locator moduleDescriptionInput() {
		return page.getByTestId("module-description-input");
	}

	public Locator moduleSequenceInput() {
		return page.getByTestId("module-sequence-input");
	}

	public Locator saveModuleButton() {
		return page.getByTestId("save-module-button");
	}

	public AdminCourseEditPage addModule(String title, String description, int sequence) {
		addModuleButton().click();
		moduleTitleInput().fill(title);
		moduleDescriptionInput().fill(description);
		moduleSequenceInput().fill(Integer.toString(sequence));
		saveModuleButton().click();
		return this;
	}

	public Locator deleteModuleButton(String title) {
		return moduleRow(title).getByTestId(Pattern.compile("^delete-module-button-"));
	}
}
