package com.attraction.session14_bai05.service;

import com.attraction.session14_bai05.repository.AuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Long orderId, Long vendorId, String stage, String status, String message) {
        auditRepository.insert(orderId, vendorId, stage, status, message);
    }
}

