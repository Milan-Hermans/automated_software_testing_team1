package be.pxl.qacademy.mobile.api;

import be.pxl.qacademy.mobile.config.Role;
import be.pxl.qacademy.mobile.config.TestConfig;
import be.pxl.qacademy.mobile.factories.CourseSpec;
import com.google.gson.Gson;
import net.datafaker.Faker;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * REST-client voor de setup en cleanup van tests (cursussen, gebruikers, inschrijvingen). De tests zelf controleren via de UI.
 * Tokens komen van Keycloak (client qacademy-test-tools) en worden per gebruiker gecached.
 */
public final class QAcademyApi {

	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
	private static final Faker FAKER = new Faker(Locale.of("nl"));
	private static final Gson GSON = new Gson();
	private static final Map<String, CachedToken> TOKENS = new ConcurrentHashMap<>();
	private static final Map<String, String> USER_IDS = new ConcurrentHashMap<>();

	private record CachedToken(String value, Instant expires) {
	}

	public record Response(int status, String body) {
		public JsonElement json() {
			return body == null || body.isBlank() ? null : JsonParser.parseString(body);
		}

		public JsonObject object() {
			return json().getAsJsonObject();
		}

		public JsonArray array() {
			return json().getAsJsonArray();
		}

		public boolean ok() {
			return status >= 200 && status < 300;
		}
	}

	public record User(String id, String username, String email, String firstName, String lastName) {
		public String fullName() {
			return firstName + " " + lastName;
		}
	}

	public record Course(String id, String title, String slug, List<String> moduleTitles, List<String> instructorNames,
			int maxSubscribers) {
	}

	// ---- low level ----

