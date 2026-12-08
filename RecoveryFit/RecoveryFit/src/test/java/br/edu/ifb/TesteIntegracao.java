package br.edu.ifb;

import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;
import br.edu.ifb.conexao.Conexao;
import java.nio.file.*;

public class TesteIntegracao {

    private static void verificar(boolean ok, String msg) {
        if (!ok) {
            throw new AssertionError(msg);
        }
        System.out.println("APROVADO: " + msg);
    }

    public static void main(String[] args) throws Exception {
        Path arquivo = Files.createTempFile("recoveryfit-teste-", ".db");
        System.setProperty("recoveryfit.db", arquivo.toAbsolutePath().toString());
        try {
            Conexao.inicializar();
            PacienteDAO pd = new PacienteDAO();
            FisioterapeutaDAO fd = new FisioterapeutaDAO();
            SessaoDAO sd = new SessaoDAO();
            ExercicioDAO ed = new ExercicioDAO();
            EquipamentoDAO eq = new EquipamentoDAO();
            verificar(pd.lerBanco().isEmpty(), "Banco vazio");
            Paciente p = new Paciente(0, "Paciente teste", 25, "Histórico", "Plano", "Inicial");
            pd.inserirBanco(p);
            p = pd.lerBanco().get(0);
            p.setProgresso("Atualizado");
            pd.atualizarBanco(p);
            verificar(pd.lerBanco().get(0).getProgresso().equals("Atualizado"), "Cadastro e atualização de paciente");
            Fisioterapeuta f = new Fisioterapeuta(0, "Profissional teste", "TESTE-1", "Esportiva");
            fd.inserirBanco(f);
            f = fd.lerBanco().get(0);
            SessaoFisioterapia s = new SessaoFisioterapia(0, java.time.LocalDate.now().plusDays(1).toString(), "09:00", p, f, "Teste", "Agendada");
            sd.inserirBanco(s);
            verificar(sd.conflito(s), "Conflito de horário");
            s = sd.lerBanco().get(0);
            verificar(!sd.conflito(s), "Ignorar próprio ID");
            boolean bloqueou = false;
            try {
                pd.excluirBanco(p);
            } catch (java.sql.SQLException e) {
                bloqueou = true;
            }
            verificar(bloqueou, "Bloqueio de exclusão vinculada");
            sd.excluirBanco(s);
            verificar(sd.lerBanco().get(0).getStatus().equals("Cancelada"), "Cancelamento preserva histórico");
            Exercicio ex = new Exercicio(0, "Teste", "Descrição", "Grupo", "Iniciante");
            ed.inserirBanco(ex);
            ex = ed.lerBanco().get(0);
            ex.setNome("Editado");
            ed.atualizarBanco(ex);
            verificar(ed.lerBanco().get(0).getNome().equals("Editado"), "Atualização exercício");
            ed.excluirBanco(ex);
            verificar(ed.lerBanco().isEmpty(), "Exclusão exercício");
            Equipamento e = new Equipamento(0, "Rolo", 1, "Disponível");
            eq.inserirBanco(e);
            e = eq.lerBanco().get(0);
            e.setQuantidade(2);
            eq.atualizarBanco(e);
            verificar(eq.lerBanco().get(0).getQuantidade() == 2, "Atualização equipamento");
            eq.excluirBanco(e);
            verificar(eq.lerBanco().isEmpty(), "Exclusão equipamento");
            Conexao.inicializar();
            verificar(pd.lerBanco().size() == 1, "Reinicialização preserva dados");
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }
}
