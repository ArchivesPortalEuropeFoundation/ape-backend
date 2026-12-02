/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Mahbub
 */
@XmlRootElement
@ApiModel
public class InstitutesRequest extends PageRequest {

    @ApiModelProperty(value = "If extended information about institutions need to be returned. Default: false")
    boolean extended = false;

    @ApiModelProperty(value = "If open data are available from the institute. Optional. If not provided, all Institutes will be returned.")
    Boolean openData;

    @ApiModelProperty(value = "Country ID of the institutions that need to be returned. Optional. If not provided, all Institutes will be returned.")
    Integer countryId;

    public void setExtended(boolean extended) {
        this.extended = extended;
    }

    public boolean isExtended() {
        return extended;
    }

    public void setOpenData(Boolean openData) {
        this.openData = openData;
    }

    public void setCountryId(Integer countryId) {
        this.countryId = countryId;
    }

    public Boolean getOpenData() {
        return openData;
    }

    public Integer getCountryId() {
        return countryId;
    }
}
