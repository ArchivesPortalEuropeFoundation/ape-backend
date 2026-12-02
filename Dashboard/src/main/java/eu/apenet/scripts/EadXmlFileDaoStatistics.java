package eu.apenet.scripts;

import eu.apenet.commons.utils.APEnetUtilities;
import eu.apenet.scripts.utils.Statistics;
import eu.archivesportaleurope.commons.config.ScriptsConfig;
import org.apache.log4j.Logger;
import org.apache.solr.common.StringUtils;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.*;
import java.util.*;

public class EadXmlFileDaoStatistics {

    private final Logger log = Logger.getLogger(getClass());

    private Set<String> validPaths = new HashSet<>();
    private Map<String, String> allAIs = new HashMap<>();

    public static void main (String[] args) throws IOException, XMLStreamException {
        System.out.println("Hello from CLI world!");

        EadXmlFileDaoStatistics eadXmlFileStatistics = new EadXmlFileDaoStatistics();
        eadXmlFileStatistics.readValidFilePaths();
        eadXmlFileStatistics.readArchInsts();
        eadXmlFileStatistics.doTheJob();

    }

    private String removeNewLine(String s){

        return s.replaceAll("\\R", " ");
    }

    private void readValidFilePaths(){
        BufferedReader reader;
        try {
            reader = new BufferedReader(new FileReader("data/valid_paths.txt"));
            String line = reader.readLine();

            while (line != null) {
                // read next line
                if (line.trim().length()>0) {
//                    System.out.println("Adding:SSS" + line.trim()+"SSS --> " + line.trim().length());
                    validPaths.add(line.trim());
                }
                line = reader.readLine();
            }

            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println();
    }

    private void readArchInsts(){
        BufferedReader reader;
        try {
            reader = new BufferedReader(new FileReader("data/arch_inst_nl_.txt"));
            String line = reader.readLine();

            while (line != null) {
                // read next line
                if (line.trim().length()>0) {
//                    System.out.println("Adding:SSS" + line.trim()+"SSS --> " + line.trim().length());
                    String[] parts = line.split(";");
                    allAIs.put(parts[0], parts[0]);
                }
                line = reader.readLine();
            }

            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println();
    }

    private void doTheJob() throws IOException, XMLStreamException {
        System.out.println("time start: " + (new Date()));
        String repoPath = ((ScriptsConfig) APEnetUtilities.getConfig()).getRepoDirPath();

        String dqstatsPath = ((ScriptsConfig) APEnetUtilities.getConfig()).getScriptProperties().getProperty("DATA_QUALITY_DIR_PATH") + "/" + System.currentTimeMillis();
        System.out.println("dqstatsPath: " + dqstatsPath);

        FileWriter fileWriter = new FileWriter("nl_daos.txt");
        PrintWriter printWriter = new PrintWriter(fileWriter);

        File repoFile = new File(repoPath);
        for (File countryDir : repoFile.listFiles()){
            if (countryDir.isDirectory() && countryDir.getName().length()==2){
                if (countryDir.getName().equals("NL")) {
                    System.out.println("Country: " + countryDir.getName());

                    for (File institutionDir : countryDir.listFiles()) {
                        if (institutionDir.isDirectory()) {
                            System.out.println("\tInstitution: " + institutionDir.getName());

                            if (!allAIs.containsKey(institutionDir.getName())){
                                System.out.println("\t\t...SKIP");
                                continue;
                            }
                            
                            for (File typeDir : institutionDir.listFiles()) {
                                if (typeDir.isDirectory() && (typeDir.getName().equals("FA") || typeDir.getName().equals("SG") || typeDir.getName().equals("HG"))) {

                                    for (File xmlFile : typeDir.listFiles()) {
//                                        System.out.println("\t\t\tfile: " + xmlFile.getName());
//                                        if (isValidFile(xmlFile)/* || true*//*xmlFile.getName().endsWith(".xml")*/) {
                                        if (xmlFile.getName().endsWith(".xml")) {

                                            StringBuffer stringBuffer = new StringBuffer();
                                            stringBuffer.append(countryDir.getName()).append(";");
                                            stringBuffer.append(institutionDir.getName()).append(";");
                                            stringBuffer.append(typeDir.getName()).append(";");

                                            try {
                                                stringBuffer.append(xmlFile.getName()).append(";");

                                                XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();
                                                XMLEventReader reader = xmlInputFactory.createXMLEventReader(new FileInputStream(xmlFile.getAbsoluteFile()));

                                                int langusageOK = 0;
                                                int langmaterialOK = 0;
                                                boolean inDao = false;
                                                boolean inLangMaterial = false;
                                                boolean inLanguage = false;
                                                StartElement currentStartElement = null;
                                                String currentLangText = null;

                                                List<StringBuffer> daosBuffers = new ArrayList<>();
                                                while (reader.hasNext()) {
                                                    XMLEvent nextEvent = null;
                                                    try {
                                                        nextEvent = reader.nextEvent();
                                                    } catch (XMLStreamException e) {
//                                                        e.printStackTrace();
                                                        System.out.println("Error for file: " + xmlFile.getName());
                                                        break;
                                                    }
                                                    if (nextEvent.isStartElement()) {
                                                        StartElement startElement = nextEvent.asStartElement();
                                                        currentStartElement = startElement;

                                                        if (startElement.getName().getLocalPart().equals("dao")) {
                                                            StringBuffer stringBuffer1 = new StringBuffer();
                                                            inDao = true;
                                                            Attribute urlAttribute = startElement.getAttributeByName(new QName("http://www.w3.org/1999/xlink","href"));
                                                            Attribute titleAttribute = startElement.getAttributeByName(new QName("http://www.w3.org/1999/xlink","title"));
                                                            Attribute roleAttribute = startElement.getAttributeByName(new QName("http://www.w3.org/1999/xlink","role"));
                                                            if (urlAttribute != null){
                                                                stringBuffer1.append(urlAttribute.getValue()).append(";");
                                                            }
                                                            else {
                                                                stringBuffer1.append(";");
                                                            }
                                                            if (titleAttribute != null){
                                                                stringBuffer1.append(titleAttribute.getValue()).append(";");
                                                            }
                                                            else {
                                                                stringBuffer1.append(";");
                                                            }
                                                            if (roleAttribute != null){
                                                                stringBuffer1.append(roleAttribute.getValue()).append(";");
                                                            }
                                                            else {
                                                                stringBuffer1.append(";");
                                                            }
                                                            daosBuffers.add(stringBuffer1);
                                                        }
                                                    }
                                                } // end of while

                                                for (StringBuffer stringBuffer1 : daosBuffers){
                                                    StringBuffer stringBuffer2 = new StringBuffer();
                                                    stringBuffer2.append(stringBuffer.toString());
                                                    stringBuffer2.append(stringBuffer1.toString());
                                                    printWriter.println(stringBuffer2.toString());
                                                }
                                            }
                                            catch (Exception e) {
//                                                e.printStackTrace();
                                                System.out.println("Error2");
                                            }
                                        }
                                    } //End of file
                                }
                            }
                            //End of institution
                        }
                    }

                }
            }
            //End of country
        }

        printWriter.close();

        System.out.println("time standard: " + (new Date()));
    }

    private boolean isValidFile(File xmlFile){
        String fullPath = xmlFile.getAbsolutePath();
        fullPath = fullPath.replace("/ape/data/repo", "");

        boolean temp = validPaths.contains(fullPath);
        return temp;
    }
}
