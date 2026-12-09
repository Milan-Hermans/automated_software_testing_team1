package be.pxl.qacademy.mobile.support;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Expliciete waits op test-id's. Nooit Thread.sleep. */
public final class Waits {

	public static final Duration DEFAULT = Duration.ofSeconds(15);

	private Waits() {
	}

	public static By testId(String id) {
		return AppiumBy.id(id);
	}

	public static WebElement visible(String id) {
		return visible(testId(id), DEFAULT);
	}

	public static WebElement visible(By locator, Duration timeout) {
		return new WebDriverWait(DriverFactory.driver(), timeout)
				.until(ExpectedConditions.visibilityOfElementLocated(locator));
	}

	public static WebElement clickable(String id) {
		return new WebDriverWait(DriverFactory.driver(), DEFAULT)
				.until(ExpectedConditions.elementToBeClickable(testId(id)));
	}

	public static void gone(String id) {
		new WebDriverWait(DriverFactory.driver(), DEFAULT)
				.until(ExpectedConditions.invisibilityOfElementLocated(testId(id)));
	}

	/** Wacht tot een van deze test-id's zichtbaar is en geeft dat element terug. */
	public static WebElement anyVisible(String... ids) {
		return new WebDriverWait(DriverFactory.driver(), DEFAULT).until(driver -> {
			for (String id : ids) {
				for (WebElement element : driver.findElements(testId(id))) {
					if (element.isDisplayed()) {
						return element;
					}
				}
			}
			return null;
		});
	}

	/** Wacht tot dit element niet meer in de UI-boom zit (bv. na het laden van een volgende pagina). */
	public static void stale(WebElement element) {
		new WebDriverWait(DriverFactory.driver(), DEFAULT).until(ExpectedConditions.stalenessOf(element));
	}

	/** Kijkt zonder te wachten of een element er nu staat. */
	public static boolean isPresent(String id) {
		return !DriverFactory.driver().findElements(testId(id)).isEmpty();
	}
}
