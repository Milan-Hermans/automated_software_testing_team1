package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;

/** Profile-tab. */
public class ProfileScreen {

	private static final String USERNAME = "profile-username";
	private static final String LOGOUT = "profile-logout";

	public String username() {
		return Waits.visible(USERNAME).getText();
	}

	public void logOut() {
		Waits.clickable(LOGOUT).click();
	}
}
