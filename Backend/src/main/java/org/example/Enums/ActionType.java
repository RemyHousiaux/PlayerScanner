package org.example.Enums;
import java.math.BigDecimal;
public enum ActionType {
    BUT("But", "1"),
    PASSE_DECISIVE("Passe décisive", "0.5"),
    ARRET("Arrêt", "0.5"),
    BONNE_RELANCE("Bonne relance", "0.25"),
    MAUVAISE_RELANCE("Mauvaise relance", "-0.25"),
    GOAL_CONCEDE("Goal concédé", "-0.5"),
    CARTON_JAUNE("Carton jaune", "-0.5"),
    ERREUR_DECISIVE("Erreur décisive", "-1"),
    CARTON_ROUGE("Carton rouge", "-10");

    private final String label;
    private final BigDecimal points;
    ActionType(String label, String points){
        this.label = label;
        this.points = new BigDecimal(points);
    }
    public String getLabel() {
        return label;
    }
    public BigDecimal getPoints() {
        return points;
    }

}
