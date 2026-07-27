package com.epiis.hire.dto.response;

import com.epiis.hire.generic.ResponseGeneric;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseCompanyGet extends ResponseGeneric {
    private String idCompany;
    private String idUser;
    private String name;
    private String ruc;
    private String phone;
    private String description;
    private String sector;
    private String location;
    private String website;
    private String logoUrl;
    private String bannerUrl;
    private String galleryUrls;
    private boolean approved;

    private long activeOffersCount;
    private long totalApplicationsCount;
    private java.util.List<ActivityItem> recentActivity = new java.util.ArrayList<>();

    @Getter
    @Setter
    public static class ActivityItem {
        private String icon;
        private String iconColor;
        private String description;
        private String timeAgo;
    }
}
