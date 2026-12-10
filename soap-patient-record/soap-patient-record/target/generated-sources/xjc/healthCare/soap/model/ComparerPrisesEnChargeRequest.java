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
 *         <element name="numeroFeuillePremiere" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="numeroFeuilleSeconde" type="{http://www.w3.org/2001/XMLSchema}string"/>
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
    "numeroFeuillePremiere",
    "numeroFeuilleSeconde"
})
@XmlRootElement(name = "ComparerPrisesEnChargeRequest")
public class ComparerPrisesEnChargeRequest {

    @XmlElement(required = true)
    protected String numeroFeuillePremiere;
    @XmlElement(required = true)
    protected String numeroFeuilleSeconde;

    /**
     * Obtient la valeur de la propriété numeroFeuillePremiere.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroFeuillePremiere() {
        return numeroFeuillePremiere;
    }

    /**
     * Définit la valeur de la propriété numeroFeuillePremiere.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroFeuillePremiere(String value) {
        this.numeroFeuillePremiere = value;
    }

    /**
     * Obtient la valeur de la propriété numeroFeuilleSeconde.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNumeroFeuilleSeconde() {
        return numeroFeuilleSeconde;
    }

    /**
     * Définit la valeur de la propriété numeroFeuilleSeconde.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNumeroFeuilleSeconde(String value) {
        this.numeroFeuilleSeconde = value;
    }

}
