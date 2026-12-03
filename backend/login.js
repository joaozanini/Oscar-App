const crypto = require('crypto');

function senhaConfere(senha, senhaGravada) {
    const partes = senhaGravada.split(':');

    if (partes.length !== 2) {
        return false;
    }

    const hashGravado = Buffer.from(partes[1], 'hex');
    const hashDigitado = crypto.scryptSync(senha, partes[0], 64);

    return hashGravado.length === hashDigitado.length
        && crypto.timingSafeEqual(hashGravado, hashDigitado);
}

module.exports = (app, db) => {
    app.post('/login', (req, res) => {
        try {
            const dados = req.body || {};
            const login = dados.login;
            const senha = dados.senha;

            if (typeof login !== 'string' || typeof senha !== 'string' || login === '' || senha === '') {
                return res.status(400).json({ erro: 'Informe login e senha' });
            }

            const usuario = db
                .prepare('SELECT id, nome, senha FROM usuario WHERE login = ?')
                .get(login);

            if (!usuario || !senhaConfere(senha, usuario.senha)) {
                return res.status(401).json({ erro: 'Login ou senha inválidos' });
            }

            const token = Math.floor(Math.random() * 101);
            db.prepare('UPDATE usuario SET token = ? WHERE id = ?').run(token, usuario.id);

            const voto = db
                .prepare('SELECT filme_id, diretor_id FROM voto WHERE usuario_id = ?')
                .get(usuario.id);

            if (voto) {
                res.status(200).json({
                    nome: usuario.nome,
                    token: token,
                    jaVotou: true,
                    filmeId: voto.filme_id,
                    diretorId: voto.diretor_id
                });
            } else {
                res.status(200).json({
                    nome: usuario.nome,
                    token: token,
                    jaVotou: false,
                    filmeId: null,
                    diretorId: null
                });
            }
        } catch (e) {
            res.status(500).json({ erro: 'Erro no servidor' });
        }
    });
};
