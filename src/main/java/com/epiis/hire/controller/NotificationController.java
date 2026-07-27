package com.epiis.hire.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.epiis.hire.business.BusinessNotification;
import com.epiis.hire.dto.response.ResponseNotificationGetAll;
import com.epiis.hire.generic.ResponseGeneric;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "notification")
@Tag(name = "Notificaciones", description = "Endpoints para la gestión de notificaciones")
public class NotificationController {

    private final BusinessNotification businessNotification;

    public NotificationController(BusinessNotification businessNotification) {
        this.businessNotification = businessNotification;
    }

    @GetMapping(path = "getByCompany/{idCompany}")
    @Operation(summary = "Obtener notificaciones de una empresa", description = "Lista las notificaciones ordenadas de más reciente a más antigua")
    public ResponseEntity<ResponseNotificationGetAll> actionGetByCompany(@PathVariable String idCompany) {
        try {
            ResponseNotificationGetAll response = businessNotification.getByCompany(idCompany);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping(path = "markAsRead/{idCompany}")
    @Operation(summary = "Marcar notificaciones como leídas", description = "Marca todas las notificaciones pendientes de una empresa como leídas")
    public ResponseEntity<com.epiis.hire.dto.response.ResponseNotificationMarkRead> actionMarkAsRead(@PathVariable String idCompany) {
        try {
            businessNotification.markAsRead(idCompany);
            com.epiis.hire.dto.response.ResponseNotificationMarkRead response = new com.epiis.hire.dto.response.ResponseNotificationMarkRead();
            response.listMessage.add("Notificaciones marcadas como leídas");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
