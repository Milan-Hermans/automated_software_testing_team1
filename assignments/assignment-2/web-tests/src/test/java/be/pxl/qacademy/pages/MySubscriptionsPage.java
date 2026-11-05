package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** "My subscriptions" van een student: status, betalen en annuleren per inschrijving. */
public class MySubscriptionsPage extends BasePage {

	public MySubscriptionsPage(Page page) {
		super(page);
	}

	public MySubscriptionsPage open() {
		goTo("/my-subscriptions");
		return this;
	}

	public Locator items() {
		return page.getByTestId(Pattern.compile("^subscription-item-"));
	}

	/** De inschrijving voor een cursus met deze titel (substring). */
	public Locator item(String courseTitle) {
		return items().filter(new Locator.FilterOptions().setHasText(courseTitle));
	}

	public Locator status(String courseTitle) {
		return item(courseTitle).getByTestId(Pattern.compile("^subscription-status-"));
	}

	public Locator payWithCardButton(String courseTitle) {
		return item(courseTitle).getByTestId(Pattern.compile("^pay-external-button-"));
	}

	public Locator payWithWalletButton(String courseTitle) {
		return item(courseTitle).getByTestId(Pattern.compile("^pay-wallet-button-"));
	}

	public Locator cancelButton(String courseTitle) {
		return item(courseTitle).getByTestId(Pattern.compile("^cancel-subscription-button-"));
	}

	public Locator message(String courseTitle) {
		return item(courseTitle).getByTestId(Pattern.compile("^subscription-message-"));
	}

	public Locator emptyMessage() {
		return page.getByTestId("empty-subscriptions-message");
	}
}
