package be.pxl.qacademy.fixtures;

import be.pxl.qacademy.api.QAcademyApi;
import be.pxl.qacademy.api.QAcademyApi.Course;
import be.pxl.qacademy.api.QAcademyApi.User;
import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.RunId;

import java.util.ArrayList;
import java.util.List;

/** Testdata van één test: alles wat hier wordt aangemaakt of aangemeld, wordt na de test opgeruimd (ook als de test faalt). */
public final class TestData {

	private final QAcademyApi api;
	private final List<Course> courses = new ArrayList<>();
	private final List<User> users = new ArrayList<>();
	private final List<String> courseSlugs = new ArrayList<>();
	private final List<String> userEmails = new ArrayList<>();
	private final List<String> locationNames = new ArrayList<>();

	/** Voor testklassen die hun data eenmalig in {@code @BeforeAll} aanmaken (en in {@code @AfterAll} opruimen). */
	public TestData(QAcademyApi api) {
		this.api = api;
	}

	public QAcademyApi api() {
		return api;
	}

	public Course course(CourseBuilder builder) {
		Course course = api.createCourse(builder.build());
		courses.add(course);
		return course;
	}

	/** Een nieuwe STUDENT of INSTRUCTOR met een unieke gebruikersnaam; wordt na de test uitgeschakeld. */
	public User user(String role) {
		User user = api.createUser(role, "wt" + RunId.next().replace("-", ""));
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
