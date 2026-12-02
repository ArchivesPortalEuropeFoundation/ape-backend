package eu.apenet.api.other;

import com.google.gson.Gson;
import com.opensymphony.xwork2.Action;
import eu.apenet.commons.solr.EadSolrServerHolder;
import eu.apenet.dashboard.services.ead.PublishTask;
import eu.apenet.dashboard.utils.PropertiesKeys;
import eu.apenet.dashboard.utils.PropertiesUtil;
import eu.apenet.persistence.dao.CLevelDAO;
import eu.apenet.persistence.factory.DAOFactory;
import eu.apenet.persistence.vo.CLevel;
import org.apache.http.HttpStatus;
import org.apache.http.StatusLine;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.log4j.Logger;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.common.SolrInputDocument;
import org.apache.struts2.ServletActionContext;
import org.json.JSONObject;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IIIFApiAction {

    private static final int TIMEOUT = 3600000;
    private CloseableHttpClient httpClient;

    private Long requestId;

    private final Logger log = Logger.getLogger(getClass());

    public IIIFApiAction() {
        System.out.println();
    }

    public String execute() throws NoSuchAlgorithmException {
        HttpServletRequest request = ServletActionContext.getRequest();
        HttpServletResponse response = ServletActionContext.getResponse();

        CLevelDAO cLevelDAO = DAOFactory.instance().getCLevelDAO();

        String serviceAppBaseURL = PropertiesUtil.get(PropertiesKeys.APE_SERVICES_URL);
        String apiKey = PropertiesUtil.get(PropertiesKeys.APE_SERVICES_REST_API_KEY);
        Gson gson = new Gson();

        CLevel cLevel = cLevelDAO.getCLevelByIiifRequestId(getRequestId());

        RequestConfig defaultRequestConfig = RequestConfig.custom()
                .setSocketTimeout(TIMEOUT)
                .setConnectTimeout(TIMEOUT)
                .setConnectionRequestTimeout(TIMEOUT)
                .setStaleConnectionCheckEnabled(true)
                .build();
        httpClient = HttpClientBuilder.create().setDefaultRequestConfig(defaultRequestConfig).useSystemProperties().build();
        HttpGet httpGet = new HttpGet(serviceAppBaseURL+"/api/request/"+getRequestId());
        //httpGet.setHeader("User-Agent", getName() + "/" + getVersion());
        //httpGet.setHeader("Accept-Encoding", "compress, gzip, identify");
        httpGet.setHeader("x-api-key", apiKey);
        try {
            HttpClientContext context = null;
            CloseableHttpResponse response2 = httpClient.execute(httpGet, context);
            StatusLine statusLine= response2.getStatusLine();
            if (statusLine.getStatusCode() != HttpStatus.SC_OK) {
                throw new IOException("HTTP response: " + statusLine.getReasonPhrase());
            }

            StringBuilder textBuilder = new StringBuilder();
            try (Reader reader = new BufferedReader(new InputStreamReader
                    (response2.getEntity().getContent(), StandardCharsets.UTF_8))) {
                int c = 0;
                while ((c = reader.read()) != -1) {
                    textBuilder.append((char) c);
                }
            }
            String responseJson = textBuilder.toString();
            Map<String, Object> responseMap = gson.fromJson(responseJson, Map.class);
            if (responseMap.get("errorCode") == null) {
                boolean hasFulltext = (Boolean)((Map)responseMap.get("response")).get("hasFulltext");

                Map<String, Object> statusMap = gson.fromJson(cLevel.getIiifStatusJson(), Map.class);
                statusMap.put("status", "ok");
                statusMap.put("processInfo", ((Map)responseMap.get("response")).get("processInfo"));
                statusMap.put("hasFulltext", hasFulltext);
                cLevel.setIiifStatusJson(gson.toJson(statusMap));
                cLevel.setIiifStatus("ok");
                cLevelDAO.store(cLevel);

                publishIiifStatus(cLevel, hasFulltext);
            }

        } catch (Exception e) {

        }





        JSONObject jo = new JSONObject(new HashMap());

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        try {
            Writer writer =  new OutputStreamWriter(response.getOutputStream(), "UTF-8");
            writer.write(jo.toString());
            writer.flush();
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        response.setHeader("Access-Control-Allow-Origin","*");
        return Action.SUCCESS;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getRequestId() {
        return requestId;
    }

    private void publishIiifStatus(CLevel cLevel, boolean hasFulltext){
        String serviceAppBaseURL = PropertiesUtil.get(PropertiesKeys.APE_SERVICES_URL);
        String apiKey = PropertiesUtil.get(PropertiesKeys.APE_SERVICES_REST_API_KEY);

        try {
            (new PublishTask()).execute(cLevel.getEadContent().getEad(), null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        SolrInputDocument doc = new SolrInputDocument();
        List<SolrInputDocument> solrInputDocumentList = new ArrayList<>();
        solrInputDocumentList.add(doc);

        doc.addField("id", "C"+cLevel.getId());
        doc.addField("aiId", cLevel.getEadContent().getEad().getAiId());
        doc.addField("countryId", cLevel.getEadContent().getEad().getArchivalInstitution().getCountryId());

        if (hasFulltext) {
            String fulltext = null;

            RequestConfig defaultRequestConfig = RequestConfig.custom()
                    .setSocketTimeout(TIMEOUT)
                    .setConnectTimeout(TIMEOUT)
                    .setConnectionRequestTimeout(TIMEOUT)
                    .setStaleConnectionCheckEnabled(true)
                    .build();

            httpClient = HttpClientBuilder.create().setDefaultRequestConfig(defaultRequestConfig).useSystemProperties().build();
            HttpGet httpGet = new HttpGet(serviceAppBaseURL + "/api/request/" + cLevel.getRequestId() + "/fulltext");
            //httpGet.setHeader("User-Agent", getName() + "/" + getVersion());
            //httpGet.setHeader("Accept-Encoding", "compress, gzip, identify");
            httpGet.setHeader("x-api-key", apiKey);
            try {
                HttpClientContext context = null;
                CloseableHttpResponse response = httpClient.execute(httpGet, context);
                StatusLine statusLine = response.getStatusLine();
                if (statusLine.getStatusCode() != HttpStatus.SC_OK) {
                    throw new IOException("HTTP response: " + statusLine.getReasonPhrase());
                }

                StringBuilder textBuilder = new StringBuilder();
                try (Reader reader = new BufferedReader(new InputStreamReader
                        (response.getEntity().getContent(), StandardCharsets.UTF_8))) {
                    int c = 0;
                    while ((c = reader.read()) != -1) {
                        textBuilder.append((char) c);
                    }
                }

                fulltext = textBuilder.toString().replace("\n", " ");

                Map<String, String> partialUpdate = new HashMap<String, String>();
                partialUpdate.put("set", fulltext);
                doc.addField("fulltext", partialUpdate);

                Map<String, Boolean> partialUpdate3 = new HashMap<>();
                partialUpdate3.put("set", true);
                doc.addField("hasFulltext", partialUpdate3);
            } catch (Exception e) {
//                Map<String, Boolean> partialUpdate3 = new HashMap<>();
//                partialUpdate3.put("set", false);
//                doc.addField("hasFulltext", partialUpdate3);
            }
        }
        else {
//            Map<String, Boolean> partialUpdate3 = new HashMap<>();
//            partialUpdate3.put("set", false);
//            doc.addField("hasFulltext", partialUpdate3);
        }

        Map<String, Boolean> partialUpdate2 = new HashMap<>();
        partialUpdate2.put("set", true);
        doc.addField("hasIIIFViewer", partialUpdate2);

        try {
            EadSolrServerHolder.getInstance().add(solrInputDocumentList);
        } catch (SolrServerException e) {
            e.printStackTrace();
        }
    }
}
