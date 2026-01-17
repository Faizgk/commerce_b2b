package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.AnalyticsResponse;
import org.springframework.stereotype.Service;

@Service
public interface AnalyticsService {
    AnalyticsResponse getAdminAnalytics(long from, long to);
}
