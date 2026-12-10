//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 09:00:08 PM CET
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
 *         <element name="jeton" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="identifiantAppelant" type="{http://www.w3.org/2001/XMLSchema}string"/>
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
    "jeton",
    "identifiantAppelant"
})
@XmlRootElement(name = "EnteteSecurite")
public class EnteteSecurite {

    @XmlElement(required = true)
    protected String jeton;
    @XmlElement(required = true)
    protected String identifiantAppelant;

    /**
     * Obtient la valeur de la propriété jeton.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getJeton() {
        return jeton;
    }

    /**
     * Définit la valeur de la propriété jeton.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setJeton(String value) {
        this.jeton = value;
    }

    /**
     * Obtient la valeur de la propriété identifiantAppelant.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getIdentifiantAppelant() {
        return identifiantAppelant;
    }

    /**
     * Définit la valeur de la propriété identifiantAppelant.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setIdentifiantAppelant(String value) {
        this.identifiantAppelant = value;
    }

}
