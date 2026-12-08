package br.edu.ifb.telas;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;

public class TelaExercicios extends TelaBase {

    private final ExercicioDAO dao = new ExercicioDAO();
    private final JTable tabela = tabela("ID", "Nome", "Descrição", "Grupo muscular alvo", "Dificuldade");
    private final JTextField nome = new JTextField(25);
    private final JTextArea descricao = new JTextArea(2, 30);
    private final JTextField grupoMuscular = new JTextField(25);
    private final JComboBox<String> dificuldade = new JComboBox<>(new String[]{"Iniciante", "Intermediário", "Avançado"});

    public TelaExercicios(TelaPrincipal principal) {
        super(principal, "Exercícios");
        initComponents();
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Nome", nome);
        campo(form, 1, "Descrição", new JScrollPane(descricao));
        campo(form, 2, "Grupo muscular alvo", grupoMuscular);
        campo(form, 3, "Dificuldade", dificuldade);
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
        for (Exercicio obj : dao.lerBanco()) {
            rows.add(new Object[]{obj.getId(), obj.getNome(), obj.getDescricao(), obj.getGrupoMuscular(), obj.getDificuldade()});
        }
        linhas(tabela, rows);
    }

    private void selecionar() {
        nome.setText(texto(tabela, 1));
        descricao.setText(texto(tabela, 2));
        grupoMuscular.setText(texto(tabela, 3));
        dificuldade.setSelectedItem(texto(tabela, 4));
    }

    private void limpar() {
        tabela.clearSelection();
        nome.setText("");
        descricao.setText("");
        grupoMuscular.setText("");
        dificuldade.setSelectedIndex(0);
    }

    private void gravar(boolean atualizar) {
        try {
            Exercicio obj = new Exercicio();
            if (atualizar) {
                obj.setId(id(tabela));
            }
            obj.setNome(obrigatorio(nome.getText(), "Nome"));
            obj.setDescricao(obrigatorio(descricao.getText(), "Descrição"));
            obj.setGrupoMuscular(obrigatorio(grupoMuscular.getText(), "Grupo muscular alvo"));
            obj.setDificuldade((String) dificuldade.getSelectedItem());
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
            Exercicio obj = new Exercicio();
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
