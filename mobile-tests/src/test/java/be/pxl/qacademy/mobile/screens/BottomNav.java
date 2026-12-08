package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;

import java.util.Arrays;
import java.util.List;

/** De tabbalk onderaan na het inloggen. Welke tabs er staan, hangt af van de rol (M24, M29). */
public class BottomNav {

	public enum Tab {
		CATALOG("nav-catalog", "Catalog"),
		MY_COURSES_STUDENT("nav-subscriptions", "My courses"),
		MY_COURSES_INSTRUCTOR("nav-instructor-courses", "My courses"),
		PROGRESS("nav-progress", "Progress"),
		PROFILE("nav-profile", "Profile");

		private final String testId;
		private final String label;

		Tab(String testId, String label) {
			this.testId = testId;
			this.label = label;
		}

		public String testId() {
			return testId;
		}

		public String label() {
			return label;
		}
	}

	public void open(Tab tab) {
		Waits.clickable(tab.testId()).click();
	}

	/** De tabs die nu zichtbaar zijn, in de volgorde van de enum. */
	public List<Tab> visibleTabs() {
		return Arrays.stream(Tab.values()).filter(tab -> Waits.isPresent(tab.testId())).toList();
	}

	/** De titel in de bovenbalk van het geopende scherm. */
	public String screenTitle() {
		return Waits.visible("topbar-title").getText();
	}

	public void waitUntilShown(Tab tab) {
		Waits.visible(tab.testId());
	}
}
