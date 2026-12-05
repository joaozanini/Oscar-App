const express = require('express');
const Database = require('better-sqlite3');
const fs = require('fs');
const path = require('path');

const arquivoBanco = path.join(__dirname, 'oscar.db');
const bancoNovo = !fs.existsSync(arquivoBanco);

const db = new Database(arquivoBanco);
db.pragma('foreign_keys = ON');

if (bancoNovo) {
    db.exec(fs.readFileSync(path.join(__dirname, 'banco.sql'), 'utf8'));
}

const app = express();
app.use(express.json());

require('./login')(app, db);
require('./voto')(app, db);

app.use((req, res) => {
    res.status(404).json({ erro: 'Endereço não encontrado' });
});

app.use((err, req, res, next) => {
    if (err.type === 'entity.parse.failed') {
        return res.status(400).json({ erro: 'JSON inválido' });
    }
    res.status(500).json({ erro: 'Erro no servidor' });
});

app.listen(3000, () => {
    console.log('Sistema Central rodando na porta 3000');
});