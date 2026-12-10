//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.8 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source.
// Généré le : 2026.12.10 à 09:00:08 PM CET
//

package healthCare.soap.model;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;


/**
 * 
 * 
 * <p>Classe Java pour TypeEvenementType.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * <pre>{@code
 * <simpleType name="TypeEvenementType">
 *   <restriction base="{http://www.w3.org/2001/XMLSchema}string">
 *     <enumeration value="CONSULTATION"/>
 *     <enumeration value="ACTE"/>
 *     <enumeration value="HOSPITALISATION"/>
 *   </restriction>
 * </simpleType>
 * }</pre>
 * 
 */
@XmlType(name = "TypeEvenementType")
@XmlEnum
public enum TypeEvenementType {

    CONSULTATION,
    ACTE,
    HOSPITALISATION;

    public String value() {
        return name();
    }

    public static TypeEvenementType fromValue(String v) {
        return valueOf(v);
    }

}
