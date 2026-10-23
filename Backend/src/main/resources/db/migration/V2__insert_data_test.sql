-- ==========================================
-- 1. USERS (Utilisateurs : Coachs, Spectateurs, Admins)
-- ==========================================
INSERT INTO users (username, email, password_hash, role, created_at) VALUES
 ('coach_jean', 'jean.coach@fcbioul.be', '$2a$10$dummyhashpasswordstring1', 'COACH', NOW()),
 ('spectateur_luc', 'luc.spectateur@gmail.com', '$2a$10$dummyhashpasswordstring2', 'SPECTATOR', NOW()),
 ('admin_paul', 'paul.admin@playerscanner.be', '$2a$10$dummyhashpasswordstring3', 'ADMIN', NOW());


-- ==========================================
-- 2. CLUBS
-- ==========================================
INSERT INTO clubs (name, created_at) VALUES
('RFC Bioul', NOW()),
('JS Lustinoise', NOW());


-- ==========================================
-- 3. TEAMS (Équipes liées aux clubs et optionnellement à un coach)
-- ==========================================
INSERT INTO teams (name, club_id, coach_id, created_at) VALUES
('Équipe A (Séniors)', 1, 1, NOW()),
('Équipe Réserve', 1, NULL, NOW()),
('P2 Lustin', 2, NULL, NOW());


-- ==========================================
-- 4. PLAYERS (Joueurs liés aux équipes)
-- ==========================================
INSERT INTO players (first_name, last_name, preferred_position, team_id, created_at) VALUES
('Thomas', 'Meunier', 'ATTAQUANT', 1, NOW()),
('Kevin', 'De Bruyne', 'MILIEU', 1, NOW()),
('Thibaut', 'Courtois', 'GARDIEN', 1, NOW()),
('Eden', 'Hazard', 'AILIER', 2, NOW()),
('Romelu', 'Lukaku', 'ATTAQUANT', 3, NOW());


-- ==========================================
-- 5. MATCHES (Matchs entre deux équipes)
-- ==========================================
INSERT INTO matches (home_team_id, away_team_id, match_date, qr_code_token, status, created_at) VALUES
(1, 3, '2026-10-30 15:00:00', 'QR_TOKEN_BIOC_LUST_2026', 'PROGRAMME', NOW()),
(1, 2, '2026-10-15 14:30:00', 'QR_TOKEN_BIOC_RES_2026', 'FINI', NOW());


-- ==========================================
-- 6. MATCH_PLAYERS (Feuille de match)
-- ==========================================
INSERT INTO match_players (match_id, player_id, role_in_match) VALUES
(1, 1, 'TITULAIRE'),
(1, 2, 'TITULAIRE'),
(1, 3, 'TITULAIRE'),
(2, 1, 'TITULAIRE'),
(2, 4, 'REMPLACANT');


-- ==========================================
-- 7. PLAYER_STATS (Statistiques / Actions)
-- ==========================================
INSERT INTO player_stats (match_id, player_id, submitted_by_user_id, action_type, points_impact, minute_in_match, is_validated, created_at) VALUES
(2, 1, 1, 'BUT', 3, 24, true, NOW()),
(2, 1, 2, 'PASSE_DECISIVE', 1, 45, true, NOW()),
(2, 3, 1, 'ARRET', 2, 78, false, NOW());


-- ==========================================
-- 8. RATINGS (Évaluations des joueurs)
-- ==========================================
INSERT INTO ratings (match_id, player_id, evaluator_id, rating_value, is_coach_evaluation, created_at) VALUES
(2, 1, 1, 8.5, true, NOW()),
(2, 1, 2, 9.0, false, NOW()),
(2, 3, 1, 7.0, true, NOW());