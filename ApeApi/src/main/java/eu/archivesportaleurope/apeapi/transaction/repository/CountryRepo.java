/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.transaction.repository;

import eu.apenet.persistence.vo.ArchivalInstitution;
import eu.apenet.persistence.vo.Country;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 * @author kaisar
 */
public interface CountryRepo extends JpaRepository<Country, Integer> {
    @Transactional
//    @Query("select c from Country c where " +
//            ":q is null or " +
//            "upper(c.cname) like upper(concat('%', :q, '%')) or " +
//            "upper(c.isoname) = upper(:q)"
//    )
    @Query("select c from Country c where " +
            ":q is null or " +
            "lower(c.cname) like concat('%', lower(:q), '%') or " +
            "lower(c.isoname) = lower(:q)"
    )
    List<Country> findByQuery(@Param("q") String q, Pageable pageable);


    @Transactional
    @Query("select count(c) from Country c where " +
            ":q is null or " +
            "lower(c.cname) like concat('%', lower(:q), '%') or " +
            "lower(c.isoname) = lower(:q)"
    )
    int countByQuery(@Param("q") String q);
}
