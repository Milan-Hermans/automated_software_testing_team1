package be.pxl.qacademy.fixtures;

import be.pxl.qacademy.api.QAcademyApi;
import be.pxl.qacademy.config.Role;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.platform.commons.support.AnnotationSupport;

import java.nio.file.Path;
import java.util.Optional;

/**
 * JUnit-extension met de fixtures van de web-tests:
 * <ul>
 *   <li>{@link Page}: nieuwe browsersessie, ingelogd als de rol uit {@link LoginAs} (standaard anoniem);</li>
 *   <li>{@link Sessions}: meerdere rollen in één test;</li>
 *   <li>{@link TestData}: cursussen en gebruikers die na de test worden opgeruimd;</li>
 *   <li>{@link QAcademyApi}: de API voor setup.</li>
 * </ul>
 * Bij een falende test staan trace en screenshot in {@code target/playwright/<klasse>/<test>}.
 */
public class QAcademyExtension implements BeforeEachCallback, AfterEachCallback, ParameterResolver {

	private static final ExtensionContext.Namespace NS = ExtensionContext.Namespace.create(QAcademyExtension.class);

	@Override
	public void beforeEach(ExtensionContext context) {
		QAcademyApi api = new QAcademyApi();
		store(context).put(Sessions.class, new Sessions());
		store(context).put(TestData.class, new TestData(api));
		store(context).put(QAcademyApi.class, api);
		author(context).ifPresent(name -> context.publishReportEntry("author", name));
	}

	@Override
	public void afterEach(ExtensionContext context) {
		boolean failed = context.getExecutionException().isPresent();
		try {
			store(context).get(Sessions.class, Sessions.class).close(failed, artifactDir(context));
		} finally {
			store(context).get(TestData.class, TestData.class).cleanUp();
		}
	}

	@Override
	public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
		Class<?> type = parameter.getParameter().getType();
		return type == Page.class || type == Sessions.class || type == TestData.class || type == QAcademyApi.class;
	}

	@Override
	public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
		Class<?> type = parameter.getParameter().getType();
		if (type == Page.class) {
			return store(context).get(Sessions.class, Sessions.class).page(roleOf(parameter, context));
		}
		if (type == Sessions.class || type == TestData.class || type == QAcademyApi.class) {
			return store(context).get(type);
		}
		throw new ParameterResolutionException("Niet ondersteund: " + type);
	}

	private static Role roleOf(ParameterContext parameter, ExtensionContext context) {
		return parameter.findAnnotation(LoginAs.class)
				.or(() -> AnnotationSupport.findAnnotation(context.getTestMethod(), LoginAs.class))
				.or(() -> AnnotationSupport.findAnnotation(context.getTestClass(), LoginAs.class))
				.map(LoginAs::value)
				.orElse(Role.ANONYMOUS);
	}

	private static Optional<String> author(ExtensionContext context) {
		return AnnotationSupport.findAnnotation(context.getTestMethod(), Author.class)
				.or(() -> AnnotationSupport.findAnnotation(context.getTestClass(), Author.class))
				.map(Author::value);
	}

	private static Path artifactDir(ExtensionContext context) {
		String testClass = context.getRequiredTestClass().getSimpleName();
		String method = context.getRequiredTestMethod().getName();
		String display = context.getDisplayName().replaceAll("[^A-Za-z0-9._-]+", "_");
		return Path.of("target", "playwright", testClass, method + "-" + display);
	}

	private static ExtensionContext.Store store(ExtensionContext context) {
		return context.getStore(NS);
	}
}
