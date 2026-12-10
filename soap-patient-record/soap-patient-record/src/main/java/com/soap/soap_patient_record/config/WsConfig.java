package com.soap.soap_patient_record.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;

// Configuration Spring WS : servlet SOAP sur /ws/* et exposition du WSDL contract-first.
// Le WSDL est servi sur http://localhost:8083/ws/dossier-patient.wsdl
// (l'adresse soap:address du WDL servi est reecrite vers le vrai hote/port grace
// a transformWsdlLocations).
@Configuration
@EnableWs
public class WsConfig {

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> servletSoap(ApplicationContext contexte) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(contexte);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "dossier-patient")
    public SimpleWsdl11Definition dossierPatientWsdl() {
        return new SimpleWsdl11Definition(new ClassPathResource("wsdl/DossierPatient.wsdl"));
    }

    // Traduit les erreurs metier en fault SOAP <ErreurMetier> (detecte par le MessageDispatcher)
    @Bean
    public com.soap.soap_patient_record.exception.ErreurMetierExceptionResolver erreurMetierExceptionResolver() {
        return new com.soap.soap_patient_record.exception.ErreurMetierExceptionResolver();
    }
}
