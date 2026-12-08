package br.edu.ifb.dao;
import java.sql.*;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.conexao.Conexao;
public class SessaoDAO {
    public ArrayList<SessaoFisioterapia> lerBanco() throws SQLException {
        ArrayList<SessaoFisioterapia> lista = new ArrayList<>();
        String sql = "SELECT s.*, p.nome AS pn, f.nome AS fn FROM sessoes s JOIN pacientes p ON p.id=s.paciente_id JOIN fisioterapeutas f ON f.id=s.fisioterapeuta_id ORDER BY s.data,s.hora,s.id";
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null; ResultSet rs = null;
        try {
            stmt = con.prepareStatement(sql); rs = stmt.executeQuery();
            while (rs.next()) {
                Paciente p = new Paciente(); p.setId(rs.getInt("paciente_id")); p.setNome(rs.getString("pn"));
                Fisioterapeuta f = new Fisioterapeuta(); f.setId(rs.getInt("fisioterapeuta_id")); f.setNome(rs.getString("fn"));
                SessaoFisioterapia s = new SessaoFisioterapia();
                s.setId(rs.getInt("id")); s.setPaciente(p); s.setFisioterapeuta(f);
                s.setData(rs.getString("data")); s.setHora(rs.getString("hora")); s.setAnotacoes(rs.getString("anotacoes")); s.setStatus(rs.getString("status")); lista.add(s);
            }
        } finally { Conexao.closeConnection(con,stmt,rs); }
        return lista;
    }
    private void gravar(SessaoFisioterapia s, boolean atualizar) throws SQLException {
        String sql = atualizar ? "UPDATE sessoes SET paciente_id=?,fisioterapeuta_id=?,data=?,hora=?,anotacoes=?,status=? WHERE id=? AND status='Agendada'" : "INSERT INTO sessoes(paciente_id,fisioterapeuta_id,data,hora,anotacoes,status) VALUES(?,?,?,?,?,?)";
        Connection con = Conexao.getConnection(); PreparedStatement stmt = null;
        try {
            stmt = con.prepareStatement(sql);
            stmt.setInt(1,s.getPaciente().getId()); stmt.setInt(2,s.getFisioterapeuta().getId());
            stmt.setString(3,s.getData()); stmt.setString(4,s.getHora()); stmt.setString(5,s.getAnotacoes()); stmt.setString(6,s.getStatus());
            if (atualizar) stmt.setInt(7,s.getId());
            if (stmt.executeUpdate()!=1) throw new SQLException("Sessão não localizada ou já encerrada.");
        } finally { Conexao.closeConnection(con,stmt); }
    }
    public void inserirBanco(SessaoFisioterapia s) throws SQLException { gravar(s,false); }
    public void atualizarBanco(SessaoFisioterapia s) throws SQLException { gravar(s,true); }
    public void excluirBanco(SessaoFisioterapia s) throws SQLException { s.setStatus("Cancelada"); atualizarBanco(s); }
    public boolean conflito(SessaoFisioterapia s) throws SQLException {
        try (Connection con=Conexao.getConnection(); PreparedStatement st=con.prepareStatement("SELECT id FROM sessoes WHERE id<>? AND data=? AND hora=? AND status<>'Cancelada' AND (paciente_id=? OR fisioterapeuta_id=?)")) {
            st.setInt(1,s.getId()); st.setString(2,s.getData()); st.setString(3,s.getHora()); st.setInt(4,s.getPaciente().getId()); st.setInt(5,s.getFisioterapeuta().getId());
            try(ResultSet rs=st.executeQuery()) { return rs.next(); }
        }
    }
}
