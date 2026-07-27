package com.epiis.hire.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epiis.hire.entity.EntityApplication;

@Repository
public interface RepositoryApplication extends JpaRepository<EntityApplication, String> {

    boolean existsByIdJobOfferAndIdUser(String idJobOffer, String idUser);

    @Query("SELECT a FROM EntityApplication a "
         + "LEFT JOIN FETCH a.parentJobOffer jo "
         + "LEFT JOIN FETCH jo.parentCompany "
         + "WHERE a.idUser = :idUser "
         + "ORDER BY a.appliedAt DESC")
    List<EntityApplication> findByUserWithDetails(String idUser);

    @Query("SELECT a FROM EntityApplication a "
         + "LEFT JOIN FETCH a.parentUser "
         + "LEFT JOIN FETCH a.parentJobOffer "
         + "WHERE a.idJobOffer = :idJobOffer "
         + "ORDER BY a.appliedAt DESC")
    List<EntityApplication> findByJobOfferWithDetails(String idJobOffer);

    @Query("SELECT a FROM EntityApplication a "
         + "JOIN FETCH a.parentJobOffer jo "
         + "LEFT JOIN FETCH a.parentUser "
         + "WHERE jo.idCompany = :idCompany "
         + "ORDER BY a.appliedAt DESC")
    List<EntityApplication> findAllByCompany(String idCompany);

    @Query("SELECT COUNT(a) FROM EntityApplication a JOIN a.parentJobOffer jo WHERE jo.idCompany = :idCompany")
    long countByCompany(String idCompany);

    @Query("SELECT a FROM EntityApplication a "
         + "JOIN FETCH a.parentJobOffer jo "
         + "LEFT JOIN FETCH a.parentUser "
         + "WHERE jo.idCompany = :idCompany "
         + "ORDER BY a.appliedAt DESC")
    List<EntityApplication> findLatestByCompany(String idCompany, Pageable pageable);

    Optional<EntityApplication> findByIdApplication(String idApplication);

    long countByIdJobOffer(String idJobOffer);
}

