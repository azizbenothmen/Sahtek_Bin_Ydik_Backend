package com.soap.soap_patient_record.exception;

import healthCare.soap.model.ErreurMetier;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.ws.soap.SoapFault;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

// Traduit les ErreurMetierException en fault SOAP <ErreurMetier> conforme au WSDL :
//   <soap:fault> avec faultstring = message metier
//   et un detail contenant l'element <ErreurMetier> (code / message / details).
// Enregistre comme bean Spring, il est detecte automatiquement par le MessageDispatcher.
public class ErreurMetierExceptionResolver extends SoapFaultMappingExceptionResolver {

    private static final Logger log = LoggerFactory.getLogger(ErreurMetierExceptionResolver.class);

    private final Marshaller marshaller;

    public ErreurMetierExceptionResolver() {
        java.util.Properties mappings = new java.util.Properties();
        mappings.setProperty(ErreurMetierException.class.getName(), "CLIENT");
        setExceptionMappings(mappings);
        SoapFaultDefinition defaut = new SoapFaultDefinition();
        defaut.setFaultCode(SoapFaultDefinition.CLIENT);
        setDefaultFault(defaut);
        setOrder(Ordered.HIGHEST_PRECEDENCE);
        try {
            this.marshaller = JAXBContext.newInstance(ErreurMetier.class).createMarshaller();
        } catch (JAXBException e) {
            throw new IllegalStateException("Contexte JAXB ErreurMetier indisponible", e);
        }
    }

    @Override
    protected void customizeFault(Object endpoint, Exception ex, SoapFault fault) {
        if (ex instanceof ErreurMetierException erreur) {
            try {
                ErreurMetier metier = new ErreurMetier();
                metier.setCode(erreur.getCode());
                metier.setMessage(erreur.getMessage());
                metier.setDetails(erreur.getDetails());
                marshaller.marshal(metier, fault.addFaultDetail().getResult());
            } catch (JAXBException e) {
                log.warn("Detail ErreurMetier non serialise : {}", e.getMessage());
            }
        }
    }

}
