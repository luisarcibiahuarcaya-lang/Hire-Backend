package com.epiis.hire.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.epiis.hire.business.BusinessAnalytics;
import com.epiis.hire.dto.response.ResponseRecruitmentAnalytics;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "analytics")
@Tag(name = "Analíticas", description = "Endpoints para obtener analíticas y estadísticas de reclutamiento")
public class AnalyticsController {

    private final BusinessAnalytics businessAnalytics;

    public AnalyticsController(BusinessAnalytics businessAnalytics) {
        this.businessAnalytics = businessAnalytics;
    }

    @GetMapping(path = "recruitment")
    @Operation(summary = "Obtener estadísticas de reclutamiento", description = "Devuelve los KPIs y datos del embudo de la empresa")
    public ResponseEntity<ResponseRecruitmentAnalytics> actionGetRecruitmentAnalytics(
            @RequestParam(name = "idCompany") String idCompany,
            @RequestParam(name = "dateRange", required = false, defaultValue = "mes") String dateRange,
            @RequestParam(name = "offerId", required = false, defaultValue = "all") String offerId) {
        try {
            ResponseRecruitmentAnalytics response = businessAnalytics.getRecruitmentAnalytics(idCompany, dateRange, offerId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
