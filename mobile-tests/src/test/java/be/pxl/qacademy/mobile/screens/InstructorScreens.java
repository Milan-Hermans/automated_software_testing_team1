package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Gestures;
import be.pxl.qacademy.mobile.support.Waits;

/**
 * Schermen van de instructor: My courses (instructor-course-&lt;slug&gt;) en Manage course met de tab Attendance
 * (attendance-chip-&lt;userId&gt;-PRESENT|ABSENT|EXCUSED).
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
}
