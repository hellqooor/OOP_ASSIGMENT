CREATE DATABASE IF NOT EXISTS pokemon;
USE pokemon;

CREATE TABLE IF NOT EXISTS item (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    nama_item VARCHAR(100) NOT NULL,
    deskripsi_item VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pokemon (
    id_poke INT AUTO_INCREMENT PRIMARY KEY,
    nama_pokemon VARCHAR(100) NOT NULL,
    id_item INT NULL,
    weakness ENUM('Fire', 'Grass', 'Water') NOT NULL,
    deskripsi VARCHAR(255) NOT NULL,
    CONSTRAINT fk_pokemon_item
        FOREIGN KEY (id_item) REFERENCES item(id_item)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS statistik (
    id_stat INT AUTO_INCREMENT PRIMARY KEY,
    id_poke INT NOT NULL UNIQUE,
    level INT NOT NULL DEFAULT 1 CHECK (level BETWEEN 1 AND 100),
    type ENUM('Fire', 'Grass', 'Water') NOT NULL,
    CONSTRAINT fk_statistik_pokemon
        FOREIGN KEY (id_poke) REFERENCES pokemon(id_poke)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS trainer (
    id_trainer INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    id_poke INT NULL,
    id_item INT NULL,
    CONSTRAINT fk_trainer_pokemon
        FOREIGN KEY (id_poke) REFERENCES pokemon(id_poke)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT fk_trainer_item
        FOREIGN KEY (id_item) REFERENCES item(id_item)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO item (nama_item, deskripsi_item) VALUES
('Miracle Seed', 'Meningkatkan kekuatan serangan tipe Grass'),
('Charcoal', 'Meningkatkan kekuatan serangan tipe Fire'),
('Mystic Water', 'Meningkatkan kekuatan serangan tipe Water'),
('Potion', 'Memulihkan sedikit HP Pokemon');

INSERT INTO pokemon (nama_pokemon, id_item, weakness, deskripsi) VALUES
('Bulbasaur', 1, 'Fire', 'Pokemon bibit dengan tanaman di punggungnya'),
('Charmander', 2, 'Water', 'Pokemon kadal dengan api di ujung ekornya'),
('Squirtle', 3, 'Grass', 'Pokemon kura-kura kecil dengan cangkang keras');

INSERT INTO statistik (id_poke, level, type) VALUES
(1, 12, 'Grass'),
(2, 10, 'Fire'),
(3, 11, 'Water');

INSERT INTO trainer (nama, id_poke, id_item) VALUES
('Red', 1, 4),
('Ash', 2, 4),
('Misty', 3, 3);