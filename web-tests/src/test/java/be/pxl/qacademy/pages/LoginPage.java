package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** De loginpagina van Keycloak (OpenID Connect), bereikt via de knop "Log in" in de app. */
public class LoginPage extends BasePage {

	public LoginPage(Page page) {
		super(page);
	}

	/** Opent de catalogus als bezoeker en klikt op "Log in"; wacht tot het Keycloak-formulier getoond wordt. */
	public LoginPage open() {
		goTo("/");
		loginButton().click();
		usernameInput().waitFor();
		return this;
	}

	public Locator usernameInput() {
		return page.locator("#username");
	}

	public Locator passwordInput() {
		return page.locator("#password");
	}

	public Locator signInButton() {
		return page.locator("#kc-login");
	}

	/** Foutmelding van Keycloak bij ongeldige gegevens. */
	/**
	 * Foutmelding van Keycloak: bij een verkeerd wachtwoord onder het gebruikersnaamveld, bij een uitgeschakeld account
	 * (sinds half november 2026) als melding bovenaan het formulier.
	 */
	public Locator errorMessage() {
		return page.locator("#input-error-username, .kc-feedback-text").first();
	}

	public void signIn(String username, String password) {
		usernameInput().fill(username);
		passwordInput().fill(password);
		signInButton().click();
	}

	/** Ingelogd en terug in de app. */
	public void signInAndWaitForApp(String username, String password) {
		signIn(username, password);
		logoutButton().waitFor();
	}
}
