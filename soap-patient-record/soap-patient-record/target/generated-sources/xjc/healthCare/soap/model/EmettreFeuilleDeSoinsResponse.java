//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.11.29 à 08:21:34 PM CET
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
 *         <element name="feuille" type="{http://smarthealth.example.com/dossierpatient}FeuilleDeSoinsType"/>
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
    "feuille"
})
@XmlRootElement(name = "EmettreFeuilleDeSoinsResponse")
public class EmettreFeuilleDeSoinsResponse {

    @XmlElement(required = true)
    protected FeuilleDeSoinsType feuille;

    /**
     * Obtient la valeur de la propriété feuille.
     * 
     * @return
     *     possible object is
     *     {@link FeuilleDeSoinsType }
     *     
     */
    public FeuilleDeSoinsType getFeuille() {
        return feuille;
    }

    /**
     * Définit la valeur de la propriété feuille.
     * 
     * @param value
     *     allowed object is
     *     {@link FeuilleDeSoinsType }
     *     
     */
    public void setFeuille(FeuilleDeSoinsType value) {
        this.feuille = value;
    }

}
