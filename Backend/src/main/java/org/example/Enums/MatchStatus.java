package org.example.Enums;

public enum MatchStatus {
    PROGRAMME("Programmé"),
    EN_COURS("En cours"),
    MI_TEMPS("Mi-temps"),
    FINI("Fini"),
    ANNULE("Annulé");

    private final String label;

    MatchStatus(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }
}
