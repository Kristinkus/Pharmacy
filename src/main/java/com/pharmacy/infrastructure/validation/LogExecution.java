package com.pharmacy.infrastructure.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Простейшая пользовательская аннотация для демонстрации Reflection API.
 * Методы, помеченные этой аннотацией, могут перехватываться через AOP/Reflection
 * для логирования времени выполнения.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface LogExecution {
}

