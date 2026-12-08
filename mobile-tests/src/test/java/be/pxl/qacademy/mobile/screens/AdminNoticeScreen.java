package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;

/** Het scherm dat een admin te zien krijgt in plaats van de app. */
public class AdminNoticeScreen {

	private static final String MESSAGE = "unsupported-role-message";
	private static final String LOGOUT = "unsupported-logout";

	public String message() {
		return Waits.visible(MESSAGE).getText();
	}

	public void logOut() {
		Waits.clickable(LOGOUT).click();
	}
}
