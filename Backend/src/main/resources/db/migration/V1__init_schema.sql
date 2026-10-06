CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       role VARCHAR(20) NOT NULL
);

CREATE TABLE players (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         position VARCHAR(50),
                         team_name VARCHAR(100)
);

CREATE TABLE matches (
                         id BIGSERIAL PRIMARY KEY,
                         home_team VARCHAR(100) NOT NULL,
                         away_team VARCHAR(100) NOT NULL,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);