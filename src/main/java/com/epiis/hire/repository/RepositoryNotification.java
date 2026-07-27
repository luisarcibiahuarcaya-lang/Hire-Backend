package com.epiis.hire.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.epiis.hire.entity.EntityNotification;

@Repository
public interface RepositoryNotification extends JpaRepository<EntityNotification, String> {
    List<EntityNotification> findByIdCompanyOrderByCreatedAtDesc(String idCompany);
}
