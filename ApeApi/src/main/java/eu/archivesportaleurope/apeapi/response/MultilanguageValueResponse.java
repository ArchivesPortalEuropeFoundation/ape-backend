/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import eu.apenet.dpt.utils.eag2012.Eag;
import eu.apenet.dpt.utils.eag2012.Location;
import eu.apenet.dpt.utils.eag2012.Repositories;
import eu.apenet.dpt.utils.eag2012.Repository;
import eu.apenet.persistence.vo.ArchivalInstitution;
import eu.apenet.persistence.vo.Ead3;
import eu.apenet.persistence.vo.FindingAid;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.io.FileUtils;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author kaisar
 */
public class MultilanguageValueResponse {

    @ApiModelProperty(value = "Value")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String value;
    @ApiModelProperty(value = "Language")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String lang;

    public MultilanguageValueResponse (String value, String lang){
        this.value = value;
        this.lang = lang;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getValue() {
        return value;
    }

    public String getLang() {
        return lang;
    }
}
