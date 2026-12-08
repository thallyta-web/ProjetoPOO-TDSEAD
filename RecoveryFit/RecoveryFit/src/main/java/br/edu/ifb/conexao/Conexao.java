package br.edu.ifb.conexao;

import java.sql.*;

public class Conexao {

    private static final String URL = "jdbc:sqlite:" + System.getProperty("recoveryfit.db", "recoveryfit.db");

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");
            return con;
        } catch (SQLException e) {
            con.close();
            throw e;
        }
    }

    public static void closeConnection(Connection con) throws SQLException {
        if (con != null) {
            con.close();
        }
    }

    public static void closeConnection(Connection con, PreparedStatement stmt) throws SQLException {
        try {
            if (stmt != null) {
                stmt.close();
            }
        } finally {
            closeConnection(con);
        }
    }

    public static void closeConnection(Connection con, PreparedStatement stmt, ResultSet rs) throws SQLException {
        try {
            if (rs != null) {
                rs.close();
            }
        } finally {
            closeConnection(con, stmt);
        }
    }

    public static void inicializar() throws SQLException {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS pacientes (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL CHECK(length(trim(nome))>0), idade INTEGER NOT NULL CHECK(idade BETWEEN 0 AND 120), historico_lesoes TEXT, plano_tratamento TEXT, progresso TEXT);");
            st.execute("CREATE TABLE IF NOT EXISTS fisioterapeutas (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, registro_profissional TEXT NOT NULL UNIQUE COLLATE NOCASE, especialidade TEXT NOT NULL);");
            st.execute("CREATE TABLE IF NOT EXISTS sessoes (id INTEGER PRIMARY KEY AUTOINCREMENT, paciente_id INTEGER NOT NULL REFERENCES pacientes(id) ON DELETE RESTRICT, fisioterapeuta_id INTEGER NOT NULL REFERENCES fisioterapeutas(id) ON DELETE RESTRICT, data TEXT NOT NULL, hora TEXT NOT NULL, anotacoes TEXT, status TEXT NOT NULL CHECK(status IN ('Agendada','Realizada','Cancelada')));");
            st.execute("CREATE UNIQUE INDEX IF NOT EXISTS conflito_paciente ON sessoes(paciente_id,data,hora) WHERE status <> 'Cancelada';");
            st.execute("CREATE UNIQUE INDEX IF NOT EXISTS conflito_fisio ON sessoes(fisioterapeuta_id,data,hora) WHERE status <> 'Cancelada';");
            st.execute("CREATE TABLE IF NOT EXISTS exercicios (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, descricao TEXT NOT NULL, grupo_muscular TEXT NOT NULL, dificuldade TEXT NOT NULL CHECK(dificuldade IN ('Iniciante','Intermediário','Avançado')));");
            st.execute("CREATE TABLE IF NOT EXISTS equipamentos (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, quantidade INTEGER NOT NULL CHECK(quantidade>=0), disponibilidade TEXT NOT NULL CHECK(disponibilidade IN ('Disponível','Indisponível','Manutenção')));");
        }
    }
}
