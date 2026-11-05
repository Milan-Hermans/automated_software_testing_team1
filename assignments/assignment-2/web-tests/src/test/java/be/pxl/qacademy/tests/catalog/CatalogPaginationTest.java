package be.pxl.qacademy.tests.catalog;

import be.pxl.qacademy.factories.CourseBuilder;
import be.pxl.qacademy.factories.RunId;
import be.pxl.qacademy.fixtures.Author;
import be.pxl.qacademy.fixtures.TestData;
import be.pxl.qacademy.fixtures.WebTest;
import be.pxl.qacademy.pages.CatalogPage;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** US C3: als bezoeker blader ik door de pagina's van de catalogus (12 cursussen per pagina). */
@WebTest
@Author("Milan")
@Tag("story-C3")
class CatalogPaginationTest {

	private static final int PAGE_SIZE = 12;

	@Test
	@DisplayName("Precies 12 cursussen passen op één pagina; de 13e maakt een tweede pagina")
	void thirteenthCourseCreatesSecondPage(Page page, TestData data) {
		String token = "pager" + RunId.next();
		for (int i = 0; i < PAGE_SIZE; i++) {
			data.course(CourseBuilder.aCourse().label("pagina " + i).modules().description("Paginatest " + token));
		}

		CatalogPage catalog = new CatalogPage(page).open().search(token);
		assertThat(catalog.cards()).hasCount(PAGE_SIZE);
		assertThat(catalog.pageButton(1)).hasCount(0);

		data.course(CourseBuilder.aCourse().label("pagina extra").modules().description("Paginatest " + token));
		catalog.open().search(token);

		assertThat(catalog.cards()).hasCount(PAGE_SIZE);
		assertThat(catalog.pageButton(0)).isVisible();
		assertThat(catalog.pageButton(1)).isVisible();
		assertThat(catalog.pageButton(2)).hasCount(0);

		catalog.pageButton(1).click();
		assertThat(catalog.cards()).hasCount(1);

		catalog.pageButton(0).click();
		assertThat(catalog.cards()).hasCount(PAGE_SIZE);
	}
}
