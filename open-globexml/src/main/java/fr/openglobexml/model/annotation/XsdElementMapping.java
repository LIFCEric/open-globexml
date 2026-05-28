package fr.openglobexml.model.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a model type or field to an XML Schema element.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface XsdElementMapping {

    String name();

    String namespace() default "";

    String path() default "";

    boolean required() default false;

    boolean repeatable() default false;
}
