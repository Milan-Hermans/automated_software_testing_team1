package be.pxl.qacademy.config;

/** Alle instellingen komen uit system properties (zie pom.xml); enkel het wachtwoord uit -Dqacademy.password of env QACADEMY_PASSWORD. */
public final class TestConfig {

	/** Keycloak-client met direct access grants, enkel voor de API-setup van tests. */
	public static final String TOKEN_CLIENT_ID = "qacademy-test-tools";

	private TestConfig() {
	}

	public static String baseUrl() {
		return stripTrailingSlash(System.getProperty("base.url", "https://qacademya.duckdns.org"));
	}

	public static String keycloakUrl() {
		return stripTrailingSlash(System.getProperty("keycloak.url", "https://qacademy-auth.duckdns.org/realms/qacademy"));
	}

	public static String tokenUrl() {
		return keycloakUrl() + "/protocol/openid-connect/token";
	}

	public static String browserType() {
		return System.getProperty("browser.type", "chromium");
	}

	public static boolean isWebKit() {
		return "webkit".equals(browserType());
	}

	/** Reden om een test in WebKit over te slaan: zie "Browsers (browser-matrix)" in web-tests/README.md. */
	public static final String WEBKIT_DRIVER_CRASH = "Overgeslagen in WebKit: na een login via Keycloak en de navigatie naar "
			+ "/my-subscriptions valt het Playwright-driverproces in CI weg (pipe closed), ook in de herkansing. In Chromium en Firefox slaagt deze test.";

	public static boolean headless() {
		return Boolean.parseBoolean(System.getProperty("headless", "true"));
	}

	/** on | off | retain-on-failure (standaard). */
	public static String traceMode() {
		return System.getProperty("trace", "retain-on-failure");
	}

	/** Het wachtwoord van de testaccounts staat nooit in de repository. */
	public static String password() {
		String value = System.getProperty("qacademy.password");
		if (value == null || value.isBlank()) {
			value = System.getenv("QACADEMY_PASSWORD");
		}
		if (value == null || value.isBlank()) {
			throw new IllegalStateException(
					"Wachtwoord van de testaccounts ontbreekt: zet env QACADEMY_PASSWORD of geef -Dqacademy.password=... mee.");
		}
		return value;
	}

	private static String stripTrailingSlash(String url) {
		return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
	}
}
