-- Création de la table de liaison entre les matchs et les joueurs (Feuille de match)
CREATE TABLE match_players (
                               id BIGSERIAL PRIMARY KEY,
                               match_id BIGINT NOT NULL REFERENCES matches(id) ON DELETE CASCADE,
                               player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
                               role_in_match VARCHAR(20), -- ex: 'TITULAIRE', 'REMPLACANT'
                               CONSTRAINT unique_match_player UNIQUE (match_id, player_id)
);