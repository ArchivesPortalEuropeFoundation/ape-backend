/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.services;

import eu.archivesportaleurope.apeapi.response.ArchivalInstituteResponse;
import eu.archivesportaleurope.apeapi.response.ArchivalInstitutesResponse;
import eu.archivesportaleurope.apeapi.response.CountriesResponse;

/**
 *
 * @author kaisar
 */
//@FunctionalInterface
public interface AiStatService {

    ArchivalInstitutesResponse getAi(int startIndex, int count, boolean extended, Boolean open, Integer countryId);

    CountriesResponse getCountries(int startIndex, int count, String q);

    ArchivalInstituteResponse getAiInfo(Integer instituteId);
}
