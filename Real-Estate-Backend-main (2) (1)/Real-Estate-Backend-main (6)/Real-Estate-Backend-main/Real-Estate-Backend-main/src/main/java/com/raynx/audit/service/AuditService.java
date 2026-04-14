package com.raynx.audit.service;

import com.raynx.audit.entity.AuditLog;

import java.util.List;

public interface AuditService {

    void log(String action,
             String module,
             String performedBy,
             Long referenceId,
             String details);

    List<AuditLog> getAllLogs();

    List<AuditLog> getLogsByUser(String email);
}

