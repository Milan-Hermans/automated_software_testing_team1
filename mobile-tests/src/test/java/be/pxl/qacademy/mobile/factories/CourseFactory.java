package be.pxl.qacademy.mobile.factories;

/** Veelgebruikte varianten van {@link CourseBuilder}, zodat tests hun intentie in één woord uitdrukken. */
public final class CourseFactory {

	private CourseFactory() {
	}

	public static CourseBuilder paid() {
		return CourseBuilder.aCourse().label("betaald").price(100);
	}

	public static CourseBuilder free() {
		return CourseBuilder.aCourse().label("gratis").free();
	}

	/** Gratis cursus met HARD_CAP: inschrijvingen zijn meteen CONFIRMED, dus de capaciteit raakt snel vol. */
	public static CourseBuilder fullAfter(int seats) {
		return CourseBuilder.aCourse().label("hardcap").free().hardCap(seats);
	}

	public static CourseBuilder waitlistAfter(int seats) {
		return CourseBuilder.aCourse().label("waitlist").free().waitlist(seats);
	}

	public static CourseBuilder draft() {
		return CourseBuilder.aCourse().label("draft").draft();
	}
}
