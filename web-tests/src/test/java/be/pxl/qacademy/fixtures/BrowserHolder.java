package be.pxl.qacademy.fixtures;

import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.pages.LoginPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Eén Playwright en één browser per JVM, en één keer inloggen per rol (de opgeslagen login wordt hergebruikt door alle tests). */
final class BrowserHolder {

	private static Playwright playwright;
	private static Browser browser;
	private static boolean shutdownHookAdded;
	private static final Map<Role, String> STORAGE_STATES = new ConcurrentHashMap<>();

	private BrowserHolder() {
	}

	static synchronized Browser browser() {
		if (browser == null) {
			playwright = Playwright.create();
			PlaywrightAssertions.setDefaultAssertionTimeout(10_000);
			BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(TestConfig.headless());
			String type = TestConfig.browserType();
			BrowserType browserType = switch (type) {
				case "firefox" -> playwright.firefox();
				case "webkit" -> playwright.webkit();
				case "chrome" -> {
					options.setChannel("chrome");
					yield playwright.chromium();
				}
				default -> playwright.chromium();
			};
			browser = browserType.launch(options);
			if (!shutdownHookAdded) {
				Runtime.getRuntime().addShutdownHook(new Thread(BrowserHolder::closeQuietly));
				shutdownHookAdded = true;
			}
		}
		return browser;
	}

	/**
	 * Een nieuwe browsercontext. Is de browser of het Playwright-driverproces weggevallen (in CI soms bij WebKit:
	 * "pipe closed"), dan starten we beide opnieuw. Zonder dat zou elke volgende test in deze JVM falen met
	 * "Playwright connection closed"; nu faalt enkel de test die bezig was (en krijgt die in CI zijn retry).
	 */
	static synchronized BrowserContext newContext(Browser.NewContextOptions options) {
		try {
			return browser().newContext(options);
		} catch (PlaywrightException e) {
			if (!connectionLost(e)) {
				throw e;
			}
			System.err.println("Browser of Playwright-driver is weggevallen (" + e.getMessage() + "); opnieuw starten.");
			closeQuietly();
			return browser().newContext(options);
		}
	}

	private static boolean connectionLost(PlaywrightException e) {
		String message = String.valueOf(e.getMessage());
		return message.contains("connection closed") || message.contains("pipe closed")
				|| message.contains("Browser closed") || message.contains("Target closed") || message.contains("has been closed");
	}

	private static synchronized void closeQuietly() {
		try {
			if (browser != null) {
				browser.close();
			}
		} catch (RuntimeException ignored) {
			// al weg
		}
		try {
			if (playwright != null) {
				playwright.close();
			}
		} catch (RuntimeException ignored) {
			// al weg
		}
		browser = null;
		playwright = null;
	}

	/** De login van een rol als Playwright storageState (cookies + local storage); eenmalig via de echte Keycloak-login. */
	static String storageState(Role role) {
		return STORAGE_STATES.computeIfAbsent(role, r -> {
			BrowserContext context = newContext(new Browser.NewContextOptions().setViewportSize(1366, 900));
			try {
				context.setDefaultTimeout(30_000);
				Page page = context.newPage();
				new LoginPage(page).open().signInAndWaitForApp(r.username(), TestConfig.password());
				return context.storageState();
			} finally {
				context.close();
			}
		});
	}
}
