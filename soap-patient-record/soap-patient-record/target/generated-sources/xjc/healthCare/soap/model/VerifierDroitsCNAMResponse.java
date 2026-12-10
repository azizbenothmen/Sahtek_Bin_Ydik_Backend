//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 07:48:26 PM CET
//

package healthCare.soap.model;

import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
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
 *         <element name="patient" type="{http://smarthealth.example.com/dossierpatient}PatientType"/>
 *         <element name="couverture" type="{http://smarthealth.example.com/dossierpatient}CouvertureType"/>
 *         <element name="droitsValides" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         <element name="tauxRemboursement" type="{http://smarthealth.example.com/dossierpatient}TauxRemboursementType" minOccurs="0"/>
 *         <element name="motifRefus" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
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
    "patient",
    "couverture",
    "droitsValides",
    "tauxRemboursement",
    "motifRefus"
})
@XmlRootElement(name = "VerifierDroitsCNAMResponse")
public class VerifierDroitsCNAMResponse {

    @XmlElement(required = true)
    protected PatientType patient;
    @XmlElement(required = true)
    protected CouvertureType couverture;
    protected boolean droitsValides;
    protected BigDecimal tauxRemboursement;
    protected String motifRefus;

    /**
     * Obtient la valeur de la propriété patient.
     * 
     * @return
     *     possible object is
     *     {@link PatientType }
     *     
     */
    public PatientType getPatient() {
        return patient;
    }

    /**
     * Définit la valeur de la propriété patient.
     * 
     * @param value
     *     allowed object is
     *     {@link PatientType }
     *     
     */
    public void setPatient(PatientType value) {
        this.patient = value;
    }

    /**
     * Obtient la valeur de la propriété couverture.
     * 
     * @return
     *     possible object is
     *     {@link CouvertureType }
     *     
     */
    public CouvertureType getCouverture() {
        return couverture;
    }

    /**
     * Définit la valeur de la propriété couverture.
     * 
     * @param value
     *     allowed object is
     *     {@link CouvertureType }
     *     
     */
    public void setCouverture(CouvertureType value) {
        this.couverture = value;
    }

    /**
     * Obtient la valeur de la propriété droitsValides.
     * 
     */
    public boolean isDroitsValides() {
        return droitsValides;
    }

    /**
     * Définit la valeur de la propriété droitsValides.
     * 
     */
    public void setDroitsValides(boolean value) {
        this.droitsValides = value;
    }

    /**
     * Obtient la valeur de la propriété tauxRemboursement.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getTauxRemboursement() {
        return tauxRemboursement;
    }

    /**
     * Définit la valeur de la propriété tauxRemboursement.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setTauxRemboursement(BigDecimal value) {
        this.tauxRemboursement = value;
    }

    /**
     * Obtient la valeur de la propriété motifRefus.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getMotifRefus() {
        return motifRefus;
    }

    /**
     * Définit la valeur de la propriété motifRefus.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setMotifRefus(String value) {
        this.motifRefus = value;
    }

}
