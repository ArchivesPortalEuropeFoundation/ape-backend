/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.response;

import eu.apenet.persistence.vo.ArchivalInstitution;
import eu.apenet.persistence.vo.Country;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author kaisar
 */
public class CountriesResponse {

    @ApiModelProperty(required = true, value = "Total number of countried found.")
    private long totalResults;
    @ApiModelProperty(required = true, value = "Array of search result, total number of elements can be less than query limit.")
    private List<CountryResponse> countries;

    public CountriesResponse() {
        this.countries = new ArrayList<>();
    }

    public CountriesResponse(List<Country> countries) {
        this();
        for (Country country : countries) {
            this.countries.add(new CountryResponse(country));
        }
    }

    public long getTotalResults() {
        return totalResults;
    }

    public final void setTotalResults(long totalResults) {
        this.totalResults = totalResults;
    }

    public void setCountries(List<CountryResponse> countries) {
        this.countries = countries;
    }

    public List<CountryResponse> getCountries() {
        return countries;
    }
}
