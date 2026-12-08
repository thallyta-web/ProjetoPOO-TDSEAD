PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS pacientes (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL CHECK(length(trim(nome))>0), idade INTEGER NOT NULL CHECK(idade BETWEEN 0 AND 120), historico_lesoes TEXT, plano_tratamento TEXT, progresso TEXT);
CREATE TABLE IF NOT EXISTS fisioterapeutas (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, registro_profissional TEXT NOT NULL UNIQUE COLLATE NOCASE, especialidade TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS sessoes (id INTEGER PRIMARY KEY AUTOINCREMENT, paciente_id INTEGER NOT NULL REFERENCES pacientes(id) ON DELETE RESTRICT, fisioterapeuta_id INTEGER NOT NULL REFERENCES fisioterapeutas(id) ON DELETE RESTRICT, data TEXT NOT NULL, hora TEXT NOT NULL, anotacoes TEXT, status TEXT NOT NULL CHECK(status IN ('Agendada','Realizada','Cancelada')));
CREATE UNIQUE INDEX IF NOT EXISTS conflito_paciente ON sessoes(paciente_id,data,hora) WHERE status <> 'Cancelada';
CREATE UNIQUE INDEX IF NOT EXISTS conflito_fisio ON sessoes(fisioterapeuta_id,data,hora) WHERE status <> 'Cancelada';
CREATE TABLE IF NOT EXISTS exercicios (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, descricao TEXT NOT NULL, grupo_muscular TEXT NOT NULL, dificuldade TEXT NOT NULL CHECK(dificuldade IN ('Iniciante','Intermediário','Avançado')));
CREATE TABLE IF NOT EXISTS equipamentos (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, quantidade INTEGER NOT NULL CHECK(quantidade>=0), disponibilidade TEXT NOT NULL CHECK(disponibilidade IN ('Disponível','Indisponível','Manutenção')));
