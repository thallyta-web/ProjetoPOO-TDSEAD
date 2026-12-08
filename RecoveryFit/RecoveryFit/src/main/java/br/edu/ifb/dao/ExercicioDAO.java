package br.edu.ifb.dao;
import java.sql.*;
import java.util.ArrayList;
import br.edu.ifb.classes.Exercicio;
import br.edu.ifb.conexao.Conexao;
public class ExercicioDAO {
    public ArrayList<Exercicio> lerBanco() throws SQLException {
        ArrayList<Exercicio> lista = new ArrayList<>();
        Connection con = Conexao.getConnection();
        PreparedStatement stmt = null; ResultSet rs = null;
        try {
            stmt = con.prepareStatement("SELECT * FROM exercicios ORDER BY nome, id");
            rs = stmt.executeQuery();
            while (rs.next()) {
                Exercicio obj = new Exercicio();
                obj.setId(rs.getInt("id"));
                obj.setNome(rs.getString("nome"));
                obj.setDescricao(rs.getString("descricao"));
                obj.setGrupoMuscular(rs.getString("grupo_muscular"));
                obj.setDificuldade(rs.getString("dificuldade"));
                lista.add(obj);
            }
        } finally { Conexao.closeConnection(con, stmt, rs); }
        return lista;
    }
    public void inserirBanco(Exercicio obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("INSERT INTO exercicios (nome, descricao, grupo_muscular, dificuldade) VALUES (?, ?, ?, ?)");
            stmt.setString(1, obj.getNome());
            stmt.setString(2, obj.getDescricao());
            stmt.setString(3, obj.getGrupoMuscular());
            stmt.setString(4, obj.getDificuldade());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void atualizarBanco(Exercicio obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("UPDATE exercicios SET nome = ?, descricao = ?, grupo_muscular = ?, dificuldade = ? WHERE id = ?");
            stmt.setString(1, obj.getNome());
            stmt.setString(2, obj.getDescricao());
            stmt.setString(3, obj.getGrupoMuscular());
            stmt.setString(4, obj.getDificuldade());
            stmt.setInt(5, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void excluirBanco(Exercicio obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("DELETE FROM exercicios WHERE id = ?");
            stmt.setInt(1, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
}
