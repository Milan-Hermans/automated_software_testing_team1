package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;

/** Bovenbalk van elk scherm: titel, Log in-knop (gast), terugknop en de offline-balk. */
public class TopBar {

	private static final String TITLE = "topbar-title";
	private static final String GUEST_LOGIN = "guest-login";
	private static final String OFFLINE_BANNER = "offline-banner";

	public String title() {
		return Waits.visible(TITLE).getText();
	}

	public boolean hasLoginButton() {
		return Waits.visible(GUEST_LOGIN).isDisplayed();
	}

	public String offlineBanner() {
		return Waits.visible(OFFLINE_BANNER).getText();
	}

	public void waitUntilOfflineBannerGone() {
		Waits.gone(OFFLINE_BANNER);
	}
}
