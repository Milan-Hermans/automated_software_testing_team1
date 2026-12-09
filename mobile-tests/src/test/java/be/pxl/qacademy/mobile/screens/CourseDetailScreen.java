package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;

/** Detail van één cursus. Modules hebben test-id's module-item-1, module-item-2, ... */
public class CourseDetailScreen {

	public CourseDetailScreen waitUntilShown() {
		Waits.visible("detail-title");
		return this;
	}

	public String title() {
		return Waits.visible("detail-title").getText();
	}

	public String price() {
		return Waits.visible("detail-price").getText();
	}

	public String dates() {
		return Waits.visible("detail-dates").getText();
	}

	public String location() {
		return Waits.visible("detail-location").getText();
	}

	public String capacity() {
		return Waits.visible("detail-capacity").getText();
	}

	public String minAge() {
		return Gestures.scrollScreenDownTo("detail-min-age").getText();
	}

	public String description() {
		return Waits.visible("detail-description").getText();
	}

	/** Tekst van module n (1-based), bv. "1. HTTP & REST Refresher". Scrolt indien nodig. */
	public String module(int number) {
		return Gestures.scrollScreenDownTo("module-item-" + number).getText();
	}

	public boolean showsLoginToSubscribe() {
		return Gestures.scrollScreenDownTo("detail-login-to-subscribe").isDisplayed();
	}

	public boolean hasSubscribeButton() {
		return Waits.isPresent("detail-subscribe");
	}

	public void subscribe() {
		Gestures.scrollScreenDownTo("detail-subscribe").click();
	}

	/** Melding na Subscribe, bv. "You are subscribed." */
	public String subscribeResult() {
		return Waits.visible("subscribe-result").getText();
	}

	/** Bv. "Your subscription: Confirmed". */
	public String subscriptionStatus() {
		return Waits.visible("detail-subscription-status").getText();
	}

	public void back() {
		Waits.clickable("topbar-back").click();
	}
}
