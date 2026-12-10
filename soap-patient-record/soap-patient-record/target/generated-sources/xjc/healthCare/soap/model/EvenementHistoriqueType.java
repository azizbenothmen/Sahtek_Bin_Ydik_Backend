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
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour EvenementHistoriqueType complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="EvenementHistoriqueType">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="date" type="{http://www.w3.org/2001/XMLSchema}date"/>
 *         <element name="type" type="{http://smarthealth.example.com/dossierpatient}TypeEvenementType"/>
 *         <element name="description" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="idPraticien" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="numeroFeuille" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EvenementHistoriqueType", propOrder = {
    "date",
    "type",
    "description",
    "idPraticien",
    "numeroFeuille"
})
public class EvenementHistoriqueType {

    @XmlElement(required = true)
    @XmlSchemaType(name = "date")
    protected XMLGregorianCalendar date;
    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    protected TypeEvenementType type;
    @XmlElement(required = true)
    protected String description;
    @XmlElement(required = true)
    protected String idPraticien;
    protected String numeroFeuille;

    /**
     * Obtient la valeur de la propriété date.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDate() {
        return date;
    }

    /**
     * Définit la valeur de la propriété date.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDate(XMLGregorianCalendar value) {
        this.date = value;
    }

    /**
     * Obtient la valeur de la propriété type.
     * 
     * @return
     *     possible object is
     *     {@link TypeEvenementType }
     *     
     */
    public TypeEvenementType getType() {
        return type;
    }

    /**
     * Définit la valeur de la propriété type.
     * 
     * @param value
     *     allowed object is
     *     {@link TypeEvenementType }
     *     
     */
    public void setType(TypeEvenementType value) {
        this.type = value;
    }

    /**
     * Obtient la valeur de la propriété description.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDescription() {
        return description;
    }

    /**
     * Définit la valeur de la propriété description.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDescription(String value) {
        this.description = value;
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

}
