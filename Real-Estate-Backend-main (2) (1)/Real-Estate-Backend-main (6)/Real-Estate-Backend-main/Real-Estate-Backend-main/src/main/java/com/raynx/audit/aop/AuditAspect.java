
package com.raynx.audit.aop;

import com.raynx.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@Aspect
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;

    @AfterReturning("@annotation(auditLoggable)")
    public void logAction(JoinPoint joinPoint, AuditLoggable auditLoggable) {

        String action = auditLoggable.action();
        String module = auditLoggable.module();

        // Get logged-in user
        String email = "SYSTEM";
        try {
            email = SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getName();
        } catch (Exception ignored) {}

        Long referenceId = extractId(joinPoint.getArgs());

        auditService.log(
                action,
                module,
                email,
                referenceId,
                action + " performed in " + module
        );
    }

    //  Extract ID from method params
    private Long extractId(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Long) {
                return (Long) arg;
            }
        }
        return null;
    }
}