	public Response call(String method, String path, String bearer, Object body) {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(TestConfig.baseUrl() + path))
				.timeout(Duration.ofSeconds(30))
				.header("Accept", "application/json");
		if (bearer != null) {
			request.header("Authorization", "Bearer " + bearer);
		}
		if (body != null) {
			request.header("Content-Type", "application/json")
					.method(method, HttpRequest.BodyPublishers.ofString(GSON.toJson(body)));
		} else {
			request.method(method, HttpRequest.BodyPublishers.noBody());
		}
		return send(request.build());
	}

	public Response asUser(Role role, String method, String path, Object body) {
		return call(method, path, token(role.username()), body);
	}

	public Response asAdmin(String method, String path, Object body) {
		return asUser(Role.ADMIN, method, path, body);
	}

	private static Response send(HttpRequest request) {
		try {
			HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
			return new Response(response.statusCode(), response.body());
		} catch (IOException e) {
			throw new IllegalStateException("API-aanroep mislukt: " + request.method() + " " + request.uri(), e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("API-aanroep onderbroken: " + request.uri(), e);
		}
	}

	/** Token via Keycloak (password grant) met cache tot 60 seconden voor het verloopt. */
	public String token(String username) {
		return TOKENS.compute(username, (key, cached) -> {
			if (cached != null && cached.expires().isAfter(Instant.now().plusSeconds(60))) {
				return cached;
			}
			String form = "grant_type=password&client_id=" + TestConfig.TOKEN_CLIENT_ID
					+ "&username=" + encode(username) + "&password=" + encode(TestConfig.password());
			Response response = send(HttpRequest.newBuilder(URI.create(TestConfig.tokenUrl()))
					.header("Content-Type", "application/x-www-form-urlencoded")
					.POST(HttpRequest.BodyPublishers.ofString(form)).build());
			if (!response.ok()) {
				throw new IllegalStateException("Token ophalen voor " + username + " mislukt: HTTP " + response.status());
			}
			JsonObject json = response.object();
			return new CachedToken(json.get("access_token").getAsString(),
					Instant.now().plusSeconds(json.get("expires_in").getAsLong()));
		}).value();
	}

	// ---- gebruikers ----

	public String userId(Role role) {
		return USER_IDS.computeIfAbsent(role.username(), name -> {
			for (JsonElement element : asAdmin("GET", "/api/admin/users", null).array()) {
				JsonObject user = element.getAsJsonObject();
				if (role.email().equalsIgnoreCase(user.get("email").getAsString())) {
					return user.get("id").getAsString();
				}
			}
			throw new IllegalStateException("Gebruiker niet gevonden in Admin > Users: " + role.username());
		});
	}

	public String userFullName(Role role) {
		JsonObject user = asAdmin("GET", "/api/admin/users/" + userId(role), null).object();
		return user.get("firstName").getAsString() + " " + user.get("lastName").getAsString();
	}

	/** Maakt een nieuwe STUDENT of INSTRUCTOR aan. Het wachtwoord is dat van de testaccounts. */
	public User createUser(String role, String username) {
		JsonObject body = new JsonObject();
		body.addProperty("username", username);
		body.addProperty("email", username + "@example.com");
		// Realistische, maar willekeurige namen (Datafaker); de unieke gebruikersnaam identificeert de gebruiker.
		String firstName = personName(FAKER.name().firstName(), "Test");
		String lastName = personName(FAKER.name().lastName(), "Gebruiker");
		body.addProperty("firstName", firstName);
		body.addProperty("lastName", lastName);
		body.addProperty("password", TestConfig.password());
		body.addProperty("role", role);
		Response response = asAdmin("POST", "/api/admin/users", body);
		if (!response.ok()) {
			throw new IllegalStateException("Gebruiker aanmaken mislukt: HTTP " + response.status() + " " + response.body());
		}
		JsonObject json = response.object();
		return new User(json.get("id").getAsString(), username, username + "@example.com", firstName, lastName);
	}

	public void disableUser(String userId) {
		asAdmin("POST", "/api/admin/users/" + userId + "/disable", null);
	}

	// ---- cursussen ----

	public String defaultLocationId() {
		return asAdmin("GET", "/api/admin/locations", null).array().get(0).getAsJsonObject().get("id").getAsString();
	}

	/** Naam van de locatie die {@link #createCourse} gebruikt. */
	public String defaultLocationName() {
		return asAdmin("GET", "/api/admin/locations", null).array().get(0).getAsJsonObject().get("name").getAsString();
	}

	/** Maakt een cursus aan met modules, planning en instructor; publiceert ze indien gevraagd. */
	public Course createCourse(CourseSpec spec) {
		JsonObject create = new JsonObject();
		create.addProperty("title", spec.title());
		create.addProperty("slug", spec.slug());
		create.addProperty("description", spec.description());
		if (spec.price() != null) {
			create.addProperty("price", spec.price());
		}
		create.addProperty("capacityPolicy", spec.capacityPolicy());
		create.addProperty("minAge", spec.minAge());
		Response created = asAdmin("POST", "/api/admin/courses", create);
		requireOk(created, "cursus aanmaken");
		String id = created.object().get("id").getAsString();

		int index = 1;
		for (String moduleTitle : spec.moduleTitles()) {
			JsonObject module = new JsonObject();
			module.addProperty("title", moduleTitle);
			module.addProperty("description", "Inhoud van " + moduleTitle);
			module.addProperty("sequenceIndex", index++);
			requireOk(asAdmin("POST", "/api/admin/courses/" + id + "/modules", module), "module aanmaken");
		}

		if (spec.scheduled()) {
			JsonObject update = new JsonObject();
			update.addProperty("title", spec.title());
			update.addProperty("description", spec.description());
			if (spec.price() != null) {
				update.addProperty("price", spec.price());
			}
			update.addProperty("capacityPolicy", spec.capacityPolicy());
			update.addProperty("minAge", spec.minAge());
			update.addProperty("locationId", defaultLocationId());
			update.addProperty("startDateTime", spec.start().toString());
			update.addProperty("endDateTime", spec.end().toString());
			update.addProperty("maxSubscribers", spec.maxSubscribers());
			JsonArray instructors = new JsonArray();
			spec.instructors().forEach(role -> instructors.add(userId(role)));
			spec.extraInstructors().forEach(user -> instructors.add(user.id()));
			update.add("instructorIds", instructors);
			requireOk(asAdmin("PUT", "/api/admin/courses/" + id, update), "cursus plannen");
		}
		if (spec.publish()) {
			requireOk(asAdmin("POST", "/api/admin/courses/" + id + "/publish", null), "cursus publiceren");
		}

		List<String> instructorNames = new ArrayList<>();
		spec.instructors().forEach(role -> instructorNames.add(userFullName(role)));
		spec.extraInstructors().forEach(user -> instructorNames.add(user.fullName()));
		return new Course(id, spec.title(), spec.slug(), List.copyOf(spec.moduleTitles()), instructorNames, spec.maxSubscribers());
	}

	/** Verwijdert de cursus; heeft ze inschrijvingen (409), dan wordt ze geannuleerd zodat ze niet in de catalogus blijft. */
	public void cleanupCourse(String courseId) {
		Response delete = asAdmin("DELETE", "/api/admin/courses/" + courseId, null);
		if (delete.status() == 409) {
			asAdmin("POST", "/api/admin/courses/" + courseId + "/cancel", null);
		}
	}

	public Optional<String> findCourseIdBySlug(String slug) {
		return findId("/api/admin/courses", "slug", slug);
	}

	public Optional<String> findUserIdByEmail(String email) {
		return findId("/api/admin/users", "email", email);
	}

	public Optional<String> findLocationIdByName(String name) {
		return findId("/api/admin/locations", "name", name);
	}

	public void deleteLocation(String locationId) {
		asAdmin("DELETE", "/api/admin/locations/" + locationId, null);
	}

	private Optional<String> findId(String listPath, String field, String value) {
		for (JsonElement element : asAdmin("GET", listPath, null).array()) {
			JsonObject item = element.getAsJsonObject();
			if (value.equals(item.get(field).getAsString())) {
				return Optional.of(item.get("id").getAsString());
			}
		}
		return Optional.empty();
	}

	// ---- inschrijvingen, aanwezigheid, resultaten (als student/instructor) ----

	/** Schrijft de student in; bij een betaalde cursus ook direct betalen. Geeft het inschrijvings-id terug. */
	public String subscribe(Role student, String courseId, boolean pay) {
		JsonObject body = new JsonObject();
		body.addProperty("courseId", courseId);
		Response response = asUser(student, "POST", "/api/subscriptions", body);
		requireOk(response, "inschrijven als " + student.username());
		JsonObject subscription = response.object();
		String subscriptionId = subscription.get("id").getAsString();
		if (pay && "PENDING_PAYMENT".equals(subscription.get("status").getAsString())) {
			JsonObject checkout = new JsonObject();
			checkout.addProperty("method", "EXTERNAL");
			requireOk(asUser(student, "POST", "/api/payments/" + subscriptionId + "/checkout", checkout), "betalen");
		}
		return subscriptionId;
	}

	public Response subscriptionsOf(Role student) {
		return asUser(student, "GET", "/api/subscriptions/me", null);
	}

	public void cancelSubscription(Role student, String subscriptionId) {
		asUser(student, "DELETE", "/api/subscriptions/" + subscriptionId, null);
	}

	public void markAttendance(String courseId, Role student, String status) {
		JsonObject entry = new JsonObject();
		entry.addProperty("userId", userId(student));
		entry.addProperty("status", status);
		JsonArray entries = new JsonArray();
		entries.add(entry);
		JsonObject body = new JsonObject();
		body.add("entries", entries);
		requireOk(asUser(Role.INSTRUCTOR, "POST", "/api/admin/courses/" + courseId + "/attendance", body), "aanwezigheid");
	}

	public void recordExamResult(String courseId, Role student, int score, boolean passed) {
		JsonObject body = new JsonObject();
		body.addProperty("userId", userId(student));
		body.addProperty("courseId", courseId);
		body.addProperty("score", score);
		body.addProperty("passed", passed);
		requireOk(asUser(Role.INSTRUCTOR, "POST", "/api/admin/exam-results", body), "examenresultaat");
	}

	// ---- dezelfde setup voor gebruikers die het scenario zelf aanmaakt (TestData.user) ----

	/** Schrijft een nieuwe student in voor een gratis cursus. Geeft het inschrijvings-id terug. */
	public String subscribe(User student, String courseId) {
		JsonObject body = new JsonObject();
		body.addProperty("courseId", courseId);
		Response response = call("POST", "/api/subscriptions", token(student.username()), body);
		requireOk(response, "inschrijven als " + student.username());
		return response.object().get("id").getAsString();
	}

	/** Registreert als (nieuwe) instructor van de cursus de aanwezigheid van een student. */
	public void markAttendance(User instructor, String courseId, User student, String status) {
		JsonObject entry = new JsonObject();
		entry.addProperty("userId", student.id());
		entry.addProperty("status", status);
		JsonArray entries = new JsonArray();
		entries.add(entry);
		JsonObject body = new JsonObject();
		body.add("entries", entries);
		requireOk(call("POST", "/api/admin/courses/" + courseId + "/attendance", token(instructor.username()), body),
				"aanwezigheid");
	}

	/** Registreert als (nieuwe) instructor van de cursus een examenresultaat voor een student. */
	public void recordExamResult(User instructor, String courseId, User student, int score, boolean passed) {
		JsonObject body = new JsonObject();
		body.addProperty("userId", student.id());
		body.addProperty("courseId", courseId);
		body.addProperty("score", score);
		body.addProperty("passed", passed);
		requireOk(call("POST", "/api/admin/exam-results", token(instructor.username()), body), "examenresultaat");
	}

	private static void requireOk(Response response, String action) {
		if (!response.ok()) {
			throw new IllegalStateException("Setup mislukt (" + action + "): HTTP " + response.status() + " " + response.body());
		}
	}

	/** Enkel letters, spaties en koppeltekens, zodat een naam nooit een locator of tekstvergelijking breekt. */
	private static String personName(String generated, String fallback) {
		String clean = generated.replaceAll("[^\\p{L} -]", "").trim();
		return clean.isEmpty() ? fallback : clean;
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}
}
