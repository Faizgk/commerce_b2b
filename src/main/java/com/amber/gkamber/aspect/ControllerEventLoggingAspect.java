package com.amber.gkamber.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class ControllerEventLoggingAspect {

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void allRestControllers() {}

    @Around("allRestControllers()")
    public Object logControllerEvents(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String controllerName = signature.getDeclaringTypeName();
        String methodName = signature.getName();

        log.info("🎯 Controller Call: {}.{}()", controllerName, methodName);

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - startTime;
        log.info("✅ {}.{}() completed in {} ms", controllerName, methodName, duration);

        return result;
    }
}
