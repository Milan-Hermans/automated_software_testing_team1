package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.config.Role;
import be.pxl.qacademy.mobile.config.TestConfig;
import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Loginscherm: het eerste scherm na een verse start van de app. */
public class LoginScreen {

	private static final String TITLE = "login-title";
	private static final String USERNAME = "login-username";
	private static final String PASSWORD = "login-password";
	private static final String TOGGLE = "login-password-toggle";
	private static final String SUBMIT = "login-submit";
	private static final String ERROR = "login-error";
	private static final String GUEST = "login-guest";
	private static final String VERSION = "login-version";

	public LoginScreen waitUntilShown() {
		Waits.visible(SUBMIT);
		return this;
	}

	public String title() {
		return Waits.visible(TITLE).getText();
	}

	public String version() {
		return Waits.visible(VERSION).getText();
	}

	public LoginScreen enterCredentials(String username, String password) {
		type(USERNAME, username);
		type(PASSWORD, password);
		return this;
	}

	public void enterPassword(String text) {
		type(PASSWORD, text);
	}

	public String passwordText() {
		return Waits.visible(PASSWORD).getText();
	}

	public void togglePassword() {
		Waits.clickable(TOGGLE).click();
	}

	public String passwordToggleLabel() {
		return Waits.visible(TOGGLE).findElement(By.className("android.widget.TextView")).getText();
	}

	public void submit() {
		Waits.clickable(SUBMIT).click();
	}

	/** Helper voor de begintoestand van andere scenario's: inloggen met een testaccount. */
	public void loginAs(Role role) {
		enterCredentials(role.username(), TestConfig.password()).submit();
	}

	public void browseAsGuest() {
		Waits.clickable(GUEST).click();
	}

	public String error() {
		return Waits.visible(ERROR).getText();
	}

	private static void type(String id, String text) {
		WebElement field = Waits.clickable(id);
		field.clear();
		field.sendKeys(text);
	}
}
