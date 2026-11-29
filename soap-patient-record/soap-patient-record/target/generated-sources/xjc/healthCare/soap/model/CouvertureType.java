//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.11.29 à 03:56:04 PM CET
//

package healthCare.soap.model;

import javax.xml.datatype.XMLGregorianCalendar;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour CouvertureType complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="CouvertureType">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="numeroAffiliation" type="{http://smarthealth.example.com/dossierpatient}NumeroAffiliationType"/>
 *         <element name="regime" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="statutDroits" type="{http://smarthealth.example.com/dossierpatient}StatutDroitsType"/>
 *         <element name="dateDebutValidite" type="{http://www.w3.org/2001/XMLSchema}date"/>
 *         <element name="dateFinValidite" type="{http://www.w3.org/2001/XMLSchema}date" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CouvertureType", propOrder = {
    "numeroAffiliation",
    "regime",
    "statutDroits",
    "dateDebutValidite",
    "dateFinValidite"
})
public class CouvertureType {

    @XmlElement(required = true)
    protected String numeroAffiliation;
    @XmlElement(required = true)
    protected String regime;
    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    protected StatutDroitsType statutDroits;
    @XmlElement(required = true)
    @XmlSchemaType(name = "date")
    protected XMLGregorianCalendar dateDebutValidite;
    @XmlSchemaType(name = "date")
    protected XMLGregorianCalendar dateFinValidite;

    /**
     * Obtient la valeur de la propriété numeroAffiliation.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroAffiliation() {
        return numeroAffiliation;
    }

    /**
     * Définit la valeur de la propriété numeroAffiliation.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroAffiliation(String value) {
        this.numeroAffiliation = value;
    }

    /**
     * Obtient la valeur de la propriété regime.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRegime() {
        return regime;
    }

    /**
     * Définit la valeur de la propriété regime.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRegime(String value) {
        this.regime = value;
    }

    /**
     * Obtient la valeur de la propriété statutDroits.
     * 
     * @return
     *     possible object is
     *     {@link StatutDroitsType }
     *     
     */
    public StatutDroitsType getStatutDroits() {
        return statutDroits;
    }

    /**
     * Définit la valeur de la propriété statutDroits.
     * 
     * @param value
     *     allowed object is
     *     {@link StatutDroitsType }
     *     
     */
    public void setStatutDroits(StatutDroitsType value) {
        this.statutDroits = value;
    }

    /**
     * Obtient la valeur de la propriété dateDebutValidite.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDateDebutValidite() {
        return dateDebutValidite;
    }

    /**
     * Définit la valeur de la propriété dateDebutValidite.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDateDebutValidite(XMLGregorianCalendar value) {
        this.dateDebutValidite = value;
    }

    /**
     * Obtient la valeur de la propriété dateFinValidite.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDateFinValidite() {
        return dateFinValidite;
    }

    /**
     * Définit la valeur de la propriété dateFinValidite.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDateFinValidite(XMLGregorianCalendar value) {
        this.dateFinValidite = value;
    }

}
