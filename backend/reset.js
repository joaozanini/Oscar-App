const Database = require('better-sqlite3');
const fs = require('fs');
const path = require('path');

// apaga tudo
const db = new Database(path.join(__dirname, 'oscar.db'));
db.pragma('foreign_keys = ON');
db.exec(fs.readFileSync(path.join(__dirname, 'banco.sql'), 'utf8'));
db.close();

console.log('Banco resetado: 6 usuários, 1 voto confirmado (carla)');
