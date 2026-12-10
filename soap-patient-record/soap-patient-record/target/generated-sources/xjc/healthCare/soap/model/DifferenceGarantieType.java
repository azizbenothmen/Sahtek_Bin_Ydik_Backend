//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 07:48:26 PM CET
//

package healthCare.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour DifferenceGarantieType complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType name="DifferenceGarantieType">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="critere" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="valeurPremiere" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="valeurSeconde" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DifferenceGarantieType", propOrder = {
    "critere",
    "valeurPremiere",
    "valeurSeconde"
})
public class DifferenceGarantieType {

    @XmlElement(required = true)
    protected String critere;
    @XmlElement(required = true)
    protected String valeurPremiere;
    @XmlElement(required = true)
    protected String valeurSeconde;

    /**
     * Obtient la valeur de la propriété critere.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getCritere() {
        return critere;
    }

    /**
     * Définit la valeur de la propriété critere.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setCritere(String value) {
        this.critere = value;
    }

    /**
     * Obtient la valeur de la propriété valeurPremiere.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getValeurPremiere() {
        return valeurPremiere;
    }

    /**
     * Définit la valeur de la propriété valeurPremiere.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setValeurPremiere(String value) {
        this.valeurPremiere = value;
    }

    /**
     * Obtient la valeur de la propriété valeurSeconde.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getValeurSeconde() {
        return valeurSeconde;
    }

    /**
     * Définit la valeur de la propriété valeurSeconde.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setValeurSeconde(String value) {
        this.valeurSeconde = value;
    }

}
