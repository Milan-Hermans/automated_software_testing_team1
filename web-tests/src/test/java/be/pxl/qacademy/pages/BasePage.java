package be.pxl.qacademy.pages;

import be.pxl.qacademy.config.TestConfig;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;

/**
 * Gemeenschappelijke basis: de navigatiebalk en het wachten tot de Angular-app (en de stille Keycloak-controle) klaar is.
 * Page objects geven locators en acties terug; assertions staan in de tests.
 */
public abstract class BasePage {

	protected final Page page;

	protected BasePage(Page page) {
		this.page = page;
	}

	public Page page() {
		return page;
	}

	/**
	 * Escapet tekst voor gebruik in een regex. Niet Pattern.quote(): dat geeft \Q...\E, en Playwright stuurt
	 * de regex door naar JavaScript, dat die syntax niet kent. De regex matcht dan nooit.
	 */
	public static String regexLiteral(String text) {
		return text.replaceAll("[\\\\^$.|?*+()\\[\\]{}/-]", "\\\\$0");
	}

	/** Volledige navigatie naar een pad van de app (herlaadt de app, Keycloak herkent de sessie via cookies). */
	protected void goTo(String path) {
		page.navigate(TestConfig.baseUrl() + path);
		waitForApp();
	}

	/** De app is klaar als de navigatiebalk "Log in" of "Log out" toont en we niet meer op Keycloak zitten. */
	public void waitForApp() {
		page.waitForURL(url -> !url.contains("/protocol/openid-connect/"));
		page.waitForLoadState(LoadState.NETWORKIDLE);
		loginButton().or(logoutButton()).waitFor();
	}

	// ---- navigatiebalk ----

	public Locator loginButton() {
		return page.getByTestId("login-button");
	}

	public Locator logoutButton() {
		return page.getByTestId("logout-button");
	}

	public Locator currentUsername() {
		return page.getByTestId("current-username");
	}

	public Locator navCatalog() {
		return page.getByTestId("nav-catalog-link");
	}

	public Locator navMySubscriptions() {
		return page.getByTestId("nav-my-subscriptions-link");
	}

	public Locator navMyExamResults() {
		return page.getByTestId("nav-my-exam-results-link");
	}

	public Locator navMyAttendance() {
		return page.getByTestId("nav-my-attendance-link");
	}

	public Locator navMyCertificates() {
		return page.getByTestId("nav-my-certificates-link");
	}

	public Locator navMyCourses() {
		return page.getByTestId("nav-my-courses-link");
	}

	public Locator navAdmin() {
		return page.getByTestId("nav-admin-link");
	}

	public Locator navAdminUsers() {
		return page.getByTestId("nav-admin-users-link");
	}

	public void logout() {
		logoutButton().click();
		loginButton().waitFor();
	}
}
