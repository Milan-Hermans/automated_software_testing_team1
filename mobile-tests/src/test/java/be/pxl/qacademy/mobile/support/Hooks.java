package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.TestConfig;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Hooks {

	/** Bekende begintoestand: netwerk aan, app-data gewist (dus uitgelogd), app vers gestart op het loginscherm. */
	@Before(order = 0)
	public void startFromKnownState() {
		Network.online();
		DriverFactory.driver().executeScript("mobile: clearApp", Map.of("appId", TestConfig.APP_PACKAGE));
		DriverFactory.driver().activateApp(TestConfig.APP_PACKAGE);
	}

	/** Bij falen: screenshot en page source in het Cucumber-rapport. Netwerk altijd terug aan, ook na een falende netwerktest. */
	@After
	public void afterScenario(Scenario scenario) {
		if (!DriverFactory.isStarted()) {
			return;
		}
		try {
			if (scenario.isFailed()) {
				byte[] screenshot = DriverFactory.driver().getScreenshotAs(OutputType.BYTES);
				byte[] pageSource = DriverFactory.driver().getPageSource().getBytes(StandardCharsets.UTF_8);
				scenario.attach(screenshot, "image/png", "screenshot");
				scenario.attach(pageSource, "text/xml", "page source");
				saveToDisk(scenario, screenshot, pageSource);
			}
		} finally {
			Network.online();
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
