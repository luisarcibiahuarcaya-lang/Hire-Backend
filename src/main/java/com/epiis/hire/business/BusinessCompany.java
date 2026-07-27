package com.epiis.hire.business;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epiis.hire.dto.request.RequestCompanyRegister;
import com.epiis.hire.dto.request.RequestCompanyUpdate;
import com.epiis.hire.dto.response.ResponseCompanyRegister;
import com.epiis.hire.dto.response.ResponseCompanyGet;
import com.epiis.hire.dto.response.ResponseCompanyUpdate;
import com.epiis.hire.entity.EntityCompany;
import com.epiis.hire.entity.EntityUser;
import com.epiis.hire.repository.RepositoryCompany;
import com.epiis.hire.repository.RepositoryUser;
import com.epiis.hire.repository.RepositoryJobOffer;
import com.epiis.hire.repository.RepositoryApplication;
import com.epiis.hire.dto.response.ResponseCompanyGet.ActivityItem;
import com.epiis.hire.staticdata.EnumRole;

@Service
public class BusinessCompany {

    private final RepositoryUser repositoryUser;
    private final RepositoryCompany repositoryCompany;
    private final RepositoryJobOffer repositoryJobOffer;
    private final RepositoryApplication repositoryApplication;
    private final PasswordEncoder passwordEncoder;

