-- On se connecte avec l'email : le nom est seulement affiché, plusieurs personnes peuvent avoir le même
ALTER TABLE users DROP CONSTRAINT users_username_key;
