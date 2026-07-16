package com.example.petshopservice.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AccessLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(AccessLoggingAspect.class);

    // Cattura il sessionId direttamente come parametro
    @Before("execution(* com.example.petshopservice.controller.*.*(..)) && args(sessionId,..)")
    public void logAccessWithSession(JoinPoint joinPoint, String sessionId) {
        String method = joinPoint.getSignature().getName();
        String controller = joinPoint.getTarget().getClass().getSimpleName();
        logger.info("[ACCESS LOG] {}.{}() - SessionId: {}", controller, method, sessionId);
    }

    // Per metodi senza sessionId (es. GET /products)
    @Before("execution(* com.example.petshopservice.controller.*.*(..)) && !args(String,..)")
    public void logAccessNoSession(JoinPoint joinPoint) {
        String method = joinPoint.getSignature().getName();
        String controller = joinPoint.getTarget().getClass().getSimpleName();
        logger.info("[ACCESS LOG] {}.{}() - SessionId: nessuna sessione", controller, method);
    }

    @AfterReturning("execution(* com.example.petshopservice.controller.*.*(..))")
    public void logAccessGranted(JoinPoint joinPoint) {
        String method = joinPoint.getSignature().getName();
        logger.info("[ACCESS GRANTED] {}.{}() completato con successo",
                joinPoint.getTarget().getClass().getSimpleName(), method);
    }

    @AfterThrowing(
            pointcut = "execution(* com.example.petshopservice.controller.*.*(..))",
            throwing = "exception"
    )
    public void logAccessDenied(JoinPoint joinPoint, Exception exception) {
        String method = joinPoint.getSignature().getName();
        logger.warn("[ACCESS DENIED] {}.{}() - Errore: {}",
                joinPoint.getTarget().getClass().getSimpleName(),
                method,
                exception.getMessage());
    }
}