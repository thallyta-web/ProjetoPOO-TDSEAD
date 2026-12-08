package br.edu.ifb.dao;
import java.sql.*;
import java.util.ArrayList;
import br.edu.ifb.classes.Paciente;
import br.edu.ifb.conexao.Conexao;
public class PacienteDAO {
    public ArrayList<Paciente> lerBanco() throws SQLException {
        ArrayList<Paciente> lista = new ArrayList<>();
        Connection con = Conexao.getConnection();
        PreparedStatement stmt = null; ResultSet rs = null;
        try {
            stmt = con.prepareStatement("SELECT * FROM pacientes ORDER BY nome, id");
            rs = stmt.executeQuery();
            while (rs.next()) {
                Paciente obj = new Paciente();
                obj.setId(rs.getInt("id"));
                obj.setNome(rs.getString("nome"));
                obj.setIdade(rs.getInt("idade"));
                obj.setHistoricoLesoes(rs.getString("historico_lesoes"));
                obj.setPlanoTratamento(rs.getString("plano_tratamento"));
                obj.setProgresso(rs.getString("progresso"));
                lista.add(obj);
            }
        } finally { Conexao.closeConnection(con, stmt, rs); }
        return lista;
    }
    public void inserirBanco(Paciente obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("INSERT INTO pacientes (nome, idade, historico_lesoes, plano_tratamento, progresso) VALUES (?, ?, ?, ?, ?)");
            stmt.setString(1, obj.getNome());
            stmt.setInt(2, obj.getIdade());
            stmt.setString(3, obj.getHistoricoLesoes());
            stmt.setString(4, obj.getPlanoTratamento());
            stmt.setString(5, obj.getProgresso());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void atualizarBanco(Paciente obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("UPDATE pacientes SET nome = ?, idade = ?, historico_lesoes = ?, plano_tratamento = ?, progresso = ? WHERE id = ?");
            stmt.setString(1, obj.getNome());
            stmt.setInt(2, obj.getIdade());
            stmt.setString(3, obj.getHistoricoLesoes());
            stmt.setString(4, obj.getPlanoTratamento());
            stmt.setString(5, obj.getProgresso());
            stmt.setInt(6, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void excluirBanco(Paciente obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("DELETE FROM pacientes WHERE id = ?");
            stmt.setInt(1, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
}
