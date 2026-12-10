package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;

/**
 * Progress van een student, met drie tabs. Elke rij heeft test-id's met het id van de rij als achtervoegsel:
 * <ul>
 *   <li>Attendance: attendance-title-&lt;id&gt;, attendance-status-&lt;id&gt;;</li>
 *   <li>Results: result-title-&lt;id&gt;, result-score-&lt;id&gt;, result-passed-&lt;id&gt;;</li>
 *   <li>Certificates: certificate-title-&lt;id&gt;, -number-, -score-, -modules-, -instructors-, -download-.</li>
 * </ul>
 */
public class ProgressScreen {

	/** Status van de rij met deze cursustitel, bv. "Present". */
	public String attendanceStatus(String courseTitle) {
		openTab("progress-tab-attendance", "attendance-list");
		String id = Waits.rowIdWithText("attendance-title-", courseTitle);
		return Waits.visible("attendance-status-" + id).getText();
	}

	/** Opent de tab Results en geeft het id van de rij met deze cursustitel. */
	public String openResult(String courseTitle) {
		openTab("progress-tab-results", "results-list");
		return Waits.rowIdWithText("result-title-", courseTitle);
	}

	public String resultScore(String rowId) {
		return Waits.visible("result-score-" + rowId).getText();
	}

	public String resultPassed(String rowId) {
		return Waits.visible("result-passed-" + rowId).getText();
	}

	/** Opent de tab Certificates en geeft het id van het certificaat van deze cursus. */
	public String openCertificate(String courseTitle) {
		openTab("progress-tab-certificates", "certificates-list");
		return Waits.rowIdWithText("certificate-title-", courseTitle);
	}

	/** Tekst van een veld van het certificaat: number, score, modules of instructors. */
	public String certificateField(String rowId, String field) {
		return Gestures.scrollDownTo("certificates-list", "certificate-" + field + "-" + rowId).getText();
	}

	/** Tikt op Download PDF en geeft de melding "Saved: &lt;naam&gt; (N bytes)". */
	public String downloadCertificate(String rowId) {
		Gestures.scrollDownTo("certificates-list", "certificate-download-" + rowId).click();
		return Waits.visibleTextStartingWith("Saved: ").getText();
	}

	/** Tab Certificates zonder certificaten: de melding van de lege lijst. */
	public String certificatesEmptyMessage() {
		openTabWithoutList("progress-tab-certificates");
		return Waits.visible("certificates-empty").getText();
	}

	private static void openTab(String tabId, String listId) {
		Waits.clickable(tabId).click();
		Waits.visible(listId);
	}

	private static void openTabWithoutList(String tabId) {
		Waits.clickable(tabId).click();
	}
}
