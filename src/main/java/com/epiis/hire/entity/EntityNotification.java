package com.epiis.hire.entity;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tnotification")
@Setter
@Getter
public class EntityNotification {

    @Id
    @Column(name = "idNotification")
    private String idNotification;

    @Column(name = "idCompany")
    private String idCompany;

    @Column(name = "title")
    private String title;

    @Column(name = "message")
    private String message;

    @Column(name = "isRead")
    private boolean isRead;

    @Column(name = "createdAt")
    private Date createdAt;
}
