package be.pxl.qacademy.mobile.config;

/** De testaccounts uit de opdracht. */
public enum Role {
	ADMIN("admin.test"),
	INSTRUCTOR("instructor.test"),
	STUDENT_FRESH("student.fresh"),
	STUDENT_SECOND("student.second"),
	STUDENT_THIRD("student.third");

	private final String username;

	Role(String username) {
		this.username = username;
	}

	public String username() {
		return username;
	}

	/** E-mailadres zoals in Admin > Users. */
	public String email() {
		return username + "@qacademy.local";
	}
}
