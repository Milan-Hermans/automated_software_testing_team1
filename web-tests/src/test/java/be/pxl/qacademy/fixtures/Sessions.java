package be.pxl.qacademy.fixtures;

import be.pxl.qacademy.config.Role;
import be.pxl.qacademy.config.TestConfig;
import be.pxl.qacademy.pages.CatalogPage;
import be.pxl.qacademy.pages.LoginPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Browsersessies van één test, één per rol. Elke sessie is een eigen BrowserContext met de opgeslagen login van die rol,
 * zodat tests onafhankelijk zijn en meerdere rollen in één test (end-to-end) kunnen samenwerken.
 */
public final class Sessions {

	private final Map<Role, BrowserContext> contexts = new LinkedHashMap<>();
	private final Map<Role, Page> pages = new LinkedHashMap<>();

	/** De pagina van een rol; de eerste keer wordt de catalogus geopend en gewacht tot de app klaar is. */
	public Page page(Role role) {
		return pages.computeIfAbsent(role, this::openSession);
	}

	/** Logt een gebruiker zonder opgeslagen sessie (bv. net aangemaakt) in via de anonieme sessie en wacht tot de app klaar is. */
	public Page signInAs(String username) {
		Page page = page(Role.ANONYMOUS);
		new LoginPage(page).open().signInAndWaitForApp(username, TestConfig.password());
		return page;
	}

	private Page openSession(Role role) {
		Browser.NewContextOptions options = new Browser.NewContextOptions()
				.setViewportSize(1366, 900)
				.setLocale("en-US")
				// Zelfde tijdzone lokaal en in CI, anders verschuiven de getoonde uren
				.setTimezoneId("Europe/Brussels");
		if (!role.isAnonymous()) {
			options.setStorageState(BrowserHolder.storageState(role));
		}
		BrowserContext context = BrowserHolder.browser().newContext(options);
		context.setDefaultTimeout(15_000);
		if (!"off".equals(TestConfig.traceMode())) {
			context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
		}
		contexts.put(role, context);
		Page page = context.newPage();
		new CatalogPage(page).open();
		return page;
	}

	/** Sluit alle sessies. Bij falen (of trace=on) worden trace en screenshot bewaard in {@code dir}. */
	void close(boolean failed, Path dir) {
		boolean keep = failed && !"off".equals(TestConfig.traceMode()) || "on".equals(TestConfig.traceMode());
		contexts.forEach((role, context) -> {
			try {
				if (keep) {
					Files.createDirectories(dir);
					Page page = pages.get(role);
					if (failed && page != null && !page.isClosed()) {
						page.screenshot(new Page.ScreenshotOptions().setPath(dir.resolve(role.name() + ".png")).setFullPage(true));
					}
				}
				if (!"off".equals(TestConfig.traceMode())) {
					context.tracing().stop(keep
							? new Tracing.StopOptions().setPath(dir.resolve(role.name() + "-trace.zip"))
							: new Tracing.StopOptions());
				}
			} catch (Exception e) {
				System.err.println("Artifacts bewaren mislukt voor " + role + ": " + e.getMessage());
			} finally {
				context.close();
			}
		});
		contexts.clear();
		pages.clear();
	}
}
