package com.epiis.hire.business;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.epiis.hire.dto.response.ResponseNotificationGetAll;
import com.epiis.hire.dto.response.ResponseNotificationGetAll.NotificationItem;
import com.epiis.hire.entity.EntityApplication;
import com.epiis.hire.entity.EntityNotification;
import com.epiis.hire.repository.RepositoryApplication;
import com.epiis.hire.repository.RepositoryNotification;

@Service
public class BusinessNotification {

    private final RepositoryNotification repositoryNotification;
    private final RepositoryApplication repositoryApplication;

    public BusinessNotification(
            RepositoryNotification repositoryNotification,
            RepositoryApplication repositoryApplication
    ) {
        this.repositoryNotification = repositoryNotification;
        this.repositoryApplication = repositoryApplication;
    }

    @Transactional
    public ResponseNotificationGetAll getByCompany(String idCompany) {
        // 1. Get all applications of the company
        List<EntityApplication> applications = repositoryApplication.findAllByCompany(idCompany);
        
        // 2. Sync: for each application, ensure a notification exists in tnotification
        for (EntityApplication app : applications) {
            String idApp = app.getIdApplication();
            boolean exists = repositoryNotification.existsById(idApp);
            if (!exists) {
                EntityNotification notif = new EntityNotification();
                notif.setIdNotification(idApp);
                notif.setIdCompany(idCompany);
                notif.setTitle("Nuevo candidato postulado");
                
                String candidateName = "";
                if (app.getParentUser() != null) {
                    candidateName = app.getParentUser().getFirstName() + " " + app.getParentUser().getSurName();
                } else {
                    candidateName = "Un candidato";
                }
                
                String jobTitle = "";
                if (app.getParentJobOffer() != null) {
                    jobTitle = app.getParentJobOffer().getTitle();
                } else {
                    jobTitle = "una vacante";
                }
                
                notif.setMessage(candidateName + " se ha postulado para " + jobTitle + ".");
                notif.setRead(false);
                notif.setCreatedAt(app.getAppliedAt() != null ? app.getAppliedAt() : new java.util.Date());
                
                repositoryNotification.save(notif);
            }
        }
        
        // 3. Remove old/mock notifications that do not correspond to any active application of the company
        List<EntityNotification> existingNotifs = repositoryNotification.findByIdCompanyOrderByCreatedAtDesc(idCompany);
        List<String> activeAppIds = applications.stream()
                .map(EntityApplication::getIdApplication)
                .collect(Collectors.toList());
                
        for (EntityNotification notif : existingNotifs) {
            if (!activeAppIds.contains(notif.getIdNotification())) {
                repositoryNotification.delete(notif);
            }
        }
        
        // 4. Retrieve fresh list of notifications
        ResponseNotificationGetAll response = new ResponseNotificationGetAll();
        List<EntityNotification> syncedNotifs = repositoryNotification.findByIdCompanyOrderByCreatedAtDesc(idCompany);
        
        for (EntityNotification entity : syncedNotifs) {
            NotificationItem item = new NotificationItem();
            item.setIdNotification(entity.getIdNotification());
            item.setTitle(entity.getTitle());
            item.setMessage(entity.getMessage());
            item.setRead(entity.isRead());
            item.setCreatedAt(entity.getCreatedAt());
            response.getListNotification().add(item);
        }
        
        return response;
    }

    @Transactional
    public void markAsRead(String idCompany) {
        List<EntityNotification> entities = repositoryNotification.findByIdCompanyOrderByCreatedAtDesc(idCompany);
        for (EntityNotification entity : entities) {
            if (!entity.isRead()) {
                entity.setRead(true);
                repositoryNotification.save(entity);
            }
        }
    }
}
