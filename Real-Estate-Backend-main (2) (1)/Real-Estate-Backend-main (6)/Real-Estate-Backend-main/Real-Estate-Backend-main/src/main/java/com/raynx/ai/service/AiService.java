
package com.raynx.ai.service;

import com.raynx.property.entity.Property;

import java.util.List;
import java.util.Map;

public interface AiService {

    Map<String, Object> predictPrice(Long propertyId);

    List<Property> getRecommendations(Long userId);

}