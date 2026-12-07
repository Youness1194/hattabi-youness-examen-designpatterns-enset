package com.logistics.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import java.util.*;
import java.util.logging.Logger;

@Aspect
@DeclarePrecedence("com.logistics.aspect.LoggingAspect, com.logistics.aspect.SecurityAspect")
public class LoggingAspect {
    public static final List<String> JOURNAL = Collections.synchronizedList(new ArrayList<>());
    private static final Logger LOG = Logger.getLogger("logistics");

    @Pointcut("(execution(* com.logistics.model..*.*(..)) || execution(* com.logistics.pricing..*.*(..)))"
            + " && !execution(String *.toString()) && !execution(boolean *.equals(Object))"
            + " && !execution(int *.hashCode())")
    void methodesDuModele() {
    }

    @Around("methodesDuModele()")
    public Object journaliser(ProceedingJoinPoint pjp) throws Throwable {
        String methode = pjp.getSignature().getDeclaringType().getSimpleName()
                + "." + pjp.getSignature().getName();
        try {
            Object result = pjp.proceed();
            log(methode + " -> SUCCES");
            return result;
        } catch (Throwable t) {
            log(methode + " -> EXCEPTION " + t.getClass().getSimpleName() + ": " + t.getMessage());
            throw t;
        }
    }

    private void log(String ligne) {
        JOURNAL.add(ligne);
        LOG.info(ligne);
    }
}