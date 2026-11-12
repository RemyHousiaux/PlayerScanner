package org.example.Enums;

public enum PositionOnField {
    GARDIEN ("Gardien"),
    DEFENSEUR_GAUCHE("Défenseur Gauche"),
    DEFENSEUR_DROIT("Défenseur Droit"),
    DEFENSEUR_CENTRALE("Défenseur Centrale"),
    MILIEU_GAUCHE("Milieu Gauche"),
    MILIEU_DROIT("Milieu Droit"),
    MILIEU("Milieu"),
    MILIEU_OFFENSIF("Milieu Offensif"),
    MILIEU_DEFENSIF("Milieu Défensif"),
    AILIER("Ailier"),
    ATTAQUANT("Attaquant");

    private final String label;

    PositionOnField(String label){
        this.label = label;
    }

    public String getLabel(){
        return label;
    }
}
