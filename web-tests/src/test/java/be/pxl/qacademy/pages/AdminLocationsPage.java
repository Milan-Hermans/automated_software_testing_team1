package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** Locaties beheren; verwijderen vraagt een tweede klik ter bevestiging. */
public class AdminLocationsPage extends BasePage {

	public AdminLocationsPage(Page page) {
		super(page);
	}

	public AdminLocationsPage open() {
		goTo("/admin/locations");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("admin-locations-page");
	}

	public Locator newLocationButton() {
		return page.getByTestId("new-location-button");
	}

	public Locator form() {
		return page.getByTestId("location-form");
	}

	public Locator nameInput() {
		return page.getByTestId("location-name-input");
	}

	public Locator addressInput() {
		return page.getByTestId("location-address-input");
	}

	public Locator cityInput() {
		return page.getByTestId("location-city-input");
	}

	public Locator countryInput() {
		return page.getByTestId("location-country-input");
	}

	public Locator roomCapacityInput() {
		return page.getByTestId("location-room-capacity-input");
	}

	public Locator saveButton() {
		return page.getByTestId("save-location-button");
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^admin-location-row-"));
	}

	public Locator row(String name) {
		return rows().filter(new Locator.FilterOptions().setHasText(name));
	}

	public Locator editButton(String name) {
		return row(name).getByTestId(Pattern.compile("^edit-location-button-"));
	}

	public Locator deleteButton(String name) {
		return row(name).getByTestId(Pattern.compile("^delete-location-button-"));
	}

	public Locator confirmDeleteButton(String name) {
		return row(name).getByTestId(Pattern.compile("^confirm-delete-location-button-"));
	}

	public AdminLocationsPage createLocation(String name, String address, String city, String country, int capacity) {
		newLocationButton().click();
		nameInput().fill(name);
		addressInput().fill(address);
		cityInput().fill(city);
		countryInput().fill(country);
		roomCapacityInput().fill(Integer.toString(capacity));
		saveButton().click();
		return this;
	}
}
