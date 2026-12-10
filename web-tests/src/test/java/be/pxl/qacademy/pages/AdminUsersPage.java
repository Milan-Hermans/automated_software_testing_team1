package be.pxl.qacademy.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Pattern;

/** Gebruikers beheren: aanmaken van student of instructor (nooit admin), bewerken, in- en uitschakelen. */
public class AdminUsersPage extends BasePage {

	public AdminUsersPage(Page page) {
		super(page);
	}

	public AdminUsersPage open() {
		goTo("/admin/users");
		return this;
	}

	public Locator pageRoot() {
		return page.getByTestId("admin-users-page");
	}

	public Locator newUserButton() {
		return page.getByTestId("new-user-button");
	}

	public Locator createForm() {
		return page.getByTestId("create-user-form");
	}

	public Locator usernameInput() {
		return page.getByTestId("user-username-input");
	}

	public Locator emailInput() {
		return page.getByTestId("user-email-input");
	}

	public Locator firstNameInput() {
		return page.getByTestId("user-first-name-input");
	}

	public Locator lastNameInput() {
		return page.getByTestId("user-last-name-input");
	}

	public Locator secretInput() {
		return page.getByTestId("user-password-input");
	}

	public Locator roleOptions() {
		return roleSelect().locator("option");
	}

	public Locator roleSelect() {
		return page.getByTestId("user-role-select");
	}

	public Locator saveButton() {
		return page.getByTestId("save-user-button");
	}

	public Locator usernameError() {
		return page.getByTestId("user-username-error");
	}

	public Locator rows() {
		return page.getByTestId(Pattern.compile("^admin-user-row-"));
	}

	public Locator row(String emailOrName) {
		return rows().filter(new Locator.FilterOptions().setHasText(emailOrName));
	}

	public Locator editButton(String emailOrName) {
		return row(emailOrName).getByTestId(Pattern.compile("^edit-user-button-"));
	}

	public Locator toggleEnabledButton(String emailOrName) {
		return row(emailOrName).getByTestId(Pattern.compile("^toggle-enabled-button-"));
	}

	public Locator editFirstNameInput() {
		return page.getByTestId("user-edit-first-name-input");
	}

	public Locator editLastNameInput() {
		return page.getByTestId("user-edit-last-name-input");
	}

	public Locator saveEditButton() {
		return page.getByTestId("save-user-edit-button");
	}

	/** Maakt een gebruiker aan via het formulier; {@code secret} is het ingestelde inlogwachtwoord. */
	public AdminUsersPage createUser(String username, String email, String firstName, String lastName, String secret, String role) {
		newUserButton().click();
		usernameInput().fill(username);
		emailInput().fill(email);
		firstNameInput().fill(firstName);
		lastNameInput().fill(lastName);
		secretInput().fill(secret);
		roleSelect().selectOption(role);
		saveButton().click();
		return this;
	}
}
