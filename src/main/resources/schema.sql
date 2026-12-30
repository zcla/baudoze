--------- auth_user ---------

CREATE TABLE IF NOT EXISTS auth_user (
	id INTEGER PRIMARY KEY,
    provider TEXT NOT NULL,
    subject TEXT NOT NULL,
    nome TEXT,
    email TEXT,
    url_imagem TEXT,
    imagem BLOB,
    imagem_content_type TEXT,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultimo_login_em DATETIME DEFAULT CURRENT_TIMESTAMP,
	UNIQUE (provider, subject)
);

CREATE TABLE IF NOT EXISTS auth_role (
	role TEXT PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS auth_user_role (
	auth_user_id INTEGER NOT NULL,
	role TEXT NOT NULL,
	PRIMARY KEY (auth_user_id, role),
	FOREIGN KEY (auth_user_id) REFERENCES auth_user(id),
	FOREIGN KEY (role) REFERENCES auth_role(role)
);

--------- biblia ---------

-- Nova Vulgata
CREATE TABLE IF NOT EXISTS nova_vulgata (
	id INTEGER PRIMARY KEY,
	livro TEXT NOT NULL,
	capitulo TEXT NOT NULL,
	versiculo TEXT NOT NULL,
	texto TEXT NOT NULL,
	ordem INTEGER NOT NULL,
    UNIQUE (livro, capitulo, versiculo),
	UNIQUE (ordem)
);

CREATE TABLE IF NOT EXISTS nova_vulgata_pdf (
	livro TEXT NOT NULL,
	capitulo TEXT NOT NULL,
	pagina INTEGER NOT NULL,
    UNIQUE (livro, capitulo)
);

-- Outras Bíblias
CREATE TABLE IF NOT EXISTS biblia (
	id INTEGER PRIMARY KEY,
	codigo TEXT NOT NULL, -- necessário para a importação
	nome TEXT NOT NULL,
	fonte TEXT,
	idioma TEXT
);

CREATE TABLE IF NOT EXISTS livro (
	id INTEGER PRIMARY KEY,
	biblia_id INTEGER NOT NULL,
	nome TEXT,
	sigla TEXT NOT NULL,
	FOREIGN KEY (biblia_id) REFERENCES biblia(id)
);

CREATE TABLE IF NOT EXISTS capitulo (
	id INTEGER PRIMARY KEY,
	livro_id INTEGER NOT NULL,
	numero TEXT NOT NULL,
	FOREIGN KEY (livro_id) REFERENCES livro(id)
);

CREATE TABLE IF NOT EXISTS versiculo (
	id INTEGER PRIMARY KEY,
	capitulo_id INTEGER NOT NULL,
	numero TEXT NOT NULL,
	texto TEXT NOT NULL,
	FOREIGN KEY (capitulo_id) REFERENCES capitulo(id)
);

-- Mapeamento outras Bíblias -> Nova Vulgata
CREATE TABLE IF NOT EXISTS versiculo_nova_vulgata (
	id INTEGER PRIMARY KEY,
	versiculo_id INTEGER,
	nova_vulgata_id INTEGER,
	FOREIGN KEY (versiculo_id) REFERENCES versiculo(id),
	FOREIGN KEY (nova_vulgata_id) REFERENCES nova_vulgata(id),
	UNIQUE (versiculo_id, nova_vulgata_id)
);
