//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 07:48:26 PM CET
//

package healthCare.soap.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.xml.datatype.XMLGregorianCalendar;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour FeuilleDeSoinsType complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="FeuilleDeSoinsType">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="numeroFeuille" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="dateEmission" type="{http://www.w3.org/2001/XMLSchema}dateTime"/>
 *         <element name="idPatient" type="{http://smarthealth.example.com/dossierpatient}IdentifiantPatientType"/>
 *         <element name="idPraticien" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="lignes" type="{http://smarthealth.example.com/dossierpatient}LigneActeType" maxOccurs="unbounded"/>
 *         <element name="totalTarif" type="{http://smarthealth.example.com/dossierpatient}MontantType"/>
 *         <element name="totalAssurance" type="{http://smarthealth.example.com/dossierpatient}MontantType"/>
 *         <element name="totalPatient" type="{http://smarthealth.example.com/dossierpatient}MontantType"/>
 *         <element name="statut" type="{http://smarthealth.example.com/dossierpatient}StatutFeuilleType"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "FeuilleDeSoinsType", propOrder = {
    "numeroFeuille",
    "dateEmission",
    "idPatient",
    "idPraticien",
    "lignes",
    "totalTarif",
    "totalAssurance",
    "totalPatient",
    "statut"
})
public class FeuilleDeSoinsType {

    @XmlElement(required = true)
    protected String numeroFeuille;
    @XmlElement(required = true)
    @XmlSchemaType(name = "dateTime")
    protected XMLGregorianCalendar dateEmission;
    @XmlElement(required = true)
    protected String idPatient;
    @XmlElement(required = true)
    protected String idPraticien;
    @XmlElement(required = true)
    protected List<LigneActeType> lignes;
    @XmlElement(required = true)
    protected BigDecimal totalTarif;
    @XmlElement(required = true)
    protected BigDecimal totalAssurance;
    @XmlElement(required = true)
    protected BigDecimal totalPatient;
    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    protected StatutFeuilleType statut;

    /**
     * Obtient la valeur de la propriété numeroFeuille.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroFeuille() {
        return numeroFeuille;
    }

    /**
     * Définit la valeur de la propriété numeroFeuille.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroFeuille(String value) {
        this.numeroFeuille = value;
    }

    /**
     * Obtient la valeur de la propriété dateEmission.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDateEmission() {
        return dateEmission;
    }

    /**
     * Définit la valeur de la propriété dateEmission.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDateEmission(XMLGregorianCalendar value) {
        this.dateEmission = value;
    }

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
     * Obtient la valeur de la propriété idPraticien.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdPraticien() {
        return idPraticien;
    }

    /**
     * Définit la valeur de la propriété idPraticien.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdPraticien(String value) {
        this.idPraticien = value;
    }

    /**
     * Gets the value of the lignes property.
     * 
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore, any modification you make to the
     * returned list will be present inside the Jakarta XML Binding object.
     * This is why there is not a {@code set} method for the lignes property.</p>
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * </p>
     * <pre>
     * getLignes().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link LigneActeType }
     * </p>
     * 
     * 
     * @return
     *     The value of the lignes property.
     */
    public List<LigneActeType> getLignes() {
        if (lignes == null) {
            lignes = new ArrayList<>();
        }
        return this.lignes;
    }

    /**
     * Obtient la valeur de la propriété totalTarif.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getTotalTarif() {
        return totalTarif;
    }

    /**
     * Définit la valeur de la propriété totalTarif.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setTotalTarif(BigDecimal value) {
        this.totalTarif = value;
    }

    /**
     * Obtient la valeur de la propriété totalAssurance.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getTotalAssurance() {
        return totalAssurance;
    }

    /**
     * Définit la valeur de la propriété totalAssurance.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setTotalAssurance(BigDecimal value) {
        this.totalAssurance = value;
    }

    /**
     * Obtient la valeur de la propriété totalPatient.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getTotalPatient() {
        return totalPatient;
    }

    /**
     * Définit la valeur de la propriété totalPatient.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setTotalPatient(BigDecimal value) {
        this.totalPatient = value;
    }

    /**
     * Obtient la valeur de la propriété statut.
     * 
     * @return
     *     possible object is
     *     {@link StatutFeuilleType }
     *     
     */
    public StatutFeuilleType getStatut() {
        return statut;
    }

    /**
     * Définit la valeur de la propriété statut.
     * 
     * @param value
     *     allowed object is
     *     {@link StatutFeuilleType }
     *     
     */
    public void setStatut(StatutFeuilleType value) {
        this.statut = value;
    }

}
