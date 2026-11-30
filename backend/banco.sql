PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS voto;
DROP TABLE IF EXISTS usuario;

create table usuario (id INTEGER PRIMARY KEY
, login TEXT NOT NULL UNIQUE
, senha TEXT NOT NULL
, nome TEXT NOT NULL
, token INTEGER
);

CREATE INDEX idx_usuario_login ON usuario(login);

 create table voto(id INTEGER PRIMARY KEY AUTOINCREMENT
 , usuario_id INTEGER NOT NULL UNIQUE
 , filme_id TEXT NOT NULL
 , diretor_id TEXT NOT NULL
 , data TEXT NOT NULL
 , FOREIGN KEY (usuario_id) REFERENCES usuario(id)
 );

-- 1 e 2: Reservados para a defesa (nunca usados)
INSERT INTO usuario (login, senha, nome) VALUES ('ana', '1234', 'Ana Silva');
INSERT INTO usuario (login, senha, nome) VALUES ('bruno', '1234', 'Bruno Souza');

-- 3: Usuário que já tem voto confirmado (id = 3)
INSERT INTO usuario (login, senha, nome, token) VALUES ('carla', '1234', 'Carla Mendes', 42);

-- 4, 5 e 6: Para os testes do grupo
INSERT INTO usuario (login, senha, nome) VALUES ('diego', '1234', 'Diego Oliveira');
INSERT INTO usuario (login, senha, nome) VALUES ('elena', '1234', 'Elena Costa');
INSERT INTO usuario (login, senha, nome) VALUES ('fabio', '1234', 'Fábio Santos');

-- Voto confirmado da Carla (usuario_id = 3)
INSERT INTO voto (usuario_id, filme_id, diretor_id, data)
VALUES (3, '1', '1', datetime('now'));