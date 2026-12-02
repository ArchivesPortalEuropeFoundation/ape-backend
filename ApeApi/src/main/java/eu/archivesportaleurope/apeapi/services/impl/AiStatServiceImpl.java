/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.services.impl;

import eu.apenet.persistence.vo.ArchivalInstitution;
import eu.apenet.persistence.vo.Country;
import eu.archivesportaleurope.apeapi.exceptions.ResourceNotFoundException;
import eu.archivesportaleurope.apeapi.response.ArchivalInstituteResponse;
import eu.archivesportaleurope.apeapi.response.ArchivalInstitutesResponse;
import eu.archivesportaleurope.apeapi.response.CountriesResponse;
import eu.archivesportaleurope.apeapi.response.CountryResponse;
import eu.archivesportaleurope.apeapi.services.AiStatService;
import eu.archivesportaleurope.apeapi.transaction.repository.ArchivalInstituteRepo;
import eu.archivesportaleurope.apeapi.transaction.repository.CountryRepo;
import eu.archivesportaleurope.apeapi.transaction.repository.util.OffsetBasedPageRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author kaisar
 */
public class AiStatServiceImpl implements AiStatService {

    @Autowired
    ArchivalInstituteRepo archivalInstituteRepo;

    @Autowired
    CountryRepo countryRepo;

    @Override
    public ArchivalInstitutesResponse getAi(int startIndex, int limit, boolean extended, Boolean open, Integer countryId) {
        List<ArchivalInstitution> ais = archivalInstituteRepo.findByOpenDataStatus(open, countryId, new OffsetBasedPageRequest(startIndex, limit));
        int noOfInsts = archivalInstituteRepo.getCountByOpenDataStatus(open, countryId);

        ArchivalInstitutesResponse aisResponse = new ArchivalInstitutesResponse(ais, extended);
        aisResponse.setTotalResults(noOfInsts);

        return aisResponse;
    }

    @Override
    public ArchivalInstituteResponse getAiInfo(Integer instituteId) {
        ArchivalInstitution archivalInstitution = archivalInstituteRepo.findBy(instituteId);
        if (archivalInstitution == null) {
            throw new ResourceNotFoundException("No such institution exist with id: " + instituteId, "");
        }
        ArchivalInstituteResponse archivalInstituteResponse = new ArchivalInstituteResponse(archivalInstitution, true);
        return archivalInstituteResponse;
    }

    @Override
    public CountriesResponse getCountries(int startIndex, int count, String q) {

        List<Country> countries = countryRepo.findByQuery(q, new OffsetBasedPageRequest(startIndex, count));
        int noOfCountries = countryRepo.countByQuery(q);

        CountriesResponse countriesResponse = new CountriesResponse(countries);
        countriesResponse.setTotalResults(noOfCountries);

        return countriesResponse;
    }
}
