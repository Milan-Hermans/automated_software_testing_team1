package be.pxl.qacademy.config;

/** De testaccounts uit de opdracht. ANONYMOUS is een bezoeker zonder sessie. */
public enum Role {
	ADMIN("admin.test"),
	INSTRUCTOR("instructor.test"),
	STUDENT_FRESH("student.fresh"),
	STUDENT_SECOND("student.second"),
	STUDENT_THIRD("student.third"),
	ANONYMOUS(null);

	private final String username;

	Role(String username) {
		this.username = username;
	}

	public String username() {
		return username;
	}

	public boolean isAnonymous() {
		return username == null;
	}

	/** E-mailadres zoals in Admin > Users. */
	public String email() {
		return username + "@qacademy.local";
	}
}
