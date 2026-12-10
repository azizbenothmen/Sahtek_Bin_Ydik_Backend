//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 07:48:26 PM CET
//

package healthCare.soap.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;


/**
 * 
 * 
 * <p>Classe Java pour StatutFeuilleType.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * <pre>{@code
 * <simpleType name="StatutFeuilleType">
 *   <restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     <enumeration value="CERTIFIEE"/>
 *     <enumeration value="ANNULEE"/>
 *   </restriction>
 * </simpleType>
 * }</pre>
 * 
 */
@XmlType(name = "StatutFeuilleType")
@XmlEnum
public enum StatutFeuilleType {

    CERTIFIEE,
    ANNULEE;

    public String value() {
        return name();
    }

    public static StatutFeuilleType fromValue(String v) {
        return valueOf(v);
    }

}
