module.exports = (app, db) => {
    app.post('/voto', (req, res) => {
        try {
            const dados = req.body || {};
            const login = dados.login;
            const token = dados.token;
            const filmeId = dados.filmeId;
            const diretorId = dados.diretorId;

            if (typeof login !== 'string' || login === ''
                || !Number.isInteger(token)
                || typeof filmeId !== 'string' || filmeId === ''
                || typeof diretorId !== 'string' || diretorId === '') {
                return res.status(400).json({ erro: 'Informe login, token, filme e diretor' });
            }

            // aq ve se o login e token são válidos
            const usuario = db
                .prepare('SELECT id, token FROM usuario WHERE login = ?')
                .get(login);

            if (!usuario || usuario.token === null || usuario.token !== token) {
                return res.status(401).json({ erro: 'Token inválido' });
            }

            // ve se já votou
            const voto = db
                .prepare('SELECT id FROM voto WHERE usuario_id = ?')
                .get(usuario.id);

            if (voto) {
                return res.status(400).json({ erro: 'Usuário já votou' });
            }

            // grava
            db.prepare(`INSERT INTO voto (usuario_id, filme_id, diretor_id, data)
                        VALUES (?, ?, ?, datetime('now'))`)
                .run(usuario.id, filmeId, diretorId);

            res.status(200).json({ mensagem: 'Voto registrado' });
        } catch (e) {
            res.status(500).json({ erro: 'Erro no servidor' });
        }
    });
};