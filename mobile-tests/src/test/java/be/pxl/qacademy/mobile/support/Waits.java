package be.pxl.qacademy.mobile.support;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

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

	/**
	 * Rijen in een lijst hebben test-id's als {@code attendance-title-<id>}. Wacht tot de rij met deze tekst er staat
	 * (rijen laden na de lijst) en geeft het achtervoegsel {@code <id>} terug, om de andere velden van die rij te vinden.
	 */
	public static String rowIdWithText(String prefix, String text) {
		return new WebDriverWait(DriverFactory.driver(), DEFAULT)
				.withMessage("Geen element " + prefix + "* met tekst '" + text + "'")
				.until(driver -> driver.findElements(byIdPrefix(prefix)).stream()
						.filter(element -> text.equals(element.getText()))
						.map(element -> element.getAttribute("resource-id").substring(prefix.length()))
						.findFirst().orElse(null));
	}

	/** Het eerste zichtbare element waarvan de test-id met {@code prefix} begint (bv. het enige formulier in een lijst). */
	public static WebElement visibleByPrefix(String prefix) {
		return visible(byIdPrefix(prefix), DEFAULT);
	}

	/** Het element waarvan de tekst met {@code text} begint, bv. "Saved: " na het downloaden. */
	public static WebElement visibleTextStartingWith(String text) {
		return visible(AppiumBy.androidUIAutomator("new UiSelector().textStartsWith(\"" + text + "\")"), DEFAULT);
	}

	/** Wacht tot dit element precies {@code expected} toont; false na de timeout. */
	public static boolean hasText(WebElement element, String expected, Duration timeout) {
		try {
			new WebDriverWait(DriverFactory.driver(), timeout).until(driver -> expected.equals(element.getText()));
			return true;
		} catch (TimeoutException e) {
			return false;
		}
	}

	/**
	 * Wacht tot een element met een van deze test-id-voorvoegsels precies {@code expected} toont (bv. een melding die
	 * een vorige foutmelding vervangt). Geeft {@code expected} terug, of na de timeout de teksten die er wel stonden,
	 * zodat de assertie in de stap een duidelijke fout geeft.
	 */
	public static String textByPrefix(String expected, String... prefixes) {
		List<String> seen = new ArrayList<>();
		try {
			return new WebDriverWait(DriverFactory.driver(), DEFAULT).until(driver -> {
				seen.clear();
				for (String prefix : prefixes) {
					for (WebElement element : driver.findElements(byIdPrefix(prefix))) {
						seen.add(element.getText());
					}
				}
				return seen.contains(expected) ? expected : null;
			});
		} catch (TimeoutException e) {
			return String.join(" | ", seen);
		}
	}

	private static By byIdPrefix(String prefix) {
		return AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"^" + prefix + ".*\")");
	}

	/** Kijkt zonder te wachten of een element er nu staat. */
	public static boolean isPresent(String id) {
		return !DriverFactory.driver().findElements(testId(id)).isEmpty();
	}
}
