package org.spring.createa.demoproject;

import java.util.logging.Logger;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {

  private Logger logger = Logger.getLogger(LoggingAspect.class.getName());

  @Around("within(org.spring.createa.demoproject..*) "
      + "&& (within(@org.springframework.stereotype.Controller *) "
      + "|| within(@org.springframework.web.bind.annotation.RestController *))")
  public Object controllerLog(ProceedingJoinPoint joinPoint) throws Throwable {
    logger.info(joinPoint.getSignature().getName() + " invoked");
    return joinPoint.proceed();
  }
}
