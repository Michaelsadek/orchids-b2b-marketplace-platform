package com.tradehub.marketplace.security;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import java.lang.annotation.*;

/**
 * Annotation to inject the currently authenticated user into controller
 * methods.
 * This is a meta-annotation that wraps Spring
 * Security's @AuthenticationPrincipal.
 */
@Target({ ElementType.PARAMETER, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@AuthenticationPrincipal
public @interface CurrentUser {
}
