//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.11.29 à 03:56:04 PM CET
//

package healthCare.soap.model;

import java.util.ArrayList;
import java.util.List;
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
 *         <element name="idPatient" type="{http://smarthealth.example.com/dossierpatient}IdentifiantPatientType"/>
 *         <element name="idPraticien" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="actes" type="{http://smarthealth.example.com/dossierpatient}ActeDemandeType" maxOccurs="unbounded"/>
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
    "idPatient",
    "idPraticien",
    "actes"
})
@XmlRootElement(name = "EmettreFeuilleDeSoinsRequest")
public class EmettreFeuilleDeSoinsRequest {

    @XmlElement(required = true)
    protected String idPatient;
    @XmlElement(required = true)
    protected String idPraticien;
    @XmlElement(required = true)
    protected List<ActeDemandeType> actes;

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
     * Gets the value of the actes property.
     * 
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore, any modification you make to the
     * returned list will be present inside the Jakarta XML Binding object.
     * This is why there is not a {@code set} method for the actes property.</p>
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * </p>
     * <pre>
     * getActes().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link ActeDemandeType }
     * </p>
     * 
     * 
     * @return
     *     The value of the actes property.
     */
    public List<ActeDemandeType> getActes() {
        if (actes == null) {
            actes = new ArrayList<>();
        }
        return this.actes;
    }

}
