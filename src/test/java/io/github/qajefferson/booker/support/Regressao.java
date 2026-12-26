package io.github.qajefferson.booker.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/** Marca uma classe da suíte de regressão, que deve sempre passar. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Tag("regressao")
@ExtendWith(ApiDisponivelExtension.class)
public @interface Regressao {}
