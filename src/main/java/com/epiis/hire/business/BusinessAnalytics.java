package com.epiis.hire.business;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.epiis.hire.dto.response.ResponseRecruitmentAnalytics;
import com.epiis.hire.entity.EntityApplication;
import com.epiis.hire.entity.EntityJobOffer;
import com.epiis.hire.repository.RepositoryApplication;
import com.epiis.hire.repository.RepositoryJobOffer;

@Service
public class BusinessAnalytics {

    private final RepositoryJobOffer repositoryJobOffer;
    private final RepositoryApplication repositoryApplication;

    public BusinessAnalytics(
            RepositoryJobOffer repositoryJobOffer,
            RepositoryApplication repositoryApplication
    ) {
        this.repositoryJobOffer = repositoryJobOffer;
        this.repositoryApplication = repositoryApplication;
    }

    public ResponseRecruitmentAnalytics getRecruitmentAnalytics(String idCompany, String dateRange, String offerId) {
        ResponseRecruitmentAnalytics response = new ResponseRecruitmentAnalytics();
        
        // 1. Get company offers
        List<EntityJobOffer> offers = repositoryJobOffer.findByCompanyWithDetails(idCompany);
        
        // Filter offers if offerId is specified
        if (offerId != null && !offerId.trim().isEmpty() && !"all".equalsIgnoreCase(offerId)) {
            offers = offers.stream()
                    .filter(o -> o.getIdJobOffer().equals(offerId))
                    .collect(Collectors.toList());
        }

        List<String> offerIds = offers.stream().map(EntityJobOffer::getIdJobOffer).collect(Collectors.toList());
        
        // 2. Sum views of these offers
        long totalViews = offers.stream()
                .mapToLong(o -> o.getViews() != null ? o.getViews() : 0)
                .sum();
        response.setTotalViews(totalViews);

        // 3. Load all applications of the company and filter
        List<EntityApplication> applications = repositoryApplication.findAllByCompany(idCompany);
        
        // Filter by offers
        applications = applications.stream()
                .filter(a -> offerIds.contains(a.getIdJobOffer()))
                .collect(Collectors.toList());

        // Filter by dateRange relative to current date (2026-07-24)
        Calendar cal = Calendar.getInstance();
        if ("mes".equalsIgnoreCase(dateRange)) {
            cal.add(Calendar.DAY_OF_YEAR, -30);
        } else if ("trimestre".equalsIgnoreCase(dateRange)) {
            cal.add(Calendar.DAY_OF_YEAR, -90);
        } else if ("año".equalsIgnoreCase(dateRange)) {
            cal.add(Calendar.DAY_OF_YEAR, -365);
        } else {
            cal.add(Calendar.YEAR, -10); // show all
        }
        Date filterDate = cal.getTime();

        applications = applications.stream()
                .filter(a -> a.getAppliedAt() != null && a.getAppliedAt().after(filterDate))
                .collect(Collectors.toList());

        long totalApps = applications.size();
        response.setFunnelCandidates(totalApps);

        // Funnel calculation
        long reviewedCount = applications.stream().filter(a -> !"PENDING".equalsIgnoreCase(a.getStatus())).count();
        long interviewedCount = applications.stream().filter(a -> "INTERVIEW".equalsIgnoreCase(a.getStatus()) || "HIRED".equalsIgnoreCase(a.getStatus()) || "OFFER".equalsIgnoreCase(a.getStatus())).count();
        long hiredCount = applications.stream().filter(a -> "HIRED".equalsIgnoreCase(a.getStatus()) || "OFFER".equalsIgnoreCase(a.getStatus())).count();

        response.setFunnelReviewed(reviewedCount);
        response.setFunnelInterviewed(interviewedCount);
        response.setFunnelHired(hiredCount);

        // Cost per application (e.g. total hypothetical budget / total apps, defaulting to 4.50)
        double cost = totalApps > 0 ? Math.round((450.0 / totalApps) * 100.0) / 100.0 : 4.50;
        response.setCostPerApplication(cost);

        // Offer Acceptance Rate (HIRED / (HIRED + REJECTED) * 100)
        long rejectedCount = applications.stream().filter(a -> "REJECTED".equalsIgnoreCase(a.getStatus())).count();
        long completedProcesses = hiredCount + rejectedCount;
        double acceptanceRate = completedProcesses > 0 
                ? Math.round(((double) hiredCount / completedProcesses) * 1000.0) / 10.0 
                : 85.0; // default 85% if no completed processes
        response.setOfferAcceptanceRate(acceptanceRate);

        // Average Time to Hire (in days)
        long hiredProcessCount = applications.stream()
                .filter(a -> ("HIRED".equalsIgnoreCase(a.getStatus()) || "OFFER".equalsIgnoreCase(a.getStatus())) 
                        && a.getAppliedAt() != null && a.getUpdatedAt() != null)
                .count();

        if (hiredProcessCount > 0) {
            long totalDays = applications.stream()
                    .filter(a -> ("HIRED".equalsIgnoreCase(a.getStatus()) || "OFFER".equalsIgnoreCase(a.getStatus())) 
                            && a.getAppliedAt() != null && a.getUpdatedAt() != null)
                    .mapToLong(a -> {
                        long diffMs = a.getUpdatedAt().getTime() - a.getAppliedAt().getTime();
                        long diffDays = diffMs / (1000 * 60 * 60 * 24);
                        return diffDays > 0 ? diffDays : 1; // min 1 day
                    })
                    .sum();
            int avgDays = (int) (totalDays / hiredProcessCount);
            response.setAvgTimeToHire(avgDays > 0 ? avgDays : 12);
        } else {
            response.setAvgTimeToHire(12);
        }

        return response;
    }
}
