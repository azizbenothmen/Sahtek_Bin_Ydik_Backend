//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.11.29 à 08:21:34 PM CET
//

package healthCare.soap.model;

import javax.xml.datatype.XMLGregorianCalendar;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * Acte propose en entree pour une feuille de soins.
 * 
 * <p>Classe Java pour ActeDemandeType complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="ActeDemandeType">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="codeActe" type="{http://smarthealth.example.com/dossierpatient}CodeActeType"/>
 *         <element name="dateActe" type="{http://www.w3.org/2001/XMLSchema}date"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ActeDemandeType", propOrder = {
    "codeActe",
    "dateActe"
})
public class ActeDemandeType {

    @XmlElement(required = true)
    protected String codeActe;
    @XmlElement(required = true)
    @XmlSchemaType(name = "date")
    protected XMLGregorianCalendar dateActe;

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
     * Obtient la valeur de la propriété dateActe.
     * 
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public XMLGregorianCalendar getDateActe() {
        return dateActe;
    }

    /**
     * Définit la valeur de la propriété dateActe.
     * 
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *     
     */
    public void setDateActe(XMLGregorianCalendar value) {
        this.dateActe = value;
    }

}
