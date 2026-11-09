package be.pxl.qacademy.fixtures;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Zet de Playwright-fixtures aan voor een testklasse: {@code Page}, {@code Sessions}, {@code TestData} en {@code QAcademyApi} als parameter. */
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@ExtendWith(QAcademyExtension.class)
public @interface WebTest {
}
