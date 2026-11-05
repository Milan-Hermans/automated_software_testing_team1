package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** Cursussen beheren: lijst en het formulier "New course". */
public class AdminCoursesPage extends BasePage {

	public AdminCoursesPage(Page page) {
		super(page);
	}

	public AdminCoursesPage open() {
		goTo("/admin/courses");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("admin-courses-page");
	}

	public Locator newCourseButton() {
		return page.getByTestId("new-course-button");
	}

	public Locator createForm() {
		return page.getByTestId("create-course-form");
	}

	public Locator titleInput() {
		return page.getByTestId("course-title-input");
	}

	public Locator slugInput() {
		return page.getByTestId("course-slug-input");
	}

	public Locator descriptionInput() {
		return page.getByTestId("course-description-input");
	}

	public Locator priceInput() {
		return page.getByTestId("course-price-input");
	}

	public Locator minAgeInput() {
		return page.getByTestId("course-min-age-input");
	}

	public Locator capacityPolicySelect() {
		return page.getByTestId("course-capacity-policy-select");
	}

	public Locator saveButton() {
		return page.getByTestId("save-course-button");
	}

	/** Foutmelding van de server na het bewaren, bv. een dubbele slug. */
	public Locator formError() {
		return page.getByTestId("form-error-alert");
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^admin-course-row-"));
	}

	public Locator row(String titleOrSlug) {
		return rows().filter(new Locator.FilterOptions().setHasText(titleOrSlug));
	}

	public void openEditor(String titleOrSlug) {
		row(titleOrSlug).getByTestId(Pattern.compile("^edit-course-link-")).click();
	}

	/** Opent het formulier, vult het in en bewaart. */
	public AdminCoursesPage createCourse(String title, String slug, String description, String price, String policy) {
		newCourseButton().click();
		titleInput().fill(title);
		slugInput().fill(slug);
		descriptionInput().fill(description);
		priceInput().fill(price);
		capacityPolicySelect().selectOption(policy);
		saveButton().click();
		return this;
	}
}
