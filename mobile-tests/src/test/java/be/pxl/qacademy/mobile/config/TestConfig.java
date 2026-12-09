package be.pxl.qacademy.mobile.config;

import java.nio.file.Path;

/** Alle instellingen komen uit system properties (zie pom.xml); enkel het wachtwoord uit -Dqacademy.password of env QACADEMY_PASSWORD. */
public final class TestConfig {

	public static final String APP_PACKAGE = "be.qacademy.mobile";
	public static final String APP_ACTIVITY = ".MainActivity";

	/** Keycloak-client met direct access grants, enkel voor de API-setup van tests. */
	public static final String TOKEN_CLIENT_ID = "qacademy-test-tools";

	private TestConfig() {
	}

	public static String appiumUrl() {
		return System.getProperty("appium.url", "http://127.0.0.1:4723");
	}

	public static String deviceUdid() {
		return System.getProperty("device.udid", "emulator-5554");
	}

	public static Path appPath() {
		return Path.of(System.getProperty("app.path", "apk/qacademy-team1.apk")).toAbsolutePath().normalize();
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
