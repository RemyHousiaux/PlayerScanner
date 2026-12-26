-- Le barème contient des quarts de point (ex. 0,25) : un nombre entier ne suffit plus
ALTER TABLE player_stats ALTER COLUMN points_impact TYPE NUMERIC(4, 2);

-- Les données de test (V2) avaient d'anciens points : on les aligne sur le barème de ActionType
UPDATE player_stats SET points_impact = 1 WHERE action_type = 'BUT';
UPDATE player_stats SET points_impact = 0.5 WHERE action_type IN ('PASSE_DECISIVE', 'ARRET');
