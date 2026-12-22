package com.carbongate.reporting.statistics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/statistics")
public class SavingsStatisticsController {

    private final SavingsStatisticsService statisticsService;

    public SavingsStatisticsController(SavingsStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/default-vs-actual-savings")
    public SavingsStatisticsResponse getSavingsStatistics(
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "false") boolean verifiedOnly,
            @RequestParam(required = false) BigDecimal certificatePriceEur) {
        return statisticsService.summarize(year, verifiedOnly, certificatePriceEur);
    }
}
