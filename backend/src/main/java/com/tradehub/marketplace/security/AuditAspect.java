package com.tradehub.marketplace.security;

import com.tradehub.marketplace.entity.AuditLog;
import com.tradehub.marketplace.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.lang.reflect.Method;

/**
 * Aspect for automatic audit logging of all POST, PUT, and DELETE operations.
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @Around("execution(* com.tradehub.marketplace.controller..*(..)) && " +
            "(@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            " @annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            " @annotation(org.springframework.web.bind.annotation.DeleteMapping))")
    public Object auditOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // Determine action and entity type
        AuditLog.AuditAction action = determineAction(method);
        String entityType = determineEntityType(joinPoint, method);
        
        Object result;
        boolean success = false;
        try {
            result = joinPoint.proceed();
            success = true;
            return result;
        } finally {
            // Log the event
            // Note: In a production environment, we might want to capture specific IDs from arguments
            Long entityId = extractEntityId(joinPoint.getArgs());
            
            // Check for @Auditable override
            if (method.isAnnotationPresent(Auditable.class)) {
                Auditable auditable = method.getAnnotation(Auditable.class);
                action = auditable.action();
                if (!auditable.entityType().isEmpty()) {
                    entityType = auditable.entityType();
                }
            }

            auditLogService.logAuditEvent(action, entityType, entityId, 
                "Automatic audit log for " + method.getName(), success);
        }
    }

    private AuditLog.AuditAction determineAction(Method method) {
        if (method.isAnnotationPresent(PostMapping.class)) return AuditLog.AuditAction.SUSPICIOUS_ACTIVITY; // Default if not specified
        if (method.isAnnotationPresent(PutMapping.class)) return AuditLog.AuditAction.USER_UPDATED;
        if (method.isAnnotationPresent(DeleteMapping.class)) return AuditLog.AuditAction.USER_DELETED;
        return AuditLog.AuditAction.SUSPICIOUS_ACTIVITY;
    }

    private String determineEntityType(ProceedingJoinPoint joinPoint, Method method) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        return className.replace("Controller", "");
    }

    private Long extractEntityId(Object[] args) {
        if (args == null || args.length == 0) return null;
        for (Object arg : args) {
            if (arg instanceof Long) return (Long) arg;
        }
        return null;
    }
}
