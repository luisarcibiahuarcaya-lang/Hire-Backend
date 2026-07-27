package com.epiis.hire.dto.response;

import com.epiis.hire.generic.ResponseGeneric;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseRecruitmentAnalytics extends ResponseGeneric {
    private int avgTimeToHire;
    private double offerAcceptanceRate;
    private long totalViews;
    private double costPerApplication;

    private long funnelCandidates;
    private long funnelReviewed;
    private long funnelInterviewed;
    private long funnelHired;
}
