 -- ============================================================
-- V2 : Gestion des équipes et clubs pour les coachs
--      Un coach   -> plusieurs équipes
--      Une équipe -> 1 seul coach
--      Une équipe -> plusieurs joueurs
-- ============================================================

-- ------------------------------------------------------------
-- Table : clubs
-- Un club regroupe plusieurs équipes (ex. "Bioul" contient
-- "Réserve Bioul", "P2 Bioul", etc.)
-- ------------------------------------------------------------
CREATE TABLE clubs (
                       id         BIGSERIAL PRIMARY KEY,
                       name       VARCHAR(100) NOT NULL UNIQUE,
                       city       VARCHAR(100),
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table : teams
-- Une équipe appartient à un club et possède UN SEUL coach.
-- ------------------------------------------------------------
CREATE TABLE teams (
                       id         BIGSERIAL PRIMARY KEY,
                       name       VARCHAR(100) NOT NULL,
                       category   VARCHAR(50),                 -- ex: "Réserve", "P2", "U21"
                       club_id    BIGINT NOT NULL,
                       coach_id   BIGINT NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_teams_club
                           FOREIGN KEY (club_id) REFERENCES clubs(id)
                               ON DELETE CASCADE,
                       CONSTRAINT fk_teams_coach
                           FOREIGN KEY (coach_id) REFERENCES users(id)
                               ON DELETE RESTRICT,
                       CONSTRAINT uq_team_per_club UNIQUE (club_id, name)
);

CREATE INDEX idx_teams_club_id  ON teams(club_id);
CREATE INDEX idx_teams_coach_id ON teams(coach_id);

-- ------------------------------------------------------------
-- Lien joueur -> équipe
-- La table players est vide : on peut appliquer NOT NULL directement
-- ------------------------------------------------------------
ALTER TABLE players
    ADD COLUMN team_id BIGINT NOT NULL;

ALTER TABLE players
    ADD CONSTRAINT fk_players_team
        FOREIGN KEY (team_id) REFERENCES teams(id)
            ON DELETE CASCADE;

CREATE INDEX idx_players_team_id ON players(team_id);

-- ------------------------------------------------------------
-- Nettoyage : team_name devient redondant avec team_id -> teams.name
-- ------------------------------------------------------------
ALTER TABLE players DROP COLUMN team_name;