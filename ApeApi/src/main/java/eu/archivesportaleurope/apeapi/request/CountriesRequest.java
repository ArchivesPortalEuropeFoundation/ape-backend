/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author Mahbub
 */
@XmlRootElement
@ApiModel
public class CountriesRequest extends PageRequest {

    @ApiModelProperty(value = "The query to perform. Optional. If not provided, all countries will be returned!")
    String q;

    public void setQ(String q) {
        this.q = q;
    }

    public String getQ() {
        return q;
    }
}
