package br.edu.ifb.dao;
import java.sql.*;
import java.util.ArrayList;
import br.edu.ifb.classes.Fisioterapeuta;
import br.edu.ifb.conexao.Conexao;
public class FisioterapeutaDAO {
    public ArrayList<Fisioterapeuta> lerBanco() throws SQLException {
        ArrayList<Fisioterapeuta> lista = new ArrayList<>();
        Connection con = Conexao.getConnection();
        PreparedStatement stmt = null; ResultSet rs = null;
        try {
            stmt = con.prepareStatement("SELECT * FROM fisioterapeutas ORDER BY nome, id");
            rs = stmt.executeQuery();
            while (rs.next()) {
                Fisioterapeuta obj = new Fisioterapeuta();
                obj.setId(rs.getInt("id"));
                obj.setNome(rs.getString("nome"));
                obj.setRegistroProfissional(rs.getString("registro_profissional"));
                obj.setEspecialidade(rs.getString("especialidade"));
                lista.add(obj);
            }
        } finally { Conexao.closeConnection(con, stmt, rs); }
        return lista;
    }
    public void inserirBanco(Fisioterapeuta obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("INSERT INTO fisioterapeutas (nome, registro_profissional, especialidade) VALUES (?, ?, ?)");
            stmt.setString(1, obj.getNome());
            stmt.setString(2, obj.getRegistroProfissional());
            stmt.setString(3, obj.getEspecialidade());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void atualizarBanco(Fisioterapeuta obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("UPDATE fisioterapeutas SET nome = ?, registro_profissional = ?, especialidade = ? WHERE id = ?");
            stmt.setString(1, obj.getNome());
            stmt.setString(2, obj.getRegistroProfissional());
            stmt.setString(3, obj.getEspecialidade());
            stmt.setInt(4, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
    public void excluirBanco(Fisioterapeuta obj) throws SQLException {
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement("DELETE FROM fisioterapeutas WHERE id = ?");
            stmt.setInt(1, obj.getId());
            if (stmt.executeUpdate() != 1) throw new SQLException("Registro não localizado.");
        } finally { Conexao.closeConnection(con, stmt); }
    }
}
