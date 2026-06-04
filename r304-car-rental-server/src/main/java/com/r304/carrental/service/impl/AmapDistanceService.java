package com.r304.carrental.service.impl;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.config.AmapProperties;
import com.r304.carrental.domain.dto.amap.AmapDirectionResponse;
import com.r304.carrental.domain.entity.AeStore;
import com.r304.carrental.service.DistanceService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Service
public class AmapDistanceService implements DistanceService {

    private static final String SUCCESS_STATUS = "1";

    private final RestClient restClient;
    private final AmapProperties amapProperties;
    private final MockAmapDistanceService mockAmapDistanceService;

    public AmapDistanceService(AmapProperties amapProperties,
                               MockAmapDistanceService mockAmapDistanceService) {
        this.restClient = RestClient.builder()
                .baseUrl("https://restapi.amap.com")
                .build();
        this.amapProperties = amapProperties;
        this.mockAmapDistanceService = mockAmapDistanceService;
    }

    @Override
    public BigDecimal calculateDistanceKm(AeStore fromStore, AeStore toStore) {
        if (!amapProperties.isEnabled() || !StringUtils.hasText(amapProperties.getKey())) {
            return mockAmapDistanceService.calculateDistanceKm(fromStore, toStore);
        }

        try {
            AmapDirectionResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v3/direction/driving")
                            .queryParam("key", amapProperties.getKey())
                            .queryParam("origin", buildLocation(fromStore))
                            .queryParam("destination", buildLocation(toStore))
                            .build())
                    .retrieve()
                    .body(AmapDirectionResponse.class);

            validateResponse(response);
            String distanceMeter = response.getRoute().getPaths().get(0).getDistance();
            return new BigDecimal(distanceMeter)
                    .divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
        } catch (Exception exception) {
            return mockAmapDistanceService.calculateDistanceKm(fromStore, toStore);
        }
    }

    private String buildLocation(AeStore store) {
        return store.getLng().toPlainString() + "," + store.getLat().toPlainString();
    }

    private void validateResponse(AmapDirectionResponse response) {
        if (response == null) {
            throw new BusinessException("高德地图返回为空");
        }
        if (!SUCCESS_STATUS.equals(response.getStatus())) {
            throw new BusinessException("高德地图调用失败: " + response.getInfo());
        }
        if (response.getRoute() == null || isEmpty(response.getRoute().getPaths())) {
            throw new BusinessException("高德地图未返回可用路径");
        }
    }

    private boolean isEmpty(List<?> items) {
        return items == null || items.isEmpty();
    }
}
