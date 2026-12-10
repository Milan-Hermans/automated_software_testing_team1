package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** De publieke cursuscatalogus op "/" met filters en paginering (12 kaarten per pagina). */
public class CatalogPage extends BasePage {

	public CatalogPage(Page page) {
		super(page);
	}

	public CatalogPage open() {
		goTo("/");
		return this;
	}

	// ---- filters ----

	public Locator listPage() {
		return page.getByTestId("course-list-page");
	}

	public Locator searchInput() {
		return page.getByTestId("filter-q-input");
	}

	public Locator minPriceInput() {
		return page.getByTestId("filter-min-price-input");
	}

	public Locator maxPriceInput() {
		return page.getByTestId("filter-max-price-input");
	}

	public Locator ageInput() {
		return page.getByTestId("filter-age-input");
	}

	public Locator freeCheckbox() {
		return page.getByTestId("filter-free-checkbox");
	}

	public Locator upcomingCheckbox() {
		return page.getByTestId("filter-upcoming-checkbox");
	}

	public Locator applyButton() {
		return page.getByTestId("apply-filters-button");
	}

	public Locator clearButton() {
		return page.getByTestId("clear-filters-button");
	}

	public CatalogPage search(String text) {
		searchInput().fill(text);
		applyButton().click();
		return this;
	}

	/** Vult de tekstfilters in (null of "" laat een veld leeg) en klikt op Search. Checkboxes blijven ongemoeid. */
	public CatalogPage filter(String text, String minPrice, String maxPrice, String age) {
		searchInput().fill(text == null ? "" : text);
		minPriceInput().fill(minPrice == null ? "" : minPrice);
		maxPriceInput().fill(maxPrice == null ? "" : maxPrice);
		ageInput().fill(age == null ? "" : age);
		applyButton().click();
		return this;
	}

	// ---- resultaten ----

	/** Alle kaarten op de huidige pagina. */
	public Locator cards() {
		return page.getByTestId("course-card-list").locator(".card");
	}

	public Locator cardTitles() {
		return page.getByTestId(Pattern.compile("^course-card-title-"));
	}

	/** De kaart van een cursus met deze titel (substring). */
	public Locator card(String title) {
		return cards().filter(new Locator.FilterOptions().setHasText(title));
	}

	public Locator cardPrice(String title) {
		return card(title).getByTestId(Pattern.compile("^course-card-price-"));
	}

	public void openCourse(String title) {
		card(title).getByTestId(Pattern.compile("^course-card-title-")).click();
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-catalog-message");
	}

	public Locator errorAlert() {
		return page.getByTestId("error-alert");
	}

	// ---- paginering ----

	public Locator pagination() {
		return page.getByTestId("catalog-pagination");
	}

	public Locator pageButton(int zeroBasedIndex) {
		return page.getByTestId("page-button-" + zeroBasedIndex);
	}
}
