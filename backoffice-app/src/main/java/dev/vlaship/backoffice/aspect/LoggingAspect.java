package dev.vlaship.backoffice.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    @Around("execution(public * dev.vlaship.backoffice.controller.*.*(..)) || execution(public * dev.vlaship.backoffice.facade.*.*(..)) || execution(public * dev.vlaship.backoffice.service.*.*(..))")
    public Object logging(final ProceedingJoinPoint pjp) throws Throwable {
        var log = logger(pjp);
        var method = ((MethodSignature) pjp.getSignature()).getMethod();
        log.debug("{} {}", method.getName(), Arrays.toString(pjp.getArgs()));
        var start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            log.debug("{} completed in {}ms", method.getName(), System.currentTimeMillis() - start);
        }
    }

    private Logger logger(ProceedingJoinPoint pjp) {
        return LoggerFactory.getLogger(pjp.getTarget().getClass());
    }
}
