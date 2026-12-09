package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.DriverFactory;
import be.pxl.qacademy.mobile.support.Waits;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Progress van een student. Tab Attendance: rijen attendance-row-&lt;id&gt; met attendance-title-&lt;id&gt; en attendance-status-&lt;id&gt;. */
public class ProgressScreen {

	private static final String TITLE_PREFIX = "attendance-title-";

	/** Status van de rij met deze cursustitel, bv. "Present". */
	public String attendanceStatus(String courseTitle) {
		Waits.clickable("progress-tab-attendance").click();
		Waits.visible("attendance-list");
		// De rijen laden na de lijst: blijven zoeken tot de rij van deze cursus er staat.
		String id = new WebDriverWait(DriverFactory.driver(), Waits.DEFAULT).withMessage(
						"Geen aanwezigheid voor '" + courseTitle + "' in Progress > Attendance")
				.until(driver -> driver.findElements(AppiumBy.androidUIAutomator(
								"new UiSelector().resourceIdMatches(\"^" + TITLE_PREFIX + ".*\")")).stream()
						.filter(title -> courseTitle.equals(title.getText()))
						.map(title -> title.getAttribute("resource-id").substring(TITLE_PREFIX.length()))
						.findFirst().orElse(null));
		return Waits.visible("attendance-status-" + id).getText();
	}
}
