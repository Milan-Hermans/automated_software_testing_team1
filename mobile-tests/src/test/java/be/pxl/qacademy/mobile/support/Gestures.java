package be.pxl.qacademy.mobile.support;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;

import java.util.Map;

/**
 * Gebaren via de UiAutomator2-driver ("mobile: scrollGesture", "mobile: dragGesture").
 * Werkt met Jetpack Compose-lijsten (LazyColumn), waar UiScrollable niet altijd een scrollbare node vindt.
 */
public final class Gestures {

	/**
	 * Bovengrens voor het aantal vegen. Normaal stopt scrollen eerder, zodra het scherm niet meer verandert (einde van de
	 * lijst). Ruim gekozen: de vaste testaccounts hebben tientallen oude inschrijvingen van eerdere runs.
	 */
	private static final int MAX_SCROLLS = 60;

	private Gestures() {
	}

	/**
	 * Scrolt de container naar beneden tot het element met deze test-id zichtbaar is.
	 * Stopt als het scherm na een veeg niet meer verandert: dan staat de lijst onderaan.
	 */
	public static WebElement scrollDownTo(String containerTestId, String targetTestId) {
		for (int i = 0; i <= MAX_SCROLLS; i++) {
			if (Waits.isPresent(targetTestId)) {
				return DriverFactory.driver().findElement(Waits.testId(targetTestId));
			}
			if (!scrollMoved(containerTestId, "down")) {
				break;
			}
		}
		if (Waits.isPresent(targetTestId)) {
			return DriverFactory.driver().findElement(Waits.testId(targetTestId));
		}
		throw new NoSuchElementException("Element '" + targetTestId + "' niet gevonden na scrollen in '" + containerTestId + "'");
	}

	/** Scrolt de container helemaal naar boven: blijft vegen tot het scherm niet meer verandert. */
	public static void scrollToTop(String containerTestId) {
		for (int i = 0; i < MAX_SCROLLS && scrollMoved(containerTestId, "up"); i++) {
			// scrollMoved() doet het werk
		}
	}

	/**
	 * Eén veeg; true als het scherm daarna anders is. De returnwaarde van "mobile: scrollGesture" ("kan nog verder")
	 * is bij Compose-lijsten onbetrouwbaar: hij is soms false terwijl er nog inhoud is. Daarom vergelijken we de UI zelf.
	 */
	private static boolean scrollMoved(String containerTestId, String direction) {
		String before = DriverFactory.driver().getPageSource();
		scroll(containerTestId, direction);
		return !before.equals(DriverFactory.driver().getPageSource());
	}

	/**
	 * Pull-to-refresh: lijst eerst bovenaan, dan van net onder de bovenrand tot ver naar beneden slepen.
	 * Een gewone scroll naar boven triggert geen refresh als de lijst al bovenaan staat; een trage drag wel.
	 */
	public static void pullToRefresh(String containerTestId) {
		scrollToTop(containerTestId);
		Rectangle box = Waits.visible(containerTestId).getRect();
		int x = box.getX() + box.getWidth() / 2;
		int startY = box.getY() + box.getHeight() / 10;
		int endY = box.getY() + box.getHeight() * 7 / 10;
		DriverFactory.driver().executeScript("mobile: dragGesture",
				Map.of("startX", x, "startY", startY, "endX", x, "endY", endY, "speed", 1500));
	}

	/**
	 * Scrolt het scherm (middelste deel, tussen topbalk en tabbalk) naar beneden tot het element zichtbaar is.
	 * Voor schermen zonder lijst-test-id, zoals het cursusdetail.
	 */
	public static WebElement scrollScreenDownTo(String targetTestId) {
		Dimension size = DriverFactory.driver().manage().window().getSize();
		Map<String, Object> area = Map.of("left", size.getWidth() / 10, "top", size.getHeight() / 5,
				"width", size.getWidth() * 8 / 10, "height", size.getHeight() * 3 / 5, "direction", "down", "percent", 0.75);
		for (int i = 0; i <= MAX_SCROLLS && !Waits.isPresent(targetTestId); i++) {
			String before = DriverFactory.driver().getPageSource();
			DriverFactory.driver().executeScript("mobile: scrollGesture", area);
			if (before.equals(DriverFactory.driver().getPageSource())) {
				break;
			}
		}
		return Waits.visible(targetTestId);
	}

	/** Eén veeg in de container. De returnwaarde van de driver ("kan nog verder") is bij Compose niet betrouwbaar; zie scrollMoved. */
	public static boolean scroll(String containerTestId, String direction) {
		RemoteWebElement container = (RemoteWebElement) Waits.visible(containerTestId);
		Object canScrollMore = DriverFactory.driver().executeScript("mobile: scrollGesture",
				Map.of("elementId", container.getId(), "direction", direction, "percent", 0.75));
		return Boolean.TRUE.equals(canScrollMore);
	}
}
