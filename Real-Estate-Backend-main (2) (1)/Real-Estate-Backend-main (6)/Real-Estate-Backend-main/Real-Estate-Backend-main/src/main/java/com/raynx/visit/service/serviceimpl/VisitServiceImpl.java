package com.raynx.visit.service.serviceimpl;

import com.raynx.notification.service.NotificationService;
import com.raynx.visit.dto.CreateVisitRequest;
import com.raynx.visit.entity.Visit;
import com.raynx.visit.repository.VisitRepository;
import com.raynx.visit.service.VisitService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VisitServiceImpl implements VisitService {

    private final VisitRepository visitRepository;
    private final NotificationService notificationService;

    @Override
    public Visit scheduleVisit(CreateVisitRequest request, Long buyerId) {

        Visit visit = Visit.builder()
                .propertyId(request.getPropertyId())
                .agentId(request.getAgentId())
                .buyerId(buyerId)
                .visitTime(request.getVisitTime())
                .status("REQUESTED")
                .build();

        Visit savedVisit = visitRepository.save(visit);

        //  Notify agent about new visit request
        notificationService.sendNotification(
                request.getAgentId(),
                "VISIT_REQUESTED",
                "A new property visit has been requested for property ID "
                        + request.getPropertyId()
        );

        return savedVisit;
    }

    @Override
    public List<Visit> getBuyerVisits(Long buyerId) {
        return visitRepository.findByBuyerId(buyerId);
    }

    @Override
    public List<Visit> getAgentVisits(Long agentId) {
        return visitRepository.findByAgentId(agentId);
    }

    @Override
    public Visit getVisit(Long id) {

        return visitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Visit not found"));
    }

    @Override
    public Visit updateVisit(Long id, CreateVisitRequest request) {

        Visit visit = getVisit(id);

        visit.setVisitTime(request.getVisitTime());

        Visit updatedVisit = visitRepository.save(visit);

        // 🔔 Notify agent and buyer about reschedule
        notificationService.sendNotification(
                visit.getAgentId(),
                "VISIT_RESCHEDULED",
                "Visit has been rescheduled."
        );

        notificationService.sendNotification(
                visit.getBuyerId(),
                "VISIT_RESCHEDULED",
                "Your property visit has been rescheduled."
        );

        return updatedVisit;
    }

    @Override
    public Visit cancelVisit(Long id) {

        Visit visit = getVisit(id);

        visit.setStatus("CANCELLED");

        Visit savedVisit = visitRepository.save(visit);

        //  Notify both agent and buyer
        notificationService.sendNotification(
                visit.getAgentId(),
                "VISIT_CANCELLED",
                "A scheduled property visit has been cancelled."
        );

        notificationService.sendNotification(
                visit.getBuyerId(),
                "VISIT_CANCELLED",
                "Your property visit has been cancelled."
        );

        return savedVisit;
    }

    @Override
    public Visit confirmVisit(Long id) {

        Visit visit = getVisit(id);

        visit.setStatus("CONFIRMED");

        Visit savedVisit = visitRepository.save(visit);

        //  Notify buyer that agent confirmed visit
        notificationService.sendNotification(
                visit.getBuyerId(),
                "VISIT_CONFIRMED",
                "Your property visit has been confirmed."
        );

        return savedVisit;
    }
}