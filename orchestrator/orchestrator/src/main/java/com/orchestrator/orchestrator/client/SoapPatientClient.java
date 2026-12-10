package com.orchestrator.orchestrator.client;

import com.orchestrator.orchestrator.config.OrchestratorProperties;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.SoapHeader;
import org.springframework.ws.soap.SoapMessage;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

@Component
public class SoapPatientClient {

    private static final Logger log = LoggerFactory.getLogger(SoapPatientClient.class);
    private static final String NS = "http://smarthealth.example.com/dossierpatient";

    private final WebServiceTemplate webServiceTemplate;
    private final OrchestratorProperties properties;

    public SoapPatientClient(WebServiceTemplate webServiceTemplate, OrchestratorProperties properties) {
        this.webServiceTemplate = webServiceTemplate;
        this.properties = properties;
    }

    public record SoapVerificationResult(
            boolean droitsValides,
            Integer tauxRemboursement,
            String motifRefus,
            String patientNomComplet,
            String numeroFeuilleDeSoins
    ) {
    }

    public SoapVerificationResult verifyRightsAndEmitCareSheet(String patientId, String codeActe, String practitionerId) {
        String verifyBody = """
                <tns:VerifierDroitsCNAMRequest xmlns:tns="%s">
                  <tns:idPatient>%s</tns:idPatient>
                  <tns:codeActe>%s</tns:codeActe>
                  <tns:dateSoin>%s</tns:dateSoin>
                </tns:VerifierDroitsCNAMRequest>
                """.formatted(NS, escapeXml(patientId), escapeXml(codeActe), LocalDate.now());

        Document verifyDoc = sendSoapRequest(verifyBody, NS + "/verifierDroitsCNAM");
        boolean droitsValides = Boolean.parseBoolean(firstTagText(verifyDoc, "droitsValides"));
        String tauxStr = firstTagText(verifyDoc, "tauxRemboursement");
        Integer taux = (tauxStr != null && !tauxStr.isBlank()) ? new java.math.BigDecimal(tauxStr).intValue() : null;
        String motifRefus = firstTagText(verifyDoc, "motifRefus");
        String nom = firstTagText(verifyDoc, "nom");
        String prenom = firstTagText(verifyDoc, "prenom");
        String nomComplet = ((prenom != null ? prenom : "") + " " + (nom != null ? nom : "")).trim();

        String numeroFeuille = null;
        if (droitsValides) {
            numeroFeuille = tryEmitCareSheet(patientId, codeActe, practitionerId);
        }

        return new SoapVerificationResult(droitsValides, taux, motifRefus, nomComplet, numeroFeuille);
    }

    private String tryEmitCareSheet(String patientId, String codeActe, String practitionerId) {
        try {
            String emitBody = """
                    <tns:EmettreFeuilleDeSoinsRequest xmlns:tns="%s">
                      <tns:idPatient>%s</tns:idPatient>
                      <tns:idPraticien>%s</tns:idPraticien>
                      <tns:actes>
                        <tns:codeActe>%s</tns:codeActe>
                        <tns:dateActe>%s</tns:dateActe>
                      </tns:actes>
                    </tns:EmettreFeuilleDeSoinsRequest>
                    """.formatted(
                    NS,
                    escapeXml(patientId),
                    escapeXml(practitionerId != null ? practitionerId : "DR-URGENCE"),
                    escapeXml(codeActe),
                    LocalDate.now());

            Document emitDoc = sendSoapRequest(emitBody, NS + "/emettreFeuilleDeSoins");
            return firstTagText(emitDoc, "numeroFeuille");
        } catch (Exception ex) {
            log.warn("Emission feuille de soins echouee pour patient {}: {}", patientId, ex.getMessage());
            return null;
        }
    }

    private Document sendSoapRequest(String bodyXml, String soapAction) {
        OrchestratorProperties.Soap soapCfg = properties.getServices().getSoap();
        String headerXml = """
                <tns:EnteteSecurite xmlns:tns="%s">
                  <tns:jeton>%s</tns:jeton>
                  <tns:identifiantAppelant>%s</tns:identifiantAppelant>
                </tns:EnteteSecurite>
                """.formatted(NS, escapeXml(soapCfg.getToken()), escapeXml(soapCfg.getCallerId()));

        ByteArrayOutputStream responseBytes = new ByteArrayOutputStream();
        webServiceTemplate.sendAndReceive(
                soapCfg.getUrl(),
                message -> {
                    SoapMessage soapMessage = (SoapMessage) message;
                    soapMessage.setSoapAction(soapAction);
                    SoapHeader header = soapMessage.getSoapHeader();
                    javax.xml.transform.TransformerFactory.newInstance()
                            .newTransformer()
                            .transform(
                                    new StreamSource(new ByteArrayInputStream(headerXml.getBytes(StandardCharsets.UTF_8))),
                                    header.getResult());
                    javax.xml.transform.TransformerFactory.newInstance()
                            .newTransformer()
                            .transform(
                                    new StreamSource(new ByteArrayInputStream(bodyXml.getBytes(StandardCharsets.UTF_8))),
                                    soapMessage.getPayloadResult());
                },
                message -> {
                    javax.xml.transform.TransformerFactory.newInstance()
                            .newTransformer()
                            .transform(message.getPayloadSource(), new StreamResult(responseBytes));
                    return null;
                });

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            return factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(responseBytes.toByteArray()));
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de parser la reponse SOAP", e);
        }
    }

    private static String firstTagText(Document doc, String localName) {
        NodeList nodes = doc.getElementsByTagNameNS("*", localName);
        if (nodes.getLength() == 0) {
            nodes = doc.getElementsByTagName(localName);
        }
        if (nodes.getLength() == 0) {
            return null;
        }
        return nodes.item(0).getTextContent();
    }

    private static String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
