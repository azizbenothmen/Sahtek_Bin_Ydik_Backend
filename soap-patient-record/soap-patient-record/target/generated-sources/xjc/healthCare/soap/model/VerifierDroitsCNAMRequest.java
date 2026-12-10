//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 09:00:08 PM CET
//

package healthCare.soap.model;

import javax.xml.datatype.XMLGregorianCalendar;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour anonymous complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType>
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="idPatient" type="{http://smarthealth.example.com/dossierpatient}IdentifiantPatientType"/>
 *         <element name="codeActe" type="{http://smarthealth.example.com/dossierpatient}CodeActeType"/>
 *         <element name="dateSoin" type="{http://www.w3.org/2001/XMLSchema}date" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "idPatient",
    "codeActe",
    "dateSoin"
})
@XmlRootElement(name = "VerifierDroitsCNAMRequest")
public class VerifierDroitsCNAMRequest {

    @XmlElement(required = true)
    protected String idPatient;
    @XmlElement(required = true)
    protected String codeActe;
    @XmlSchemaType(name = "date")
    protected XMLGregorianCalendar dateSoin;

    /**
     * Obtient la valeur de la propriété idPatient.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdPatient() {
        return idPatient;
    }

    /**
     * Définit la valeur de la propriété idPatient.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdPatient(String value) {
        this.idPatient = value;
    }

    /**
     * Obtient la valeur de la propriété codeActe.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCodeActe() {
        return codeActe;
    }

    /**
     * Définit la valeur de la propriété codeActe.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCodeActe(String value) {
        this.codeActe = value;
    }

    /**
     * Obtient la valeur de la propriété dateSoin.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDateSoin() {
        return dateSoin;
    }

    /**
     * Définit la valeur de la propriété dateSoin.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDateSoin(XMLGregorianCalendar value) {
        this.dateSoin = value;
    }

}
