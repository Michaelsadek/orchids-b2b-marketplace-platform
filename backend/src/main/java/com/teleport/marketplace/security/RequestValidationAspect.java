package com.teleport.marketplace.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Request Validation Aspect - Enforces @Valid Annotations
 * 
 * This aspect intercepts controller methods and:
 * - Validates @Valid annotated parameters
 * - Logs validation failures for security monitoring
 * - Returns consistent error responses
 * 
 * OWASP Coverage:
 * - A03:2021 Injection
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class RequestValidationAspect {

    private final InputValidationService inputValidationService;

    /**
     * Intercept all controller methods and check for validation errors.
     */
    @Around("execution(* com.teleport.marketplace.controller..*(..))")
    public Object validateRequest(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Object[] args = joinPoint.getArgs();
        Parameter[] parameters = method.getParameters();

        // Check for @Valid parameters and their BindingResult
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof BindingResult bindingResult) {
                if (bindingResult.hasErrors()) {
                    log.warn("SECURITY: Validation errors in {}.{}: {}",
                            joinPoint.getTarget().getClass().getSimpleName(),
                            method.getName(),
                            bindingResult.getAllErrors().stream()
                                    .map(e -> e.getDefaultMessage())
                                    .collect(Collectors.joining(", ")));

                    return createValidationErrorResponse(bindingResult);
                }
            }

            // Check for injection attempts in String parameters
            if (args[i] instanceof String stringArg) {
                if (inputValidationService.containsInjectionAttempt(stringArg)) {
                    log.warn("SECURITY: Potential injection attempt in {}.{} parameter {}",
                            joinPoint.getTarget().getClass().getSimpleName(),
                            method.getName(),
                            parameters[i].getName());

                    return createSecurityErrorResponse("Invalid input detected");
                }
            }
        }

        return joinPoint.proceed();
    }

    private ResponseEntity<Map<String, Object>> createValidationErrorResponse(BindingResult bindingResult) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", 400);
        response.put("error", "Bad Request");
        response.put("message", "Validation failed");

        List<String> errors = bindingResult.getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.toList());

        response.put("details", errors);

        return ResponseEntity.badRequest().body(response);
    }

    private ResponseEntity<Map<String, Object>> createSecurityErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", 400);
        response.put("error", "Bad Request");
        response.put("message", message);

        return ResponseEntity.badRequest().body(response);
    }
}
