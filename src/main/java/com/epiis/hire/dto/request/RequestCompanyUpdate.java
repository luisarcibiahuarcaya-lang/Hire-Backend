package com.epiis.hire.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestCompanyUpdate {

    @NotBlank(message = "El ID de la empresa es obligatorio")
    private String idCompany;

    @NotBlank(message = "El nombre de la empresa es obligatorio")
    private String name;

    @NotBlank(message = "El sector es obligatorio")
    private String sector;

    private String ruc;

    private String phone;

    private String location;

    private String website;

    private String logoUrl;

    private String bannerUrl;

    private String galleryUrls;

    private String description;
}
