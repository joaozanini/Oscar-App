# Oscar App

Trabalho final da disciplina DS151 – Desenvolvimento para Dispositivos Móveis (UFPR).

O projeto tem duas partes: o aplicativo Android de votação do Oscar e o Sistema Central, uma API REST com banco de dados que autentica o usuário, gera o token e registra o voto.

- `android/`: aplicativo Android
- `backend/`: Sistema Central

## Sistema Central (backend)

Node.js com Express e SQLite (`better-sqlite3`). O banco é o arquivo `backend/oscar.db`, criado automaticamente na primeira execução a partir do `backend/banco.sql`.

### Como subir

Requer Node.js 22 ou mais novo.

```bash
cd backend
npm install
npm start
```

O servidor sobe na porta `3000`.

### Resetar o banco

Devolve o banco ao estado da defesa (6 usuários, 2 nunca usados e 1 com voto confirmado). Rodar depois dos testes e antes da defesa, com o servidor parado:

```bash
cd backend
npm run reset
```

### Endereço no app

O endereço do backend fica em um lugar só: `android/app/src/main/java/com/example/oscarapp/api/RetrofitConfig.kt` (`BACKEND_URL`).

- Emulador: `http://10.0.2.2:3000/` (padrão)
- Celular: `http://<IP do computador na mesma rede Wi-Fi>:3000/`

### Endpoints

Todas as requisições e respostas são JSON. Corpo que não é JSON válido recebe `400` com `{ "erro": "JSON inválido" }`, e endereço que não existe recebe `404` com `{ "erro": "Endereço não encontrado" }`.

**POST /login**

```json
{ "login": "ana", "senha": "1234" }
```

| Código | Resposta |
|---|---|
| 200 | `{ "nome": "Ana Silva", "token": 57, "jaVotou": false, "filmeId": null, "diretorId": null }` |
| 400 | `{ "erro": "Informe login e senha" }` |
| 401 | `{ "erro": "Login ou senha inválidos" }` |

A cada login o servidor sorteia um token novo de 0 a 100 e grava no usuário. Para quem já votou, `jaVotou` vem `true` com os IDs do filme e do diretor.

**POST /voto**

```json
{ "login": "ana", "token": 57, "filmeId": "3", "diretorId": "5" }
```

| Código | Resposta |
|---|---|
| 200 | `{ "mensagem": "Voto registrado" }` |
| 400 | `{ "erro": "Usuário já votou" }` ou `{ "erro": "Informe login, token, filme e diretor" }` |
| 401 | `{ "erro": "Token inválido" }` |

O servidor confere primeiro o token, depois se o usuário já votou, e só então grava. O banco aceita um único voto por usuário (`UNIQUE` em `voto.usuario_id`).

### Usuários de teste

Todos com a senha `1234`.

| Login | Nome | Situação |
|---|---|---|
| ana | Ana Silva | Nunca usado (reservado para a defesa) |
| bruno | Bruno Souza | Nunca usado (reservado para a defesa) |
| carla | Carla Mendes | Voto já confirmado (filme 1, diretor 1) |
| diego | Diego Oliveira | Testes do grupo |
| elena | Elena Costa | Testes do grupo |
| fabio | Fábio Santos | Testes do grupo |

## Integrantes

- Lucas Sarnacki Guiraud – GRR20241773
- Felipe Matheus Laskos – GRR20241326
- João Vitor Zanini Pedro – GRR20242373

## Repositório

https://github.com/joaozanini/Oscar-App
