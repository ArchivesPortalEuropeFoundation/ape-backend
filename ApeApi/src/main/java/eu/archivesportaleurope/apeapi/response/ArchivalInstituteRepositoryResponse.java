/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import eu.apenet.commons.utils.APEnetUtilities;
import eu.apenet.dpt.utils.eag2012.Eag;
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
public class ArchivalInstituteRepositoryResponse {

    @ApiModelProperty(value = "Name of the Repository")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String name;

    @ApiModelProperty(value = "Role of the repository")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String role;

    @ApiModelProperty(value = "Address of the repository")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<ArchivalInstituteRepositoryAddressResponse> addresses = new ArrayList<>();

    @ApiModelProperty(value = "The continent")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String continent;

    @ApiModelProperty(value = "Telephone number")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String phone;

    @ApiModelProperty(value = "Email")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MultilanguageValueResponse> emails;

    @ApiModelProperty(value = "Email")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MultilanguageValueResponse> webpages;

    @ApiModelProperty(value = "Opening hours")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MultilanguageValueResponse> openingHours;

    @ApiModelProperty(value = "Indicates public access or not")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private boolean publicAccess = true;

    @ApiModelProperty(value = "Access restrictions information, if any")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MultilanguageValueResponse> accessRestrictions;

    @ApiModelProperty(value = "Indicates public for disabled or not")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private boolean disabledAccess = true;

    @ApiModelProperty(value = "Info about facilities for disabled")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<MultilanguageValueResponse> disabledFacilities;

    public String getName() {
        return name;
    }
    public final void setName(String name) {
        this.name = name;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public void setAddresses(List<ArchivalInstituteRepositoryAddressResponse> addresses) {
        this.addresses = addresses;
    }

    public List<ArchivalInstituteRepositoryAddressResponse> getAddresses() {
        return addresses;
    }

    public void addAddress(ArchivalInstituteRepositoryAddressResponse address){
        this.addresses.add(address);
    }

    public String getContinent() {
        return continent;
    }

    public void setContinent(String continent) {
        this.continent = continent;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmails(List<MultilanguageValueResponse> emails) {
        this.emails = emails;
    }

    public void setWebpages(List<MultilanguageValueResponse> webpages) {
        this.webpages = webpages;
    }

    public void setOpeningHours(List<MultilanguageValueResponse> openingHours) {
        this.openingHours = openingHours;
    }

    public void setPublicAccess(boolean publicAccess) {
        this.publicAccess = publicAccess;
    }

    public void setAccessRestrictions(List<MultilanguageValueResponse> accessRestrictions) {
        this.accessRestrictions = accessRestrictions;
    }

    public void setDisabledAccess(boolean disabledAccess) {
        this.disabledAccess = disabledAccess;
    }

    public void setDisabledFacilities(List<MultilanguageValueResponse> disabledFacilities) {
        this.disabledFacilities = disabledFacilities;
    }

    public String getPhone() {
        return phone;
    }

    public List<MultilanguageValueResponse> getEmails() {
        return emails;
    }

    public List<MultilanguageValueResponse> getWebpages() {
        return webpages;
    }

    public List<MultilanguageValueResponse> getOpeningHours() {
        return openingHours;
    }

    public boolean isPublicAccess() {
        return publicAccess;
    }

    public List<MultilanguageValueResponse> getAccessRestrictions() {
        return accessRestrictions;
    }

    public boolean isDisabledAccess() {
        return disabledAccess;
    }

    public List<MultilanguageValueResponse> getDisabledFacilities() {
        return disabledFacilities;
    }

    public void addEmail(MultilanguageValueResponse multilanguageValueResponse){
        if (this.emails == null){
            this.emails = new ArrayList<>();
        }

        this.emails.add(multilanguageValueResponse);
    }

    public void addWebpage(MultilanguageValueResponse multilanguageValueResponse){
        if (this.webpages == null){
            this.webpages = new ArrayList<>();
        }

        this.webpages.add(multilanguageValueResponse);
    }

    public void addAccessRestriction(MultilanguageValueResponse multilanguageValueResponse){
        if (this.accessRestrictions == null){
            this.accessRestrictions = new ArrayList<>();
        }

        this.accessRestrictions.add(multilanguageValueResponse);
    }

    public void addDisabledFacility(MultilanguageValueResponse multilanguageValueResponse){
        if (this.disabledFacilities == null){
            this.disabledFacilities = new ArrayList<>();
        }

        this.disabledFacilities.add(multilanguageValueResponse);
    }
}
