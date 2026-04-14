package com.raynx.scheduler;

import com.raynx.adminconfig.service.SystemConfigService;
import com.raynx.common.enums.PropertyStatus;
import com.raynx.common.enums.UserRole;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class PropertyScheduler {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final SystemConfigService systemConfigService;

    // ⏱ EVERY 1 MIN FOR TEST
    @Scheduled(fixedRate = 3600000)
    public void autoAssignUnassignedProperties() {

//        System.out.println(" Scheduler running...");

        List<Property> properties =
                propertyRepository.findAllByStatusAndAssignedAgentIsNullAndCreatedAtBefore(
                        PropertyStatus.CREATED,
                        LocalDateTime.now().minusHours(24)
                );

        List<User> agents = userRepository.findByRole(UserRole.AGENT);

        if (agents.isEmpty()) return;

        for (Property property : properties) {

            int lastIndex = systemConfigService.getLastAssignedAgentIndex();
            int nextIndex = (lastIndex + 1) % agents.size();

            User nextAgent = agents.get(nextIndex);

            property.setAssignedAgent(nextAgent);
            property.setAssignedAt(LocalDateTime.now());
            property.setStatus(PropertyStatus.ASSIGNED_TO_AGENT);

            propertyRepository.save(property);

            systemConfigService.setLastAssignedAgentIndex(nextIndex);
        }
    }
}