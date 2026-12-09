package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.api.QAcademyApi;
import be.pxl.qacademy.mobile.api.QAcademyApi.Course;
import be.pxl.qacademy.mobile.api.QAcademyApi.User;
import be.pxl.qacademy.mobile.factories.CourseBuilder;
import be.pxl.qacademy.mobile.factories.CourseSpec;
import be.pxl.qacademy.mobile.factories.RunId;

import java.util.ArrayList;
import java.util.List;

/**
 * Testdata van één scenario: alles wat hier wordt aangemaakt of aangemeld, wordt na het scenario opgeruimd (ook als het faalt).
 * PicoContainer maakt per scenario één instantie en geeft die aan alle step-klassen en aan {@link Hooks}.
 */
public final class TestData {

	private final QAcademyApi api;
	private final List<Course> courses = new ArrayList<>();
	private final List<CourseSpec> specs = new ArrayList<>();
	private final List<User> users = new ArrayList<>();
	private final List<String> courseSlugs = new ArrayList<>();
	private final List<String> userEmails = new ArrayList<>();
	private final List<String> locationNames = new ArrayList<>();

	public TestData(QAcademyApi api) {
		this.api = api;
	}

	public QAcademyApi api() {
		return api;
	}

	public Course course(CourseBuilder builder) {
		CourseSpec spec = builder.build();
		Course course = api.createCourse(spec);
		courses.add(course);
		specs.add(spec);
		return course;
	}

	/** De specificatie (prijs, datums, omschrijving, ...) van de laatst aangemaakte cursus. */
	public CourseSpec lastCourseSpec() {
		lastCourse();
		return specs.get(specs.size() - 1);
	}

	/** De laatst aangemaakte cursus van dit scenario. */
	public Course lastCourse() {
		if (courses.isEmpty()) {
			throw new IllegalStateException("Dit scenario heeft nog geen cursus aangemaakt (stap 'a published ... course exists').");
		}
		return courses.get(courses.size() - 1);
	}

	/** Een nieuwe STUDENT of INSTRUCTOR met een unieke gebruikersnaam; wordt na de test uitgeschakeld. */
	public User user(String role) {
		User user = api.createUser(role, "mt" + RunId.next().replace("-", ""));
		users.add(user);
		return user;
	}

	/** Voor een cursus die de test zelf via de UI aanmaakt: wordt na de test op slug gezocht en opgeruimd. */
	public void cleanUpCourseWithSlug(String slug) {
		courseSlugs.add(slug);
	}

	/** Voor een gebruiker die de test via de UI aanmaakt: wordt na de test op e-mail gezocht en uitgeschakeld. */
	public void cleanUpUserWithEmail(String email) {
		userEmails.add(email);
	}

	/** Voor een locatie die de test via de UI aanmaakt: wordt na de test op naam gezocht en verwijderd. */
	public void cleanUpLocationWithName(String name) {
		locationNames.add(name);
	}

	public void cleanUp() {
		for (int i = courses.size() - 1; i >= 0; i--) {
			api.cleanupCourse(courses.get(i).id());
		}
		courseSlugs.forEach(slug -> api.findCourseIdBySlug(slug).ifPresent(api::cleanupCourse));
		locationNames.forEach(name -> api.findLocationIdByName(name).ifPresent(api::deleteLocation));
		users.forEach(user -> api.disableUser(user.id()));
		userEmails.forEach(email -> api.findUserIdByEmail(email).ifPresent(api::disableUser));
	}
}
