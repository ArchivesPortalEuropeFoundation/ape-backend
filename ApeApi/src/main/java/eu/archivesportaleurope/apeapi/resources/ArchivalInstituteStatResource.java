/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package eu.archivesportaleurope.apeapi.resources;

import eu.archivesportaleurope.apeapi.common.datatypes.ServerConstants;
import eu.archivesportaleurope.apeapi.request.*;
import eu.archivesportaleurope.apeapi.response.ArchivalInstitutesResponse;
import eu.archivesportaleurope.apeapi.response.CountriesResponse;
import eu.archivesportaleurope.apeapi.response.ead.InstituteEadResponseSet;
import eu.archivesportaleurope.apeapi.services.AiStatService;
import eu.archivesportaleurope.apeapi.services.EadSearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Response;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

/**
 *
 * @author kaisar
 */
@Component
@Path("/institute")
@Api("/institute")
@Produces({ServerConstants.APE_API_V1})
public class ArchivalInstituteStatResource extends ApiServiceProcessor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    AiStatService aiStatService;

    @Autowired
    EadSearchService eadSearch;

    @POST
    @Path("/getCountries")
    @PreAuthorize("hasRole('ROLE_USER')")
    @ApiOperation(value = "List of Countries", response = CountriesResponse.class)
    @ApiResponses(value = {
            @ApiResponse(code = 500, message = "Internal server error"),
            @ApiResponse(code = 400, message = "Bad request"),
            @ApiResponse(code = 401, message = "Unauthorized")
    })
    @Consumes({ServerConstants.APE_API_V1})
    public Response getCountries(@ApiParam(value = "Page request by count and startIndex", required = true)
                                  @Valid CountriesRequest request) {
        ApiService apiService = () -> {
            return Response.ok().entity(aiStatService.getCountries((request.getStartIndex() < 0) ? 0 : request.getStartIndex(), request.getCount(), request.getQ())).build();
        };
        return super.process(apiService);
    }

    @POST
    @Path("/getInstitutes")
    @PreAuthorize("hasRole('ROLE_USER')")
    @ApiOperation(value = "List of Archival institutes", response = ArchivalInstitutesResponse.class)
    @ApiResponses(value = {
        @ApiResponse(code = 500, message = "Internal server error"),
        @ApiResponse(code = 400, message = "Bad request"),
        @ApiResponse(code = 401, message = "Unauthorized")
    })
    @Consumes({ServerConstants.APE_API_V1})
    public Response getInstitutes(@ApiParam(value = "Page request by count and startIndex", required = true)
            @Valid InstitutesRequest request) {
        ApiService apiService = () -> {
            return Response.ok().entity(aiStatService.getAi((request.getStartIndex() < 0) ? 0 : request.getStartIndex(), request.getCount(), request.isExtended(), request.getOpenData(), request.getCountryId())).build();
        };
        return super.process(apiService);
    }

    @POST
    @Path("/getDocs")
    @PreAuthorize("hasRole('ROLE_USER')")
    @ApiOperation(value = "List of documents of the given type from the given Archival institute", response = InstituteEadResponseSet.class)
    @ApiResponses(value = {
        @ApiResponse(code = 500, message = "Internal server error"),
        @ApiResponse(code = 400, message = "Bad request"),
        @ApiResponse(code = 401, message = "Unauthorized")
    })
    @Consumes({ServerConstants.APE_API_V1})
    public Response getInstituteDocuments(@ApiParam(value = "Search EAD units\nCount should not be more than 50", required = true)
            @Valid InstituteDocRequest request) {
        ApiService apiService = () -> {
            QueryResponse queryResponse = eadSearch.searchDocPerInstitute(request);
            InstituteEadResponseSet eadResponseSet = new InstituteEadResponseSet(queryResponse);
            return Response.ok().entity(eadResponseSet).build();
        };
        return super.process(apiService);
    }

    @POST
    @Path("/")
    @PreAuthorize("hasRole('ROLE_USER')")
    @ApiOperation(value = "Info about an Archival institute", response = ArchivalInstitutesResponse.class)
    @ApiResponses(value = {
            @ApiResponse(code = 500, message = "Internal server error"),
            @ApiResponse(code = 400, message = "Bad request"),
            @ApiResponse(code = 401, message = "Unauthorized"),
            @ApiResponse(code = 404, message = "Resource not found")
    })
    @Consumes({ServerConstants.APE_API_V1})
    public Response getInstituteInfo(@ApiParam(value = "Retrieve information for specific institution", required = true)
                                     @Valid InstituteRequest request) {
        ApiService apiService = () -> {
            return Response.ok().entity(aiStatService.getAiInfo(request.getInstituteId())).build();
        };
        return super.process(apiService);
    }
}
