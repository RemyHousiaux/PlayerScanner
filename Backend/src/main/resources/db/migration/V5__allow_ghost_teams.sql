-- Une équipe "fantôme" représente un adversaire qui n'utilise pas PlayerScanner : elle n'a ni club ni coach
ALTER TABLE teams ALTER COLUMN club_id DROP NOT NULL;
