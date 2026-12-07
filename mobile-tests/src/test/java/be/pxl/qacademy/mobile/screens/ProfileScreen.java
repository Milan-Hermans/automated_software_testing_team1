package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;

/** Profiel van de ingelogde gebruiker, met Log out. */
public class ProfileScreen {

	public void logOut() {
		Waits.clickable("profile-logout").click();
	}
}
