package be.pxl.qacademy.tests.auth;

import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.pages.BasePage;
import be.pxl.qacademy.pages.CatalogPage;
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
		new CatalogPage(page).waitForApp();

		assertThat(page).hasURL(Pattern.compile("^" + BasePage.regexLiteral(TestConfig.baseUrl()) + "/?$"));
		assertThat(page.getByTestId("course-list-page")).isVisible();
	}

	/**
	 * Voor een anonieme bezoeker: opent {@code path} rechtstreeks en verwacht dat hij de pagina niet krijgt. Vroeger stuurde
	 * de app hem naar de catalogus; sinds half november 2026 meteen naar het loginformulier van Keycloak. Beide zijn
	 * "geen toegang": de catalogus met een Log in-knop, of het Keycloak-formulier.
	 */
	static void assertVisitorHasNoAccess(Page page, String path) {
		page.navigate(TestConfig.baseUrl() + path);

		assertThat(page.getByTestId("course-list-page").or(page.locator("#username"))).isVisible();
		assertThat(page.getByTestId("logout-button")).hasCount(0);
	}

	/** Opent {@code path} rechtstreeks en verwacht dat de pagina met dit testid getoond wordt. */
	static void assertPageShown(Page page, String path, String pageTestId) {
		page.navigate(TestConfig.baseUrl() + path);
		new CatalogPage(page).waitForApp();

		assertThat(page.getByTestId(pageTestId)).isVisible();
	}
}
