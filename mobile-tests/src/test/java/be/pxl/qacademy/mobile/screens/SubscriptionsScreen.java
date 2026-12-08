package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;

/** My courses van een student: inhoud van de lijst of de lege toestand. */
public class SubscriptionsScreen {

	private static final String LIST = "subscriptions-list";
	private static final String EMPTY = "subscriptions-empty";
	private static final String ITEM = "subscription-item-";

	public boolean shows(String slug) {
		return Gestures.scrollDownTo(LIST, ITEM + slug).isDisplayed();
	}

	public String emptyMessage() {
		return Waits.visible(EMPTY).getText();
	}
}
