package com.raynx.audit.service.serviceimpl;

import com.raynx.audit.entity.AuditLog;
import com.raynx.audit.repository.AuditLogRepository;
import com.raynx.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public void log(String action,
                    String module,
                    String performedBy,
                    Long referenceId,
                    String details) {

        AuditLog log = AuditLog.builder()
                .action(action)
                .module(module)
                .performedBy(performedBy)
                .referenceId(referenceId)
                .details(details)
                .build();

        auditLogRepository.save(log);
    }

    @Override
    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public List<AuditLog> getLogsByUser(String email) {
        return auditLogRepository.findByPerformedBy(email);
    }
}