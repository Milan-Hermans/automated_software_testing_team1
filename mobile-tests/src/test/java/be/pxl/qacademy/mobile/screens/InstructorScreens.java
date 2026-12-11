package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.WebElement;

import java.time.Duration;

/**
 * Schermen van de instructor: My courses (instructor-course-&lt;slug&gt;) en Manage course met de tabs Attendance
 * (attendance-chip-&lt;userId&gt;-PRESENT|ABSENT|EXCUSED) en Results (per student result-score-input-, result-passed-switch-,
 * result-save-, result-message- en result-error-, met een id als achtervoegsel).
 */
public class InstructorScreens {

	public void openCourse(String slug) {
		Gestures.scrollDownTo("instructor-courses-list", "instructor-course-open-" + slug).click();
		Waits.visible("manage-tab-attendance");
	}

	public void openAttendanceTab() {
		Waits.clickable("manage-tab-attendance").click();
		Waits.visible("attendance-mark-list");
	}

	/** @param status PRESENT, ABSENT of EXCUSED */
	public void markAttendance(String userId, String status) {
		Gestures.scrollDownTo("attendance-mark-list", "attendance-chip-" + userId + "-" + status).click();
	}

	public void saveAttendance() {
		Waits.clickable("attendance-save").click();
	}

	public String attendanceMessage() {
		return Waits.visible("attendance-message").getText();
	}

	public void openResultsTab() {
		Waits.clickable("manage-tab-results").click();
		Waits.visible("results-mark-list");
	}

	/**
	 * Vult het resultaat in voor de (enige) student van de cursus en bewaart het. De Passed-schakelaar kiest de
	 * instructor zelf, los van de score (M28).
	 */
	public void recordResult(String score, boolean passed) {
		WebElement input = Waits.visibleByPrefix("result-score-input-");
		String rowId = input.getAttribute("resource-id").substring("result-score-input-".length());
		// clear() werkt op een React Native-invoerveld niet altijd: dan blijft de vorige score staan en wordt de nieuwe
		// erachter getypt (bv. "10185"). Daarom wachten we tot het veld precies de score toont, en anders opnieuw.
		// Het veld wordt asynchroon bijgewerkt, dus meteen na sendKeys uitlezen kan nog de oude waarde geven.
		boolean filled = score.isEmpty();
		for (int attempt = 0; attempt < 3 && !filled; attempt++) {
			input.clear();
			input.sendKeys(score);
			filled = Waits.hasText(input, score, Duration.ofSeconds(3));
		}
		if (score.isEmpty()) {
			input.clear();
		}
		if (!filled) {
			throw new IllegalStateException("Score kon niet ingevuld worden: verwacht " + score + ", in het veld: " + input.getText());
		}
		WebElement passedSwitch = Waits.visible("result-passed-switch-" + rowId);
		if (passed != Boolean.parseBoolean(passedSwitch.getAttribute("checked"))) {
			passedSwitch.click();
		}
		Gestures.scrollDownTo("results-mark-list", "result-save-" + rowId).click();
	}

	/** Wacht op deze melding onder het formulier ("Result saved." of een foutmelding) en geeft terug wat er staat. */
	public String resultFeedback(String expected) {
		return Waits.textByPrefix(expected, "result-message-", "result-error-");
	}
}
