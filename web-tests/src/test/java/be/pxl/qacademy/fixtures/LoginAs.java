package be.pxl.qacademy.fixtures;

import be.pxl.qacademy.config.Role;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Welke rol de {@code Page}-parameter van een test is ingelogd. Op de parameter, de methode of de klasse; standaard een anonieme bezoeker. */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER, ElementType.METHOD, ElementType.TYPE})
public @interface LoginAs {

	Role value();
}
