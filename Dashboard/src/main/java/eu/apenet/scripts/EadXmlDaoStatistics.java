package eu.apenet.scripts;

import eu.apenet.commons.utils.APEnetUtilities;
import eu.archivesportaleurope.commons.config.ScriptsConfig;
import org.apache.log4j.Logger;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import javax.xml.stream.events.Characters;
import java.io.*;
import java.util.*;

public class EadXmlDaoStatistics {

    private final Logger log = Logger.getLogger(getClass());

    private Set<String> allRoles = new HashSet<>();
    private Map<String, Integer> roleCombinations = new HashMap<>();
    // Τροποποίηση: Αποθήκευση παραδειγμάτων με eadid ΚΑΙ filepath
    private Map<String, List<EadExample>> roleCombinationExamples = new HashMap<>();
    private static final int MAX_EXAMPLES = 5;

    private int totalDaoElements = 0;
    private int totalCComponents = 0;

    // Νέα εσωτερική κλάση για αποθήκευση παραδειγμάτων
    private static class EadExample {
        final String eadid;
        final String filePath;

        EadExample(String eadid, String filePath) {
            this.eadid = eadid;
            this.filePath = filePath;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            EadExample that = (EadExample) o;
            return Objects.equals(eadid, that.eadid) && Objects.equals(filePath, that.filePath);
        }

        @Override
        public int hashCode() {
            return Objects.hash(eadid, filePath);
        }
    }

    public static void main (String[] args) throws IOException, XMLStreamException {
        System.out.println("Hello from CLI world!");

        EadXmlDaoStatistics eadXmlFileStatistics = new EadXmlDaoStatistics();
        eadXmlFileStatistics.doTheJob();
        eadXmlFileStatistics.printResults();
    }

    private String removeNewLine(String s){
        return s.replaceAll("\\R", " ");
    }

