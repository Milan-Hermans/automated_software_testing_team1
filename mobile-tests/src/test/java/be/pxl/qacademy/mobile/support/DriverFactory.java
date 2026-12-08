package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.TestConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Eén Appium-sessie voor de hele run (een sessie starten is traag).
 * Elk scenario begint toch vanuit een bekende toestand: zie {@link Hooks}.
 */
public final class DriverFactory {

	private static AndroidDriver driver;

	private DriverFactory() {
	}

	public static AndroidDriver driver() {
		if (driver == null) {
			driver = createDriver();
		}
		return driver;
	}

	public static boolean isStarted() {
		return driver != null;
	}

	public static void quit() {
		if (driver != null) {
			driver.quit();
			driver = null;
		}
	}

	private static AndroidDriver createDriver() {
		Path apk = TestConfig.appPath();
		if (!Files.exists(apk)) {
			throw new IllegalStateException("APK niet gevonden: " + apk + " (geef -Dapp.path=... mee)");
		}

		UiAutomator2Options options = new UiAutomator2Options()
				.setUdid(TestConfig.deviceUdid())
				.setApp(apk.toString())
				.setAppPackage(TestConfig.APP_PACKAGE)
				.setAppActivity(TestConfig.APP_ACTIVITY)
				.setNewCommandTimeout(Duration.ofMinutes(2))
				// Een vers opgestarte emulator (lokaal en in CI) heeft meer dan de standaard 30 s nodig voor de UiAutomator2-server.
				.setUiautomator2ServerLaunchTimeout(Duration.ofMinutes(2))
				.setUiautomator2ServerInstallTimeout(Duration.ofMinutes(2))
				.setAdbExecTimeout(Duration.ofMinutes(1));
		// Jetpack Compose: de test-id is gewoon "login-submit", zonder "be.qacademy.mobile:id/" ervoor.
		options.amend("appium:disableIdLocatorAutocompletion", true);

		try {
			// Geen implicit wait: de screens gebruiken expliciete waits (zie Waits).
			return new AndroidDriver(URI.create(TestConfig.appiumUrl()).toURL(), options);
		} catch (MalformedURLException e) {
			throw new IllegalArgumentException("Ongeldige appium.url: " + TestConfig.appiumUrl(), e);
		}
	}
}
