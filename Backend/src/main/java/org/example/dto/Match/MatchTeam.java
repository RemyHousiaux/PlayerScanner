package org.example.dto.Match;

// Une équipe telle qu'on l'affiche sur la page d'un match.
// ghost = adversaire hors PlayerScanner : personne ne remplit sa composition.
public record MatchTeam(Long id, String name, boolean ghost) {
}
