package com.teleport.marketplace.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    int limit() default 10;
    int windowSeconds() default 60;
    // Backwards-compatible aliases used in older code
    int requests() default 10;
    int window() default 60;
}
