/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sun.org.apache.xpath.internal.operations.Mult;
import eu.apenet.commons.utils.APEnetUtilities;
import eu.apenet.dpt.utils.eag2012.*;
import eu.apenet.persistence.vo.ArchivalInstitution;
import eu.apenet.persistence.vo.Ead3;
import eu.apenet.persistence.vo.FindingAid;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;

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
public class ArchivalInstituteResponse {

    @ApiModelProperty(value = "Name of the AI")
    private String name;
    @ApiModelProperty(required = true, value = "Internal APE identifier of the result")
    private int id;
    @ApiModelProperty(value = "Name of the country where the repository is. In English.")
    private String country;
    @ApiModelProperty(value = "Id of the country")
    private int countryId;
    @ApiModelProperty(required = true, value = "Total number of documents found.")
    private int totalDocs;
    @ApiModelProperty(value = "Code of the repository holding the fonds. Preferably, but not necessarily <a target='_blank' href='https://en.wikipedia.org/wiki/International_Standard_Identifier_for_Libraries_and_Related_Organizations'>ISIL</a>")
    private String repositoryCode;
    @ApiModelProperty(value = "Type of the repository holding the fonds.</a>")
    private List<String> repositoryType;
    @ApiModelProperty(required = true, value = "Is open data are available or not")
    private boolean openData;

    @ApiModelProperty(value = "Array of the repositories of the Archival Institution")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<ArchivalInstituteRepositoryResponse> repositories = new ArrayList<>();

    public ArchivalInstituteResponse(ArchivalInstitution ai, boolean extended) {
        this.setName(ai.getAiname());
        this.setCountry(ai.getCountry().getCname());
        this.setId(ai.getAiId());
        this.setCountryId(ai.getCountryId());
        int numberOfPublishedItem = 0;

        for (FindingAid fa : ai.getFindingAids()) {
            if (fa.isPublished()) {
                numberOfPublishedItem++;
            }
        }
        for (Ead3 ead3 : ai.getEad3()) {
            if (ead3.isPublished()) {
                numberOfPublishedItem++;
            }
        }
        this.setTotalDocs(numberOfPublishedItem);
        this.repositoryCode = ai.getRepositorycode();

        this.openData = ai.isOpenDataEnabled();

        //Extra information

            File eagFile = new File(("/ape/data/repo/" + ai.getEagPath()));
            try {
                InputStream eagStream = FileUtils.openInputStream(eagFile);

                JAXBContext jaxbContext = JAXBContext.newInstance(Eag.class);
                Unmarshaller jaxbUnmarshaller = jaxbContext.createUnmarshaller();
                Eag eag = (Eag) jaxbUnmarshaller.unmarshal(eagStream);
                eagStream.close();

                for (RepositoryType repositoryType : eag.getArchguide().getIdentity().getRepositoryType()){
                    if (this.repositoryType == null){
                        this.repositoryType = new ArrayList<>();
                    }
                    this.repositoryType.add(repositoryType.getValue());
                }

                if (extended) {
                    Repositories repositories = eag.getArchguide().getDesc().getRepositories();
                    for (Repository repository : repositories.getRepository()) {
                        ArchivalInstituteRepositoryResponse archivalInstituteRepositoryResponse = new ArchivalInstituteRepositoryResponse();
                        if (repository.getRepositoryName().size() > 0) {
                            archivalInstituteRepositoryResponse.setName(repository.getRepositoryName().get(0).getContent());
                        } else {
                            archivalInstituteRepositoryResponse.setName(ai.getAiname());
                        }
                        if (repository.getRepositoryRole() != null) {
                            archivalInstituteRepositoryResponse.setRole(repository.getRepositoryRole().getValue());
                        } else {
                            archivalInstituteRepositoryResponse.setRole("Head quarters");
                        }

                        //addresses
                        for (Location location : repository.getLocation()) {
                            ArchivalInstituteRepositoryAddressResponse addressResponse = new ArchivalInstituteRepositoryAddressResponse();
                            archivalInstituteRepositoryResponse.addAddress(addressResponse);

                            addressResponse.setStreet(location.getStreet().getContent());
                            addressResponse.setCity(location.getMunicipalityPostalcode().getContent());
                            addressResponse.setCountry(location.getCountry().getContent());
                            addressResponse.setType(location.getLocalType());
                            if (location.getLatitude() != null) {
                                addressResponse.setLatitude(location.getLatitude());
                            }
                            if (location.getLongitude() != null) {
                                addressResponse.setLongitude(location.getLongitude());
                            }

                        }
                        archivalInstituteRepositoryResponse.setContinent(repository.getGeogarea().getValue());

                        for (Email email : repository.getEmail()) {
                            MultilanguageValueResponse multilanguageValueResponse = new MultilanguageValueResponse(email.getHref(), email.getLang());
                            archivalInstituteRepositoryResponse.addEmail(multilanguageValueResponse);
                        }

                        for (Webpage webpage : repository.getWebpage()) {
                            MultilanguageValueResponse multilanguageValueResponse = new MultilanguageValueResponse(webpage.getHref(), webpage.getLang());
                            archivalInstituteRepositoryResponse.addWebpage(multilanguageValueResponse);
                        }

                        Access access = repository.getAccess();
                        archivalInstituteRepositoryResponse.setPublicAccess(access.getQuestion().equals("no") ? false : true);
                        for (Restaccess restaccess : access.getRestaccess()) {
                            if (StringUtils.isNotEmpty(restaccess.getContent())) {
                                MultilanguageValueResponse multilanguageValueResponse = new MultilanguageValueResponse(restaccess.getContent(), restaccess.getLang());
                                archivalInstituteRepositoryResponse.addAccessRestriction(multilanguageValueResponse);
                            }
                        }

                        for (Accessibility accessibility : repository.getAccessibility()) {
                            archivalInstituteRepositoryResponse.setDisabledAccess(accessibility.getQuestion().equals("no") ? false : true);
                            if (StringUtils.isNotEmpty(accessibility.getContent())) {
                                MultilanguageValueResponse multilanguageValueResponse = new MultilanguageValueResponse(accessibility.getContent(), accessibility.getLang());
                                archivalInstituteRepositoryResponse.addDisabledFacility(multilanguageValueResponse);
                            }
                        }

                        this.repositories.add(archivalInstituteRepositoryResponse);
                    }
                }

            } catch (JAXBException jaxbe) {

            } catch (IOException ioe) {

            }
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public final void setCountry(String country) {
        this.country = country;
    }

    public int getId() {
        return id;
    }

    public final void setId(int id) {
        this.id = id;
    }

    public int getCountryId() {
        return countryId;
    }

    public final void setCountryId(int countryId) {
        this.countryId = countryId;
    }

    public int getTotalDocs() {
        return totalDocs;
    }

    public final void setTotalDocs(int totalDocs) {
        this.totalDocs = totalDocs;
    }

    public String getRepositoryCode() {
        return repositoryCode;
    }

    public final void setRepositoryCode(String repositoryCode) {
        this.repositoryCode = repositoryCode;
    }

    public void setRepositories(List<ArchivalInstituteRepositoryResponse> repositories) {
        this.repositories = repositories;
    }

    public List<ArchivalInstituteRepositoryResponse> getRepositories() {
        return repositories;
    }

    public void setRepositoryType(List<String> repositoryType) {
        this.repositoryType = repositoryType;
    }

    public void setOpenData(boolean openData) {
        this.openData = openData;
    }

    public List<String> getRepositoryType() {
        return repositoryType;
    }

    public boolean isOpenData() {
        return openData;
    }
}
