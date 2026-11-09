package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Startpagina van het beheer ("/admin"). */
public class AdminHomePage extends BasePage {

	public AdminHomePage(Page page) {
		super(page);
	}

	public AdminHomePage open() {
		goTo("/admin");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("admin-home-page");
	}

	public Locator coursesLink() {
		return page.getByTestId("admin-home-courses-link");
	}

	public Locator locationsLink() {
		return page.getByTestId("admin-home-locations-link");
	}

	public Locator usersLink() {
		return page.getByTestId("admin-home-users-link");
	}

	public Locator resetTestDataButton() {
		return page.getByTestId("reset-test-data-button");
	}
}
