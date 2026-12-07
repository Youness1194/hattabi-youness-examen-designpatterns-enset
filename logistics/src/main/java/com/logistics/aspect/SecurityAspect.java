package com.logistics.aspect;

import com.logistics.security.Role;
import com.logistics.security.SecurityContext;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;

@Aspect
public class SecurityAspect {

    @Pointcut("execution(* com.logistics.model.Expedition.expedier(..))"
            + " || execution(* com.logistics.model.Expedition.confirmerLivraison(..))")
    void operationsSensibles() {
    }

    @Before("operationsSensibles()")
    public void controlerAcces(JoinPoint jp) {
        if (!SecurityContext.INSTANCE.aLeRole(Role.AGENT))
            throw new SecurityException("Acces refuse: le role AGENT est requis pour "
                    + jp.getSignature().getName());
    }
}