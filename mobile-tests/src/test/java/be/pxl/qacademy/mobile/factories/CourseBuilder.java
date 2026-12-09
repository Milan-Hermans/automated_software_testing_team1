package be.pxl.qacademy.mobile.factories;

import be.pxl.qacademy.mobile.api.QAcademyApi.User;
import be.pxl.qacademy.mobile.config.Role;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Builder voor testcursussen. Standaard: gepubliceerde, betaalde (100 EUR) HARD_CAP-cursus met 2 modules,
 * 10 plaatsen, ingepland binnen een maand en met instructor.test als docent. Titel en slug bevatten een unieke run-id.
 */
public final class CourseBuilder {

	private final String runId = RunId.next();
	private String label = "cursus";
	private String description = "Automatisch aangemaakt door de mobile-tests";
	private Double price = 100.0;
	private String capacityPolicy = "HARD_CAP";
	private int minAge = 0;
	private List<String> moduleTitles;
	private Instant start = Instant.now().plus(30, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
	private Duration length = Duration.ofDays(1);
	private int maxSubscribers = 10;
	private final List<Role> instructors = new ArrayList<>(List.of(Role.INSTRUCTOR));
	private final List<User> extraInstructors = new ArrayList<>();
	private boolean publish = true;

	public static CourseBuilder aCourse() {
		return new CourseBuilder();
	}

	public CourseBuilder label(String label) {
		this.label = label;
		return this;
	}

	public CourseBuilder description(String description) {
		this.description = description;
		return this;
	}

	public CourseBuilder price(double price) {
		this.price = price;
		return this;
	}

	public CourseBuilder free() {
		this.price = null;
		return this;
	}

	public CourseBuilder minAge(int minAge) {
		this.minAge = minAge;
		return this;
	}

	public CourseBuilder hardCap(int maxSubscribers) {
		this.capacityPolicy = "HARD_CAP";
		this.maxSubscribers = maxSubscribers;
		return this;
	}

	public CourseBuilder waitlist(int maxSubscribers) {
		this.capacityPolicy = "WAITLIST";
		this.maxSubscribers = maxSubscribers;
		return this;
	}

	public CourseBuilder modules(String... titles) {
		this.moduleTitles = Arrays.asList(titles);
		return this;
	}

	public CourseBuilder startsInDays(int days) {
		this.start = Instant.now().plus(days, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
		return this;
	}

	public CourseBuilder instructors(Role... roles) {
		this.instructors.clear();
		this.instructors.addAll(Arrays.asList(roles));
		return this;
	}

	public CourseBuilder withoutInstructor() {
		this.instructors.clear();
		this.extraInstructors.clear();
		return this;
	}

	/** Voegt een docent toe die de test zelf aanmaakte (naast of in plaats van instructor.test). */
	public CourseBuilder instructor(User user) {
		this.extraInstructors.add(user);
		return this;
	}

	/** Enkel titel en omschrijving: geen modules, planning of instructor (zoals een nieuwe cursus in Admin > Courses). */
	public CourseBuilder unscheduled() {
		this.start = null;
		this.instructors.clear();
		this.extraInstructors.clear();
		this.publish = false;
		return this;
	}

	/** Blijft DRAFT: niet gepubliceerd. */
	public CourseBuilder draft() {
		this.publish = false;
		return this;
	}

	public String runId() {
		return runId;
	}

	public String title() {
		return "M " + runId + " " + label;
	}

	public CourseSpec build() {
		String slug = ("m-" + runId + "-" + label).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("-+$", "");
		List<String> modules = moduleTitles != null ? moduleTitles
				: List.of("Module 1 " + runId, "Module 2 " + runId);
		return new CourseSpec(title(), slug, description, price, capacityPolicy, minAge, modules, start,
				start == null ? null : start.plus(length), maxSubscribers, List.copyOf(instructors),
				List.copyOf(extraInstructors), publish);
	}
}