    public BusinessCompany(
            RepositoryUser repositoryUser,
            RepositoryCompany repositoryCompany,
            RepositoryJobOffer repositoryJobOffer,
            RepositoryApplication repositoryApplication,
            PasswordEncoder passwordEncoder
    ) {
        this.repositoryUser = repositoryUser;
        this.repositoryCompany = repositoryCompany;
        this.repositoryJobOffer = repositoryJobOffer;
        this.repositoryApplication = repositoryApplication;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ResponseCompanyRegister register(RequestCompanyRegister request) {
        ResponseCompanyRegister response = new ResponseCompanyRegister();

        if (repositoryUser.existsByEmail(request.getEmail())) {
            response.listMessage.add("Ya existe una cuenta registrada con ese correo empresarial.");
            return response;
        }

        Date now = new Date();

        EntityUser entityUser = new EntityUser();
        entityUser.setIdUser(UUID.randomUUID().toString());
        entityUser.setFirstName(request.getName());
        entityUser.setSurName("");
        entityUser.setEmail(request.getEmail());
        entityUser.setPassword(passwordEncoder.encode(request.getPassword()));
        entityUser.setRole(EnumRole.COMPANY.toString());
        entityUser.setActive(true);
        entityUser.setCreatedAt(now);
        entityUser.setUpdatedAt(now);
        repositoryUser.save(entityUser);

        EntityCompany entityCompany = new EntityCompany();
        entityCompany.setIdCompany(UUID.randomUUID().toString());
        entityCompany.setIdUser(entityUser.getIdUser());
        entityCompany.setName(request.getName());
        entityCompany.setRuc(request.getRuc());
        entityCompany.setPhone(request.getPhone());
        entityCompany.setDescription(request.getDescription());
        entityCompany.setSector(request.getSector());
        entityCompany.setLocation(request.getLocation());
        entityCompany.setWebsite(request.getWebsite());
        entityCompany.setApproved(false);
        entityCompany.setCreatedAt(now);
        entityCompany.setUpdatedAt(now);
        repositoryCompany.save(entityCompany);

        response.setIdUser(entityUser.getIdUser());
        response.setIdCompany(entityCompany.getIdCompany());
        response.setEmail(entityUser.getEmail());
        response.success();
        response.listMessage.add("Cuenta de empresa creada. Queda pendiente de aprobación por el equipo de PrimeHire.");

        return response;
    }

    public ResponseCompanyGet getById(String idCompany) {
        ResponseCompanyGet response = new ResponseCompanyGet();
        java.util.Optional<EntityCompany> opt = repositoryCompany.findById(idCompany);
        if (opt.isEmpty()) {
            response.listMessage.add("No se encontró el perfil de la empresa.");
            return response;
        }
        EntityCompany entity = opt.get();
        response.setIdCompany(entity.getIdCompany());
        response.setIdUser(entity.getIdUser());
        response.setName(entity.getName());
        response.setRuc(entity.getRuc());
        response.setPhone(entity.getPhone());
        response.setDescription(entity.getDescription());
        response.setSector(entity.getSector());
        response.setLocation(entity.getLocation());
        response.setWebsite(entity.getWebsite());
        response.setLogoUrl(entity.getLogoUrl());
        response.setBannerUrl(entity.getBannerUrl());
        response.setGalleryUrls(entity.getGalleryUrls());
        response.setApproved(entity.getApproved() != null ? entity.getApproved() : false);

        // Fetch Stats & Recent Activity (in try-catch so profile always loads)
        try {
            long activeOffers = repositoryJobOffer.countByIdCompanyAndStatus(idCompany, "PUBLISHED");
            long totalApps = repositoryApplication.countByCompany(idCompany);
            response.setActiveOffersCount(activeOffers);
            response.setTotalApplicationsCount(totalApps);

            // Fetch Recent Activity
            List<ActivityItem> activityList = new java.util.ArrayList<>();
            SimpleDateFormat dtFmt = new SimpleDateFormat("dd 'de' MMM, yyyy");

            // 1. Account verification activity
            ActivityItem verifyAct = new ActivityItem();
            verifyAct.setIcon("pi pi-check-circle");
            verifyAct.setIconColor("#10B981");
            if (entity.getApproved() != null && entity.getApproved()) {
                verifyAct.setDescription("Verificación de cuenta completada");
            } else {
                verifyAct.setDescription("Cuenta en espera de verificación");
            }
            verifyAct.setTimeAgo(entity.getCreatedAt() != null ? dtFmt.format(entity.getCreatedAt()) : "Reciente");
            activityList.add(verifyAct);

            // 2. Latest published offer activity
            List<com.epiis.hire.entity.EntityJobOffer> offers = repositoryJobOffer.findByCompanyWithDetails(idCompany);
            if (!offers.isEmpty()) {
                com.epiis.hire.entity.EntityJobOffer latestOffer = offers.get(0);
                ActivityItem offerAct = new ActivityItem();
                offerAct.setIcon("pi pi-plus-circle");
                offerAct.setIconColor("#2563EB");
                offerAct.setDescription("Nueva oferta: " + latestOffer.getTitle());
                Date offerDate = latestOffer.getPublishedAt() != null ? latestOffer.getPublishedAt() : latestOffer.getCreatedAt();
                offerAct.setTimeAgo(offerDate != null ? dtFmt.format(offerDate) : "Reciente");
                activityList.add(offerAct);
            }

            // 3. Latest 3 applications activities
            List<com.epiis.hire.entity.EntityApplication> apps = repositoryApplication.findLatestByCompany(idCompany, org.springframework.data.domain.PageRequest.of(0, 3));
            for (com.epiis.hire.entity.EntityApplication app : apps) {
                ActivityItem appAct = new ActivityItem();
                appAct.setIcon("pi pi-users");
                appAct.setIconColor("#8B5CF6");
                String candidateName = app.getParentUser() != null ? app.getParentUser().getFirstName() + " " + app.getParentUser().getSurName() : "Candidato";
                String jobTitle = app.getParentJobOffer() != null ? app.getParentJobOffer().getTitle() : "Oferta";
                appAct.setDescription("Nuevo postulante (" + candidateName + ") en '" + jobTitle + "'");
                appAct.setTimeAgo(app.getAppliedAt() != null ? dtFmt.format(app.getAppliedAt()) : "Reciente");
                activityList.add(appAct);
            }

            response.setRecentActivity(activityList);
        } catch (Exception e) {
            // Stats/activity failed — profile data still returns correctly
            System.err.println("[WARN] Could not load company stats for " + idCompany + ": " + e.getMessage());
            response.setActiveOffersCount(0);
            response.setTotalApplicationsCount(0);
            response.setRecentActivity(new java.util.ArrayList<>());
        }

        response.success();
        return response;
    }

    @Transactional
    public ResponseCompanyUpdate update(RequestCompanyUpdate request) {
        ResponseCompanyUpdate response = new ResponseCompanyUpdate();
        java.util.Optional<EntityCompany> opt = repositoryCompany.findById(request.getIdCompany());
        if (opt.isEmpty()) {
            response.listMessage.add("No se encontró el perfil de la empresa a actualizar.");
            return response;
        }
        EntityCompany entity = opt.get();
        entity.setName(request.getName());
        entity.setRuc(request.getRuc());
        entity.setPhone(request.getPhone());
        entity.setSector(request.getSector());
        entity.setLocation(request.getLocation());
        entity.setWebsite(request.getWebsite());
        entity.setLogoUrl(request.getLogoUrl());
        entity.setBannerUrl(request.getBannerUrl());
        entity.setGalleryUrls(request.getGalleryUrls());
        entity.setDescription(request.getDescription());
        entity.setUpdatedAt(new Date());
        repositoryCompany.save(entity);

        // Also update the firstName in tuser (which stores the company name for company logins)
        java.util.Optional<EntityUser> optUser = repositoryUser.findById(entity.getIdUser());
        if (optUser.isPresent()) {
            EntityUser user = optUser.get();
            user.setFirstName(request.getName());
            user.setUpdatedAt(new Date());
            repositoryUser.save(user);
        }

        response.setIdCompany(entity.getIdCompany());
        response.success();
        response.listMessage.add("Perfil de empresa actualizado correctamente.");
        return response;
    }
}
