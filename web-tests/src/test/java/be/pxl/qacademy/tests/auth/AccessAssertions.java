package be.pxl.qacademy.tests.auth;

import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.pages.BasePage;
import be.pxl.qacademy.pages.CatalogPage;
import be.pxl.qacademy.pages.LoginPage;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Gedeelde assertie voor de autorisatietests: een verboden pad stuurt door naar de catalogus. */
final class AccessAssertions {

	private AccessAssertions() {
	}

	/** Opent {@code path} rechtstreeks en verwacht dat de app de gebruiker naar de catalogus ("/") terugstuurt. */
	static void assertRedirectedToCatalog(Page page, String path) {
		page.navigate(TestConfig.baseUrl() + path);
		CatalogPage catalog = new CatalogPage(page);
		catalog.waitForApp();

		assertThat(page).hasURL(Pattern.compile("^" + BasePage.regexLiteral(TestConfig.baseUrl()) + "/?$"));
		assertThat(catalog.listPage()).isVisible();
	}

	/**
	 * Opent {@code path} rechtstreeks en controleert enkel de weigering zelf: de gebruiker blijft niet op {@code path}
	 * en de beschermde pagina (test-id {@code pageTestId}, leeg als de pagina er geen heeft) wordt niet getoond.
	 * Wat de app na de weigering toont, controleert {@link #assertRedirectedToCatalog} (WEB-BUG-007: lege pagina in
	 * plaats van de catalogus). Zo blijft de autorisatie per rol ook in de stabiele suite gedekt.
	 */
	static void assertAccessDenied(Page page, String path, String pageTestId) {
		page.navigate(TestConfig.baseUrl() + path);
		new CatalogPage(page).waitForApp();

		assertThat(page).not().hasURL(Pattern.compile(BasePage.regexLiteral(path) + "/?$"));
		if (pageTestId != null && !pageTestId.isBlank()) {
			assertThat(page.getByTestId(pageTestId)).hasCount(0);
		}
	}

	/**
	 * Voor een anonieme bezoeker: opent {@code path} rechtstreeks en verwacht dat hij de pagina niet krijgt. Vroeger stuurde
	 * de app hem naar de catalogus; sinds half november 2026 meteen naar het loginformulier van Keycloak. Beide zijn
	 * "geen toegang": de catalogus met een Log in-knop, of het Keycloak-formulier.
	 */
	static void assertVisitorHasNoAccess(Page page, String path) {
		page.navigate(TestConfig.baseUrl() + path);

		CatalogPage catalog = new CatalogPage(page);
		assertThat(catalog.listPage().or(new LoginPage(page).usernameInput())).isVisible();
		assertThat(catalog.logoutButton()).hasCount(0);
	}

	/** Opent {@code path} rechtstreeks en verwacht dat de pagina met dit testid getoond wordt. */
	static void assertPageShown(Page page, String path, String pageTestId) {
		page.navigate(TestConfig.baseUrl() + path);
		new CatalogPage(page).waitForApp();

		assertThat(page.getByTestId(pageTestId)).isVisible();
	}
}
