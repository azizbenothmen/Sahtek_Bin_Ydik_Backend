//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.11.29 à 08:21:34 PM CET
//

package healthCare.soap.model;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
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
 *         <element name="differences" type="{http://smarthealth.example.com/dossierpatient}DifferenceGarantieType" maxOccurs="unbounded" minOccurs="0"/>
 *         <element name="identiques" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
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
    "differences",
    "identiques"
})
@XmlRootElement(name = "ComparerPrisesEnChargeResponse")
public class ComparerPrisesEnChargeResponse {

    protected List<DifferenceGarantieType> differences;
    protected boolean identiques;

    /**
     * Gets the value of the differences property.
     * 
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore, any modification you make to the
     * returned list will be present inside the Jakarta XML Binding object.
     * This is why there is not a {@code set} method for the differences property.</p>
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * </p>
     * <pre>
     * getDifferences().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link DifferenceGarantieType }
     * </p>
     * 
     * 
     * @return
     *     The value of the differences property.
     */
    public List<DifferenceGarantieType> getDifferences() {
        if (differences == null) {
            differences = new ArrayList<>();
        }
        return this.differences;
    }

    /**
     * Obtient la valeur de la propriété identiques.
     * 
     */
    public boolean isIdentiques() {
        return identiques;
    }

    /**
     * Définit la valeur de la propriété identiques.
     * 
     */
    public void setIdentiques(boolean value) {
        this.identiques = value;
    }

}
