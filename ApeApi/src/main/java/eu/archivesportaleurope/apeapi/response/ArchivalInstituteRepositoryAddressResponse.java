/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModelProperty;

/**
 *
 * @author kaisar
 */
public class ArchivalInstituteRepositoryAddressResponse {

    @ApiModelProperty(value = "The street")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String street;

    @ApiModelProperty(value = "The city or town")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String city;

    @ApiModelProperty(value = "The country")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String country;

    @ApiModelProperty(value = "The type of the address (visitor's address, postal address, etc.)")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String type;

    @ApiModelProperty(value = "The latitude")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String latitude;

    @ApiModelProperty(value = "The longitude")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String longitude;

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public String getType() {
        return type;
    }

    public String getLatitude() {
        return latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }
}
