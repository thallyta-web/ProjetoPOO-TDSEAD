package br.edu.ifb.telas;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;

public class TelaFisioterapeutas extends TelaBase {

    private final FisioterapeutaDAO dao = new FisioterapeutaDAO();
    private final JTable tabela = tabela("ID", "Nome", "Registro profissional", "Especialidade");
    private final JTextField nome = new JTextField(25);
    private final JTextField registroProfissional = new JTextField(25);
    private final JTextField especialidade = new JTextField(25);

    public TelaFisioterapeutas(TelaPrincipal principal) {
        super(principal, "Fisioterapeutas");
        initComponents();
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Nome", nome);
        campo(form, 1, "Registro profissional", registroProfissional);
        campo(form, 2, "Especialidade", especialidade);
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
        botao("Pacientes atendidos", this::atendidos);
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
        for (Fisioterapeuta obj : dao.lerBanco()) {
            rows.add(new Object[]{obj.getId(), obj.getNome(), obj.getRegistroProfissional(), obj.getEspecialidade()});
        }
        linhas(tabela, rows);
    }

    private void selecionar() {
        nome.setText(texto(tabela, 1));
        registroProfissional.setText(texto(tabela, 2));
        especialidade.setText(texto(tabela, 3));
    }

    private void limpar() {
        tabela.clearSelection();
        nome.setText("");
        registroProfissional.setText("");
        especialidade.setText("");
    }

    private void gravar(boolean atualizar) {
        try {
            Fisioterapeuta obj = new Fisioterapeuta();
            if (atualizar) {
                obj.setId(id(tabela));
            }
            obj.setNome(obrigatorio(nome.getText(), "Nome"));
            obj.setRegistroProfissional(obrigatorio(registroProfissional.getText(), "Registro profissional"));
            obj.setEspecialidade(obrigatorio(especialidade.getText(), "Especialidade"));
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
            Fisioterapeuta obj = new Fisioterapeuta();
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

    private void atendidos() {
        try {
            int codigo = id(tabela);
            Estudio est = new Estudio();
            est.atualizar();
            StringBuilder sb = new StringBuilder();
            for (Fisioterapeuta f : est.getFisioterapeutas()) {
                if (f.getId() == codigo) {
                    for (Paciente p : f.getPacientes()) {
                        sb.append(p).append("\n");
                    }
                }
            }
            aviso(sb.length() == 0 ? "Nenhum paciente atendido." : sb.toString());
        } catch (SQLException | IllegalArgumentException e) {
            erro(e);
        }
    }
}
