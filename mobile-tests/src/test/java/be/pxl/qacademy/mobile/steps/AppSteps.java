package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.support.Gestures;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppSteps {

	private final LoginScreen loginScreen = new LoginScreen();

	@Given("the app is freshly started")
	public void theAppIsFreshlyStarted() {
		// De Before-hook heeft de app al gewist en gestart; hier enkel wachten tot ze klaar is.
		loginScreen.waitUntilShown();
	}

	@Then("the login screen shows the title {string}")
	public void theLoginScreenShowsTheTitle(String title) {
		assertEquals(title, loginScreen.title());
	}

	@Then("I can scroll the catalog down to the Load more button")
	public void iCanScrollTheCatalogDownToTheLoadMoreButton() {
		assertTrue(Gestures.scrollDownTo("catalog-list", "catalog-load-more").isDisplayed());
	}

	@Then("the app version is shown")
	public void theAppVersionIsShown() {
		assertTrue(loginScreen.version().matches("Version \\d+\\.\\d+\\.\\d+"), loginScreen.version());
	}
}
