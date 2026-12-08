package br.edu.ifb.telas;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;

public class TelaPacientes extends TelaBase {

    private final PacienteDAO dao = new PacienteDAO();
    private final JTable tabela = tabela("ID", "Nome", "Idade", "Histórico de lesões", "Plano de tratamento", "Progresso");
    private final JTextField nome = new JTextField(25);
    private final JTextField idade = new JTextField(25);
    private final JTextArea historicoLesoes = new JTextArea(2, 30);
    private final JTextArea planoTratamento = new JTextArea(2, 30);
    private final JTextArea progresso = new JTextArea(2, 30);

    public TelaPacientes(TelaPrincipal principal) {
        super(principal, "Pacientes");
        initComponents();
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Nome", nome);
        campo(form, 1, "Idade", idade);
        campo(form, 2, "Histórico de lesões", new JScrollPane(historicoLesoes));
        campo(form, 3, "Plano de tratamento", new JScrollPane(planoTratamento));
        campo(form, 4, "Progresso", new JScrollPane(progresso));
        layout(form, tabela);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                selecionar();
            }
        });
        botao("Salvar", () -> gravar(false));
        botao("Atualizar", () -> gravar(true));
        botao("Excluir", this::excluir);
        botao("Limpar", this::limpar);
        botao("Voltar", this::voltar);
    }

    public void preencheTabela() {
        try {
            carregar();
        } catch (SQLException e) {
            erro(e);
        }
    }

    private void carregar() throws SQLException {
        ArrayList<Object[]> rows = new ArrayList<>();
        for (Paciente obj : dao.lerBanco()) {
            rows.add(new Object[]{obj.getId(), obj.getNome(), obj.getIdade(), obj.getHistoricoLesoes(), obj.getPlanoTratamento(), obj.getProgresso()});
        }
        linhas(tabela, rows);
    }

    private void selecionar() {
        nome.setText(texto(tabela, 1));
        idade.setText(texto(tabela, 2));
        historicoLesoes.setText(texto(tabela, 3));
        planoTratamento.setText(texto(tabela, 4));
        progresso.setText(texto(tabela, 5));
    }

    private void limpar() {
        tabela.clearSelection();
        nome.setText("");
        idade.setText("");
        historicoLesoes.setText("");
        planoTratamento.setText("");
        progresso.setText("");
    }

    private void gravar(boolean atualizar) {
        try {
            Paciente obj = new Paciente();
            if (atualizar) {
                obj.setId(id(tabela));
            }
            obj.setNome(obrigatorio(nome.getText(), "Nome"));
            obj.setIdade(numero(idade.getText(), "Idade", 0, 120));
            obj.setHistoricoLesoes(historicoLesoes.getText().trim());
            obj.setPlanoTratamento(planoTratamento.getText().trim());
            obj.setProgresso(progresso.getText().trim());
            if (atualizar) {
                dao.atualizarBanco(obj);
            } else {
                dao.inserirBanco(obj);
            }
        } catch (SQLException | IllegalArgumentException e) {
            erro(e);
            return;
        }
        limpar();
        try {
            carregar();
            aviso("Registro salvo com sucesso!");
        } catch (SQLException e) {
            aviso("Registro salvo no banco, mas a tabela não pôde ser atualizada: " + e.getMessage());
        }
    }

    private void excluir() {
        try {
            Paciente obj = new Paciente();
            obj.setId(id(tabela));
            if (!confirmar("Confirma a exclusão deste registro?")) {
                return;
            }
            dao.excluirBanco(obj);
        } catch (SQLException | IllegalArgumentException e) {
            erro(e);
            return;
        }
        limpar();
        try {
            carregar();
            aviso("Registro excluído.");
        } catch (SQLException e) {
            aviso("Registro excluído no banco, mas a tabela não pôde ser atualizada.");
        }
    }
}
