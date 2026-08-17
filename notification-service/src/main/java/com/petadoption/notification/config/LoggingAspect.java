package com.petadoption.notification.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("within(com.petadoption.notification.service..*) || within(com.petadoption.notification.controller..*)") 
    public void applicationLayer() {}

    @Around("applicationLayer()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("[ENTRY] {}.{}()", className, methodName);
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.info("[EXIT] {}.{}() completed in {}ms", className, methodName, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            log.error("[EXCEPTION] {}.{}() threw {}: {}", className, methodName, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }
}