    private void doTheJob() throws IOException, XMLStreamException {
        System.out.println("time start: " + (new Date()));
        String repoPath = ((ScriptsConfig) APEnetUtilities.getConfig()).getRepoDirPath();

        String dqstatsPath = ((ScriptsConfig) APEnetUtilities.getConfig()).getScriptProperties().getProperty("DATA_QUALITY_DIR_PATH") + "/" + System.currentTimeMillis();
        System.out.println("dqstatsPath: " + dqstatsPath);

        File repoFile = new File(repoPath);
        for (File countryDir : repoFile.listFiles()){
            if (countryDir.isDirectory() && countryDir.getName().length()==2){
                System.out.println("Country: " + countryDir.getName());

                for (File institutionDir : countryDir.listFiles()) {
                    if (institutionDir.isDirectory()) {
                        System.out.println("\tInstitution: " + institutionDir.getName());

                        for (File typeDir : institutionDir.listFiles()) {
                            if (typeDir.isDirectory() && (typeDir.getName().equals("FA") || typeDir.getName().equals("SG") || typeDir.getName().equals("HG"))) {

                                for (File xmlFile : typeDir.listFiles()) {
                                    if (xmlFile.getName().endsWith(".xml")) {
                                        analyzeFile(xmlFile);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        System.out.println("time standard: " + (new Date()));
    }

    public void analyzeFile(File xmlFile) {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        // Αποθήκευση του path του αρχείου
        String filePath = xmlFile.getAbsolutePath();

        try (FileInputStream fis = new FileInputStream(xmlFile)) {
            XMLEventReader reader = factory.createXMLEventReader(fis);

            Set<String> currentCComponentDaoRoles = new HashSet<>();
            boolean inCComponent = false;
            int cDepth = 0;

            // Μεταβλητές για την ανάγνωση του eadid
            String currentEadid = null;
            boolean inEadid = false;
            StringBuilder eadidContent = new StringBuilder();

            while (reader.hasNext()) {
                XMLEvent event = reader.nextEvent();

                if (event.isStartElement()) {
                    StartElement startElement = event.asStartElement();
                    String elementName = startElement.getName().getLocalPart();

                    // Ανίχνευση eadid element
                    if (elementName.equals("eadid")) {
                        inEadid = true;
                        eadidContent = new StringBuilder();
                    }

                    // Ανίχνευση c component
                    if (elementName.equals("c") || elementName.matches("c\\d+")) {
                        if (cDepth == 0) {
                            // Αποθήκευση προηγούμενου component
                            if (!currentCComponentDaoRoles.isEmpty()) {
                                processCComponentRoles(currentCComponentDaoRoles, currentEadid, filePath);
                                currentCComponentDaoRoles.clear();
                            }
                            totalCComponents++;
                        }
                        cDepth++;
                        inCComponent = true;
                    }

                    // Ανίχνευση dao element
                    if (elementName.equals("dao")) {
                        totalDaoElements++;
                        String role = getAttributeValue(startElement, "role");

                        if (role != null && !role.isEmpty()) {
                            allRoles.add(role);
                            if (inCComponent && cDepth == 1) {
                                currentCComponentDaoRoles.add(role);
                            }
                        }
                    }
                }

                // Ανάγνωση περιεχομένου eadid
                if (event.isCharacters() && inEadid) {
                    Characters characters = event.asCharacters();
                    eadidContent.append(characters.getData());
                }

                if (event.isEndElement()) {
                    EndElement endElement = event.asEndElement();
                    String elementName = endElement.getName().getLocalPart();

                    // Τέλος eadid element
                    if (elementName.equals("eadid")) {
                        inEadid = false;
                        currentEadid = eadidContent.toString().trim();
                        if (currentEadid.isEmpty()) {
                            currentEadid = xmlFile.getName(); // Fallback στο όνομα αρχείου
                        }
                    }

                    if (elementName.equals("c") || elementName.matches("c\\d+")) {
                        cDepth--;
                        if (cDepth == 0) {
                            inCComponent = false;
                        }
                    }
                }
            }

            // Επεξεργασία τελευταίου component
            if (!currentCComponentDaoRoles.isEmpty()) {
                processCComponentRoles(currentCComponentDaoRoles, currentEadid, filePath);
            }

            reader.close();

        } catch (FileNotFoundException e) {
            System.err.println("Το αρχείο δεν βρέθηκε: " + xmlFile.getName());
        } catch (XMLStreamException e) {
            System.err.println("Σφάλμα XML στο αρχείο " + xmlFile.getName() + ": " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Σφάλμα I/O: " + e.getMessage());
        }
    }

    private String getAttributeValue(StartElement element, String attributeName) {
        Iterator<Attribute> attributes = element.getAttributes();
        while (attributes.hasNext()) {
            Attribute attr = attributes.next();
            String localName = attr.getName().getLocalPart();

            if (localName.equals(attributeName)) {
                return attr.getValue();
            }
        }
        return null;
    }

    private void processCComponentRoles(Set<String> roles, String eadid, String filePath) {
        if (roles.isEmpty()) return;

        // Ταξινόμηση για συνεπή αναγνώριση συνδυασμών
        List<String> sortedRoles = new ArrayList<>(roles);
        Collections.sort(sortedRoles);

        // Δημιουργία κλειδιού για τον συνδυασμό
        String combination = String.join(" + ", sortedRoles);

        roleCombinations.put(combination,
                roleCombinations.getOrDefault(combination, 0) + 1);

        // Αποθήκευση παραδείγματος με eadid και filePath (μέχρι MAX_EXAMPLES)
        if (eadid != null && !eadid.isEmpty()) {
            List<EadExample> examples = roleCombinationExamples.computeIfAbsent(combination, k -> new ArrayList<>());
            EadExample newExample = new EadExample(eadid, filePath);

            // Έλεγχος αν υπάρχει ήδη (βάσει eadid για να έχουμε διαφορετικά αρχεία)
            boolean alreadyExists = examples.stream()
                    .anyMatch(ex -> ex.eadid.equals(eadid));

            if (examples.size() < MAX_EXAMPLES && !alreadyExists) {
                examples.add(newExample);
            }
        }
    }

    public void printResults() {
        System.out.println("\n" + "==================================================");
        System.out.println("ΑΠΟΤΕΛΕΣΜΑΤΑ ΑΝΑΛΥΣΗΣ");
        System.out.println("\n" + "==================================================");

        System.out.println("\n📊 ΓΕΝΙΚΑ ΣΤΑΤΙΣΤΙΚΑ:");
        System.out.println("   • Σύνολο C Components: " + totalCComponents);
        System.out.println("   • Σύνολο DAO Elements: " + totalDaoElements);
        System.out.println("   • Μοναδικά Roles: " + allRoles.size());

        System.out.println("\n📋 ΔΙΑΦΟΡΕΤΙΚΑ ROLES:");
        List<String> sortedRoles = new ArrayList<>(allRoles);
        Collections.sort(sortedRoles);
        for (String role : sortedRoles) {
            System.out.println("   • " + role);
        }

        System.out.println("\n🔗 ΣΥΝΔΥΑΣΜΟΙ ROLES (στο ίδιο C Component):");
        System.out.println("   (ταξινομημένοι κατά συχνότητα)\n");

        roleCombinations.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    String combination = entry.getKey();
                    System.out.printf("   [%4d φορές] %s%n",
                            entry.getValue(), combination);

                    // Εκτύπωση παραδειγμάτων με eadid και filepath
                    List<EadExample> examples = roleCombinationExamples.get(combination);
                    if (examples != null && !examples.isEmpty()) {
                        System.out.println("      📄 Παραδείγματα:");
                        for (EadExample example : examples) {
                            System.out.println("         • EADID: " + example.eadid);
                            System.out.println("           Path:  " + example.filePath);
                        }
                    }
                    System.out.println();
                });

        System.out.println("\n" + "==================================================");

        // Πρόσθετη ανάλυση
        printAdvancedAnalysis();
    }

    private void printAdvancedAnalysis() {
        System.out.println("\n📈 ΠΡΟΧΩΡΗΜΕΝΗ ΑΝΑΛΥΣΗ:\n");

        // Πόσα components έχουν μόνο 1 DAO
        long singleDaoCombos = roleCombinations.entrySet().stream()
                .filter(e -> !e.getKey().contains("+"))
                .mapToLong(Map.Entry::getValue)
                .sum();

        // Πόσα components έχουν πολλαπλά DAO
        long multiDaoCombos = roleCombinations.entrySet().stream()
                .filter(e -> e.getKey().contains("+"))
                .mapToLong(Map.Entry::getValue)
                .sum();

        System.out.println("   • Components με 1 DAO: " + singleDaoCombos);
        System.out.println("   • Components με πολλαπλά DAO: " + multiDaoCombos);

        // Πιο συνηθισμένο role
        Map<String, Long> roleFrequency = new HashMap<>();
        roleCombinations.forEach((combo, count) -> {
            String[] roles = combo.split(" \\+ ");
            for (String role : roles) {
                roleFrequency.put(role,
                        roleFrequency.getOrDefault(role, 0L) + count);
            }
        });

        System.out.println("\n   • Συχνότητα κάθε Role:");
        roleFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(entry -> {
                    System.out.printf("     - %-20s: %d φορές%n",
                            entry.getKey(), entry.getValue());
                });
    }
}