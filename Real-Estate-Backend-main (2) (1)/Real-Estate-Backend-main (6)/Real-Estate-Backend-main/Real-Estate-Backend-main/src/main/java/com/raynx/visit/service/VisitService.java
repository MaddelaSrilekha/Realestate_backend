package com.raynx.visit.service;

import com.raynx.visit.dto.CreateVisitRequest;
import com.raynx.visit.entity.Visit;

import java.util.List;

public interface VisitService {

    Visit scheduleVisit(CreateVisitRequest request, Long buyerId);

    List<Visit> getBuyerVisits(Long buyerId);

    List<Visit> getAgentVisits(Long agentId);

    Visit getVisit(Long id);

    Visit updateVisit(Long id, CreateVisitRequest request);

    Visit cancelVisit(Long id);

    Visit confirmVisit(Long id);
}