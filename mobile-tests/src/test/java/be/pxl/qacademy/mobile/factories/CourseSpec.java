package be.pxl.qacademy.mobile.factories;

import be.pxl.qacademy.mobile.api.QAcademyApi.User;
import be.pxl.qacademy.mobile.config.Role;

import java.time.Instant;
import java.util.List;

/**
 * Onveranderlijke beschrijving van een cursus die een test nodig heeft. Wordt gebouwd door {@link CourseBuilder}
 * en aangemaakt via {@code QAcademyApi.createCourse}.
 *
 * @param price             null = gratis
 * @param start             null = nog niet ingepland (enkel DRAFT mogelijk)
 * @param instructors       docenten uit de vaste testaccounts
 * @param extraInstructors  docenten die de test zelf aanmaakte
 */
public record CourseSpec(String title, String slug, String description, Double price, String capacityPolicy, int minAge,
		List<String> moduleTitles, Instant start, Instant end, int maxSubscribers, List<Role> instructors,
		List<User> extraInstructors, boolean publish) {

	public boolean scheduled() {
		return start != null && end != null;
	}
}
