/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.transaction.repository;

import eu.apenet.persistence.vo.ArchivalInstitution;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author kaisar
 */
public interface ArchivalInstituteRepo extends JpaRepository<ArchivalInstitution, Integer> {

    @Transactional
    @Query("select a from ArchivalInstitution a where aiId = ?")
    ArchivalInstitution findBy(Integer id);

//    @Transactional
//    @Query("select a from ArchivalInstitution a where openDataEnabled = ?")
//    List<ArchivalInstitution> findByOpenDataStatus(Boolean status, Pageable pageable);

//    @Transactional
//    @Query("select count(*) from ArchivalInstitution a where openDataEnabled = ?")
//    int getCountByOpenDataStatus(Boolean status);

    @Transactional
    @Query("select a from ArchivalInstitution a where a.group = false and a.eagPath is not null and (" +
            "(:status is null and :countryId is null) or " +
            "("+
            "("+
            ":status is null or " +
            "(:status = true and a.openDataEnabled = true) or " +
            "(:status = false and (a.openDataEnabled = false or a.openDataEnabled is null))" +
            ")" +
            " and " +
            "("+
            ":countryId is null or a.countryId = :countryId" +
            ")" +
            ")" +
            ")"
        )
    List<ArchivalInstitution> findByOpenDataStatus(@Param("status") Boolean status, @Param("countryId") Integer countryId, Pageable pageable);

    @Transactional
//    @Query("select count(a) from ArchivalInstitution a where " +
//            ":status is null or " +
//            "(:status = true and a.openDataEnabled = true) or " +
//            "(:status = false and (a.openDataEnabled = false or a.openDataEnabled is null))")
    @Query("select count(a) from ArchivalInstitution a where a.group = false and a.eagPath is not null and (" +
            "(:status is null and :countryId is null) or " +
            "("+
            "("+
            ":status is null or " +
            "(:status = true and a.openDataEnabled = true) or " +
            "(:status = false and (a.openDataEnabled = false or a.openDataEnabled is null))" +
            ")" +
            " and " +
            "("+
            ":countryId is null or a.countryId = :countryId" +
            ")" +
            ")" +
            ")"
    )
    int getCountByOpenDataStatus(@Param("status") Boolean status, @Param("countryId") Integer countryId);

    @Transactional
    @Query("select a from ArchivalInstitution a")
    List<ArchivalInstitution> findByAll(Pageable pageable);

    @Transactional
    @Query("select count(*) from ArchivalInstitution a")
    int getCountAll();
}
