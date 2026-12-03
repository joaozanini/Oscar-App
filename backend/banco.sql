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
INSERT INTO usuario (login, senha, nome) VALUES ('ana', '9d10f9c4a332eb1e89784cb64eba3653:cbf10abb16ce75136f4bf3fa8299ec3c6315ba2d26d1f03f136bcfa842b35f78f20e75a8d27d6a6e82e385fb4558db807e5dfd4803a2874c4426a04e68ccf743', 'Ana Silva');
INSERT INTO usuario (login, senha, nome) VALUES ('bruno', 'd537fef67e5b7c7245d0b0cffcb496b8:4a774c06d2d4d2aedcafee2f7ac53a53bdf8bfba9f8dc3c1041ea588734221031bbb93c7eec584efd19b66fc1d314355d13c9116105989429fe3f9b6fc784cf6', 'Bruno Souza');

-- 3: Usuário que já tem voto confirmado (id = 3)
INSERT INTO usuario (login, senha, nome, token) VALUES ('carla', '99c5dff5ccc2fd58a9344e6dbed76091:1800b10da11bf37d260ebd6cb72a91809360ae43cdbfa1f050c71fede3803ff2185c327ef227f96a920e8787ae48d37ac06a96a4fa77a7229e7a0abadd5375c2', 'Carla Mendes', 42);

-- 4, 5 e 6: Para os testes do grupo
INSERT INTO usuario (login, senha, nome) VALUES ('diego', '7c5ff22116f672692cbf4d77a4ba9de5:e54d95ef6f383fa6b1f84f4aff62b5225c50b13328c0980dff3f6726bbb7938ed4c234145153898bae0ca967edbb86e193c2c80a64cbe5ffdad061d2a03d9680', 'Diego Oliveira');
INSERT INTO usuario (login, senha, nome) VALUES ('elena', '2b70154835c56f139cda987004bb4fdf:6bfc14bd4eb1a719b1046d4398ce05783951a05b15bbd4932f2b00a1f3491b3b7667c52ca6141fa7ff9b73a0cc8fac740ce5f369f92ebbed76829b56674953da', 'Elena Costa');
INSERT INTO usuario (login, senha, nome) VALUES ('fabio', '28940881fbcbff7739a315126c24ce79:3a5ddad8923a27123ab743d56c684425350e5ddac354cd36ab540933b05fe363a974e4aa917780cf11aef64bde86f0cac6ea62db12048962f722893e25d887b8', 'Fábio Santos');

-- Voto confirmado da Carla (usuario_id = 3)
INSERT INTO voto (usuario_id, filme_id, diretor_id, data)
VALUES (3, '1', '1', datetime('now'));