-- Rond occupé par le joueur sur le terrain (1 = gardien ... 11). NULL = pas placé sur le terrain.
ALTER TABLE match_players ADD COLUMN lineup_slot integer CHECK (lineup_slot BETWEEN 1 AND 11);
