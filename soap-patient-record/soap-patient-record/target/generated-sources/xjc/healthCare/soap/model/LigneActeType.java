//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.11.29 à 03:56:04 PM CET
//

package healthCare.soap.model;

import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;


/**
 * Ligne calculee d'une feuille de soins.
 * 
 * <p>Classe Java pour LigneActeType complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="LigneActeType">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="codeActe" type="{http://smarthealth.example.com/dossierpatient}CodeActeType"/>
 *         <element name="libelle" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="tarifReference" type="{http://smarthealth.example.com/dossierpatient}MontantType"/>
 *         <element name="tauxRemboursement" type="{http://smarthealth.example.com/dossierpatient}TauxRemboursementType"/>
 *         <element name="partAssurance" type="{http://smarthealth.example.com/dossierpatient}MontantType"/>
 *         <element name="partPatient" type="{http://smarthealth.example.com/dossierpatient}MontantType"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "LigneActeType", propOrder = {
    "codeActe",
    "libelle",
    "tarifReference",
    "tauxRemboursement",
    "partAssurance",
    "partPatient"
})
public class LigneActeType {

    @XmlElement(required = true)
    protected String codeActe;
    @XmlElement(required = true)
    protected String libelle;
    @XmlElement(required = true)
    protected BigDecimal tarifReference;
    @XmlElement(required = true)
    protected BigDecimal tauxRemboursement;
    @XmlElement(required = true)
    protected BigDecimal partAssurance;
    @XmlElement(required = true)
    protected BigDecimal partPatient;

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
     * Obtient la valeur de la propriété libelle.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getLibelle() {
        return libelle;
    }

    /**
     * Définit la valeur de la propriété libelle.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setLibelle(String value) {
        this.libelle = value;
    }

    /**
     * Obtient la valeur de la propriété tarifReference.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getTarifReference() {
        return tarifReference;
    }

    /**
     * Définit la valeur de la propriété tarifReference.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setTarifReference(BigDecimal value) {
        this.tarifReference = value;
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
     * Obtient la valeur de la propriété partAssurance.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getPartAssurance() {
        return partAssurance;
    }

    /**
     * Définit la valeur de la propriété partAssurance.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setPartAssurance(BigDecimal value) {
        this.partAssurance = value;
    }

    /**
     * Obtient la valeur de la propriété partPatient.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getPartPatient() {
        return partPatient;
    }

    /**
     * Définit la valeur de la propriété partPatient.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setPartPatient(BigDecimal value) {
        this.partPatient = value;
    }

}
