package br.edu.ifb.dao;
import java.sql.*;
import java.util.ArrayList;
import br.edu.ifb.classes.Equipamento;
import br.edu.ifb.conexao.Conexao;
public class EquipamentoDAO {
    public ArrayList<Equipamento> lerBanco() throws SQLException {
        ArrayList<Equipamento> lista = new ArrayList<>();
        Connection con = Conexao.getConnection();
        PreparedStatement stmt = null; ResultSet rs = null;
        try {
            stmt = con.prepareStatement("SELECT * FROM equipamentos ORDER BY nome, id");
            rs = stmt.executeQuery();
            while (rs.next()) {
                Equipamento obj = new Equipamento();
                obj.setId(rs.getInt("id"));
                obj.setNome(rs.getString("nome"));
                obj.setQuantidade(rs.getInt("quantidade"));
                obj.setDisponibilidade(rs.getString("disponibilidade"));
                lista.add(obj);
            }
        } finally { Conexao.closeConnection(con, stmt, rs); }
        return lista;
    }
    public void inserirBanco(Equipamento obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("INSERT INTO equipamentos (nome, quantidade, disponibilidade) VALUES (?, ?, ?)");
            stmt.setString(1, obj.getNome());
            stmt.setInt(2, obj.getQuantidade());
            stmt.setString(3, obj.getDisponibilidade());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void atualizarBanco(Equipamento obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("UPDATE equipamentos SET nome = ?, quantidade = ?, disponibilidade = ? WHERE id = ?");
            stmt.setString(1, obj.getNome());
            stmt.setInt(2, obj.getQuantidade());
            stmt.setString(3, obj.getDisponibilidade());
            stmt.setInt(4, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void excluirBanco(Equipamento obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("DELETE FROM equipamentos WHERE id = ?");
            stmt.setInt(1, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
}
