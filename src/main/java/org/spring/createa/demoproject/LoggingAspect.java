package org.spring.createa.demoproject;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Aspect
public class LoggingAspect {

  @Around("within(org.spring.createa.demoproject..*) "
      + "&& (within(@org.springframework.stereotype.Controller *) "
      + "|| within(@org.springframework.web.bind.annotation.RestController *))")
  public Object controllerLog(ProceedingJoinPoint joinPoint) throws Throwable {
    log.info("{} invoked", joinPoint.getSignature().getName());
    return joinPoint.proceed();
  }
}
