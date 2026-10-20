package org.example.Enums;

public enum ActionType {
    BUT ("But"),
    PASSE_DECISIVE("Passe décisive"),
    ARRET("Arrêt"),
    ERREUR_DECISIVE("Erreur Décisive"),
    CARTON_JAUNE("Carton Jaune"),
    CARTON_ROUGE("Carton Rouge"),
    BONNE_RELANCE("Bonne Relance"),
    GOAL_CONCEDE("Goal Concedé");

    private final String label;

    ActionType(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }
}
