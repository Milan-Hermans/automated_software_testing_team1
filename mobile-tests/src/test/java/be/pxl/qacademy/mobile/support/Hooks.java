package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.TestConfig;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

public class Hooks {

	/** Systeemknop, dus wel met pakketnaam (disableIdLocatorAutocompletion zoekt exact wat hier staat). */
	private static final String ANR_WAIT_BUTTON = "android:id/aerr_wait";
	private static final String LOGIN_SUBMIT = "login-submit";
	/** Per poging: een koude start na het wissen van de app-data duurt op een CI-emulator soms lang. */
	private static final Duration APP_START_TIMEOUT = Duration.ofSeconds(20);
	private static final int START_ATTEMPTS = 3;

	private final TestData testData;

	/** PicoContainer geeft dezelfde TestData als aan de step-klassen van dit scenario. */
	public Hooks(TestData testData) {
		this.testData = testData;
	}

	/** Bekende begintoestand: netwerk aan, app-data gewist (dus uitgelogd), app vers gestart op het loginscherm. */
	@Before(order = 0)
	public void startFromKnownState() {
		Network.online();
		DriverFactory.driver().executeScript("mobile: clearApp", Map.of("appId", TestConfig.APP_PACKAGE));
		startAppUntilLoginShown();
	}

	/**
	 * Start de app en wacht op het loginscherm. Soms blijft Android na het wissen van de app-data op een leeg scherm
	 * met de launcher in focus; dan stoppen we de app en starten ze opnieuw (maximaal {@value #START_ATTEMPTS} keer).
	 */
	private static void startAppUntilLoginShown() {
		for (int attempt = 1; ; attempt++) {
			DriverFactory.driver().activateApp(TestConfig.APP_PACKAGE);
			try {
				waitUntilAppReady();
				return;
			} catch (TimeoutException e) {
				if (attempt == START_ATTEMPTS) {
					throw e;
				}
				DriverFactory.driver().terminateApp(TestConfig.APP_PACKAGE);
			}
		}
	}

	/**
	 * Wacht tot het loginscherm er staat. Vlak na het (her)starten heeft Android soms nog geen toegankelijke window, en dan
	 * faalt elke zoekopdracht met "waiting for the root AccessibilityNodeInfo". Die fout negeren we hier en we proberen opnieuw.
	 * Onderweg klikken we een "... isn't responding"-dialoog van Android (niet van onze app) weg met "Wait".
	 */
	private static void waitUntilAppReady() {
		new WebDriverWait(DriverFactory.driver(), APP_START_TIMEOUT)
				.pollingEvery(Duration.ofSeconds(1))
				.ignoring(WebDriverException.class)
				.until(driver -> {
					driver.findElements(Waits.testId(ANR_WAIT_BUTTON)).forEach(WebElement::click);
					return !driver.findElements(Waits.testId(LOGIN_SUBMIT)).isEmpty();
				});
	}

	/** Testdata van het scenario opruimen via de API, ook als het scenario faalde. Draait na afterScenario (lagere order = later). */
	@After(order = 0)
	public void cleanUpTestData() {
		testData.cleanUp();
	}

	/** Bij falen: screenshot en page source in het Cucumber-rapport. Netwerk altijd terug aan, ook na een falende netwerktest. */
	@After(order = 10)
	public void afterScenario(Scenario scenario) {
		if (!DriverFactory.isStarted()) {
			return;
		}
		try {
			if (scenario.isFailed()) {
				byte[] screenshot = DriverFactory.driver().getScreenshotAs(OutputType.BYTES);
				byte[] pageSource = pageSourceOrError();
				scenario.attach(screenshot, "image/png", "screenshot");
				scenario.attach(pageSource, "text/xml", "page source");
				saveToDisk(scenario, screenshot, pageSource);
			}
		} finally {
			Network.online();
		}
	}

	/** De page source, of de reden waarom ze niet op te vragen was: het screenshot mag daardoor niet verloren gaan. */
	private static byte[] pageSourceOrError() {
		try {
			return DriverFactory.driver().getPageSource().getBytes(StandardCharsets.UTF_8);
		} catch (WebDriverException e) {
			return ("<!-- page source niet beschikbaar: " + e.getMessage().lines().findFirst().orElse("") + " -->")
					.getBytes(StandardCharsets.UTF_8);
		}
	}

	/** Ook als losse bestanden in target/screenshots/, zodat de pipeline ze als artifact kan bewaren. */
	private static void saveToDisk(Scenario scenario, byte[] screenshot, byte[] pageSource) {
		String name = scenario.getName().replaceAll("[^A-Za-z0-9-]+", "_");
		try {
			Path dir = Files.createDirectories(Path.of("target", "screenshots"));
			Files.write(dir.resolve(name + ".png"), screenshot);
			Files.write(dir.resolve(name + ".xml"), pageSource);
		} catch (IOException e) {
			// Het rapport heeft de bijlagen al; een schrijffout mag de echte testfout niet verbergen.
			System.err.println("Kon screenshot niet bewaren: " + e.getMessage());
		}
	}

	@AfterAll
	public static void quitDriver() {
		DriverFactory.quit();
	}
}
