package com.soap.soap_patient_record.endpoint;

import com.soap.soap_patient_record.exception.ErreurMetierException;
import com.soap.soap_patient_record.service.DossierPatientService;
import healthCare.soap.model.ComparerPrisesEnChargeRequest;
import healthCare.soap.model.ComparerPrisesEnChargeResponse;
import healthCare.soap.model.ConsulterHistoriqueRequest;
import healthCare.soap.model.ConsulterHistoriqueResponse;
import healthCare.soap.model.EmettreFeuilleDeSoinsRequest;
import healthCare.soap.model.EmettreFeuilleDeSoinsResponse;
import healthCare.soap.model.EnteteSecurite;
import healthCare.soap.model.PeriodeType;
import healthCare.soap.model.VerifierDroitsCNAMRequest;
import healthCare.soap.model.VerifierDroitsCNAMResponse;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import java.time.LocalDate;
import java.util.Iterator;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.transform.Source;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.springframework.ws.soap.SoapHeaderElement;
import org.springframework.ws.soap.SoapMessage;

// Endpoint SOAP contract-first : une methode par operation du WSDL DossierPatient.wsdl.
// Chaque appel exige l'en-tete de securite EnteteSecurite (jeton + identifiant de l'appelant).
// Les erreurs metier (ErreurMetierException) sont traduites en fault <ErreurMetier>
// par ErreurMetierExceptionResolver.
@Endpoint
public class DossierPatientEndpoint {

    public static final String NS = "http://smarthealth.example.com/dossierpatient";

    private final DossierPatientService service;
    private final String jetonAttendu;
    private final JAXBContext jaxbEnteteSecurite;

    public DossierPatientEndpoint(DossierPatientService service,
                                  @Value("${securite.jeton-attendu}") String jetonAttendu) throws Exception {
        this.service = service;
        this.jetonAttendu = jetonAttendu;
        this.jaxbEnteteSecurite = JAXBContext.newInstance(EnteteSecurite.class);
    }

    // ---- Operations du WSDL ----

    @PayloadRoot(localPart = "VerifierDroitsCNAMRequest", namespace = NS)
    @ResponsePayload
    public VerifierDroitsCNAMResponse verifierDroitsCNAM(@RequestPayload VerifierDroitsCNAMRequest demande,
                                                          MessageContext contexte) {
        validerEnteteSecurite(contexte);
        return service.verifierDroitsCNAM(demande.getIdPatient(), demande.getCodeActe(),
                enLocalDate(demande.getDateSoin()));
    }

    @PayloadRoot(localPart = "EmettreFeuilleDeSoinsRequest", namespace = NS)
    @ResponsePayload
    public EmettreFeuilleDeSoinsResponse emettreFeuilleDeSoins(@RequestPayload EmettreFeuilleDeSoinsRequest demande,
                                                                MessageContext contexte) {
        validerEnteteSecurite(contexte);
        return service.emettreFeuilleDeSoins(demande.getIdPatient(), demande.getIdPraticien(),
                demande.getActes());
    }

    @PayloadRoot(localPart = "ConsulterHistoriqueRequest", namespace = NS)
    @ResponsePayload
    public ConsulterHistoriqueResponse consulterHistorique(@RequestPayload ConsulterHistoriqueRequest demande,
                                                            MessageContext contexte) {
        validerEnteteSecurite(contexte);
        LocalDate debut = null;
        LocalDate fin = null;
        PeriodeType periode = demande.getPeriode();
        if (periode != null) {
            debut = enLocalDate(periode.getDateDebut());
            fin = enLocalDate(periode.getDateFin());
        }
        return service.consulterHistorique(demande.getIdPatient(), debut, fin);
    }

    @PayloadRoot(localPart = "ComparerPrisesEnChargeRequest", namespace = NS)
    @ResponsePayload
    public ComparerPrisesEnChargeResponse comparerPrisesEnCharge(
            @RequestPayload ComparerPrisesEnChargeRequest demande, MessageContext contexte) {
        validerEnteteSecurite(contexte);
        return service.comparerPrisesEnCharge(demande.getNumeroFeuillePremiere(),
                demande.getNumeroFeuilleSeconde());
    }

    // ---- Securite : validation de l'en-tete EnteteSecurite ----

    private void validerEnteteSecurite(MessageContext contexte) {
        SoapMessage message = (SoapMessage) contexte.getRequest();
        if (message == null || message.getSoapHeader() == null) {
            throw authEchouee("En-tete de securite absent");
        }
        Iterator<SoapHeaderElement> elements = message.getSoapHeader().examineAllHeaderElements();
        while (elements.hasNext()) {
            SoapHeaderElement element = elements.next();
            if (NS.equals(element.getName().getNamespaceURI())
                    && "EnteteSecurite".equals(element.getName().getLocalPart())) {
                Source source = element.getSource();
                try {
                    Unmarshaller unmarshaller = jaxbEnteteSecurite.createUnmarshaller();
                    EnteteSecurite entete = (EnteteSecurite) unmarshaller.unmarshal(source);
                    if (!jetonAttendu.equals(entete.getJeton())) {
                        throw authEchouee("Jeton de securite invalide");
                    }
                    return; // en-tete valide
                } catch (ErreurMetierException e) {
                    throw e;
                } catch (Exception e) {
                    throw authEchouee("En-tete de securite illisible");
                }
            }
        }
        throw authEchouee("En-tete EnteteSecurite requis");
    }

    private ErreurMetierException authEchouee(String message) {
        return new ErreurMetierException(ErreurMetierException.AUTH_ECHOUEE, message);
    }

    private LocalDate enLocalDate(XMLGregorianCalendar calendrier) {
        return calendrier == null ? null : LocalDate.parse(calendrier.toXMLFormat());
    }
}
