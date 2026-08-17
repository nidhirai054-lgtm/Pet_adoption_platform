package com.petadoption.adoption.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Value("${aop.slow-method-threshold-ms:500}")
    private long slowMethodThresholdMs;

    @Pointcut("within(com.petadoption.adoption.service..*) || within(com.petadoption.adoption.controller..*)")
    public void applicationLayer() {}

    @Around("applicationLayer()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("[{}] {}.{}() called with args: {}", "ENTRY", className, methodName, Arrays.toString(args));

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("[{}] {}.{}() completed in {}ms", "EXIT", className, methodName, elapsed);
            if (elapsed > slowMethodThresholdMs) {
                log.warn("[SLOW] {}.{}() took {}ms — exceeds threshold of {}ms", className, methodName, elapsed, slowMethodThresholdMs);
            }
            return result;
        } catch (Throwable ex) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("[EXCEPTION] {}.{}() threw {} after {}ms — message: {}", className, methodName, ex.getClass().getSimpleName(), elapsed, ex.getMessage());
            throw ex;
        }
    }
}
