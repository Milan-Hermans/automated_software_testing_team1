package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.DriverFactory;
import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Catalogus: zoeken, filters, lijst met cursuskaarten (test-id's per slug), Load more, foutmelding met Retry. */
public class CatalogScreen {

	private static final String LIST = "catalog-list";
	private static final String SEARCH = "catalog-search";
	private static final String SEARCH_BUTTON = "catalog-search-button";
	private static final String RESULT_COUNT = "catalog-result-count";
	private static final String LOAD_MORE = "catalog-load-more";
	private static final String END = "catalog-end";
	private static final String EMPTY = "catalog-empty";
	private static final String ERROR = "catalog-error";
	private static final String ERROR_RETRY = "catalog-error-retry";
	private static final String MORE_ERROR = "catalog-more-error";
	private static final String MORE_ERROR_RETRY = "catalog-more-error-retry";
	private static final String TITLE_PREFIX = "course-title-";
	/** Ruimer dan Waits.DEFAULT: op een CI-emulator duurt één scroll met controle 3 tot 4 seconden. */
	private static final Duration ERROR_TIMEOUT = Duration.ofSeconds(45);
	private static final Pattern COUNT = Pattern.compile("(\\d+) courses?");

	public CatalogScreen waitUntilShown() {
		Waits.visible(LIST);
		return this;
	}

	public void search(String text) {
		typeSearch(text);
		Waits.clickable(SEARCH_BUTTON).click();
	}

	/**
	 * Zoeken met de zoektoets van het toetsenbord in plaats van de knop (M9). De editor-actie gaat naar het veld met focus;
	 * daarom eerst wachten tot het zoekveld focus heeft en de tekst erin staat, anders gaat de actie soms verloren.
	 */
	public void searchWithKeyboard(String text) {
		typeSearch(text);
		new WebDriverWait(DriverFactory.driver(), Waits.DEFAULT).until(driver -> {
			WebElement field = driver.findElement(Waits.testId(SEARCH));
			return "true".equals(field.getAttribute("focused")) && field.getText().contains(text);
		});
		DriverFactory.driver().executeScript("mobile: performEditorAction", java.util.Map.of("action", "search"));
	}

	private static void typeSearch(String text) {
		WebElement field = Waits.clickable(SEARCH);
		field.click();
		field.clear();
		field.sendKeys(text);
	}

	/** Het totaal bovenaan, bv. "11 courses" → 11. Wacht tot de teller er staat. */
	public int totalCount() {
		Gestures.scrollToTop(LIST);
		String text = Waits.visible(RESULT_COUNT).getText();
		Matcher matcher = COUNT.matcher(text);
		if (!matcher.find()) {
			throw new IllegalStateException("Onverwachte teller: '" + text + "'");
		}
		return Integer.parseInt(matcher.group(1));
	}

	/** Wacht tot de kaart van deze cursus in de lijst staat (bv. na zoeken). */
	public void waitForCourse(String slug) {
		new WebDriverWait(DriverFactory.driver(), Waits.DEFAULT)
				.withMessage("De cursus '" + slug + "' staat niet in de lijst")
				.until(driver -> !driver.findElements(Waits.testId(TITLE_PREFIX + slug)).isEmpty());
	}

	public void openCourse(String slug) {
		Gestures.scrollDownTo(LIST, "course-open-" + slug).click();
	}

	/** Titels van de kaarten die nu in beeld zijn (Compose laadt enkel wat zichtbaar is). */
	public List<String> visibleTitles() {
		return DriverFactory.driver()
				.findElements(AppiumBy.androidUIAutomator("new UiSelector().resourceIdMatches(\"^" + TITLE_PREFIX + ".*\")"))
				.stream().map(WebElement::getText).toList();
	}

	/** Titels op de eerste pagina: scrolt tot Load more (of End of list) in beeld komt, zonder erop te klikken. */
	public Set<String> firstPageTitles() {
		Set<String> titles = new LinkedHashSet<>();
		for (int step = 0; step < 20; step++) {
			titles.addAll(visibleTitles());
			if (Waits.isPresent(LOAD_MORE) || Waits.isPresent(END)) {
				return titles;
			}
			Gestures.scroll(LIST, "down");
		}
		throw new IllegalStateException("Geen Load more of End of list gevonden op de eerste pagina");
	}

	/** Resultaat van {@link #loadAllPages()}: alle verschillende titels, en of één scherm ooit dezelfde titel twee keer toonde. */
	public record Paging(Set<String> titles, boolean duplicateOnScreen) {
	}

	/**
	 * Bladert tot "End of list": scrollt naar beneden, klikt telkens op Load more en verzamelt onderweg de titels.
	 * Een kaart zie je tijdens het scrollen meerdere keren; een dubbele kaart herkennen we aan dezelfde titel twee keer in beeld.
	 */
	public Paging loadAllPages() {
		Gestures.scrollToTop(LIST);
		Set<String> titles = new LinkedHashSet<>();
		boolean duplicateOnScreen = false;
		for (int step = 0; step < 100; step++) {
			List<String> onScreen = visibleTitles();
			duplicateOnScreen |= onScreen.size() != Set.copyOf(onScreen).size();
			titles.addAll(onScreen);
			if (Waits.isPresent(END)) {
				return new Paging(titles, duplicateOnScreen);
			}
			if (Waits.isPresent(LOAD_MORE)) {
				WebElement loadMore = Waits.clickable(LOAD_MORE);
				loadMore.click();
				// Wachten tot de volgende pagina er is (knop verdwijnt of verschuift), anders klikken we twee keer.
				Waits.stale(loadMore);
			} else {
				Gestures.scroll(LIST, "down");
			}
		}
		throw new IllegalStateException("Geen 'End of list' na 100 stappen");
	}

	public String endOfListText() {
		return Waits.visible(END).getText();
	}

	public String emptyMessage() {
		return Waits.visible(EMPTY).getText();
	}

	/**
	 * De foutmelding van de catalogus. Zonder geladen lijst staat ze bovenaan (catalog-error); is er al een lijst,
	 * dan toont de app ze onderaan die lijst (catalog-more-error), dus eerst naar beneden scrollen.
	 */
	public String errorMessage() {
		return errorElement(ERROR, MORE_ERROR).getText();
	}

	public void retry() {
		errorElement(ERROR_RETRY, MORE_ERROR_RETRY).click();
	}

	/** Bovenaan of onderaan de lijst: blijft kijken en naar beneden scrollen tot een van beide er is (de request moet eerst falen). */
	private static WebElement errorElement(String topId, String bottomId) {
		// Het toetsenbord bedekt na het zoeken het grootste deel van de lijst: eerst sluiten, anders zijn er veel meer scrolls nodig.
		if (DriverFactory.driver().isKeyboardShown()) {
			DriverFactory.driver().hideKeyboard();
		}
		WebDriverWait wait = new WebDriverWait(DriverFactory.driver(), ERROR_TIMEOUT);
		wait.withMessage("Geen foutmelding in de catalogus (" + topId + " of " + bottomId + ")");
		return wait.until(driver -> {
			for (String id : List.of(topId, bottomId)) {
				List<WebElement> found = driver.findElements(Waits.testId(id));
				if (!found.isEmpty()) {
					return found.get(0);
				}
			}
			if (Waits.isPresent(LIST)) {
				Gestures.scroll(LIST, "down");
			}
			return null;
		});
	}
}
