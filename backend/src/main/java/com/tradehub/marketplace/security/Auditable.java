package com.tradehub.marketplace.security;

import com.tradehub.marketplace.entity.AuditLog;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for customizing audit logs on methods.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    AuditLog.AuditAction action() default AuditLog.AuditAction.SUSPICIOUS_ACTIVITY;
    String entityType() default "";
}
