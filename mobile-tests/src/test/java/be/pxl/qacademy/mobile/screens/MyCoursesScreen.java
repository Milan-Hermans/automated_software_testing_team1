package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;

/** My courses van een student: inschrijvingen met test-id's per slug (subscription-item-&lt;slug&gt;, ...-status-, ...-cancel-). */
public class MyCoursesScreen {

	private static final String LIST = "subscriptions-list";

	public MyCoursesScreen waitUntilShown() {
		Waits.visible(LIST);
		return this;
	}

	public boolean contains(String slug) {
		return Waits.isPresent("subscription-item-" + slug);
	}

	/** Wacht tot de inschrijving zichtbaar is (scrolt indien nodig) en geeft de status, bv. "Confirmed". */
	public String status(String slug) {
		return Gestures.scrollDownTo(LIST, "subscription-status-" + slug).getText();
	}

	public void pullToRefresh() {
		Gestures.pullToRefresh(LIST);
	}
}
