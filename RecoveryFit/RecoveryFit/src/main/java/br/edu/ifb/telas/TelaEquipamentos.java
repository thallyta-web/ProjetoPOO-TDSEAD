package br.edu.ifb.telas;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;

public class TelaEquipamentos extends TelaBase {

    private final EquipamentoDAO dao = new EquipamentoDAO();
    private final JTable tabela = tabela("ID", "Nome", "Quantidade", "Disponibilidade");
    private final JTextField nome = new JTextField(25);
    private final JTextField quantidade = new JTextField(25);
    private final JComboBox<String> disponibilidade = new JComboBox<>(new String[]{"Disponível", "Indisponível", "Manutenção"});

    public TelaEquipamentos(TelaPrincipal principal) {
        super(principal, "Equipamentos");
        initComponents();
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Nome", nome);
        campo(form, 1, "Quantidade", quantidade);
        campo(form, 2, "Disponibilidade", disponibilidade);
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
        for (Equipamento obj : dao.lerBanco()) {
            rows.add(new Object[]{obj.getId(), obj.getNome(), obj.getQuantidade(), obj.getDisponibilidade()});
        }
        linhas(tabela, rows);
    }

    private void selecionar() {
        nome.setText(texto(tabela, 1));
        quantidade.setText(texto(tabela, 2));
        disponibilidade.setSelectedItem(texto(tabela, 3));
    }

    private void limpar() {
        tabela.clearSelection();
        nome.setText("");
        quantidade.setText("");
        disponibilidade.setSelectedIndex(0);
    }

    private void gravar(boolean atualizar) {
        try {
            Equipamento obj = new Equipamento();
            if (atualizar) {
                obj.setId(id(tabela));
            }
            obj.setNome(obrigatorio(nome.getText(), "Nome"));
            obj.setQuantidade(numero(quantidade.getText(), "Quantidade", 0, Integer.MAX_VALUE));
            obj.setDisponibilidade((String) disponibilidade.getSelectedItem());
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
            Equipamento obj = new Equipamento();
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
