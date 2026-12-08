package br.edu.ifb.telas;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;

public class TelaTratamentos extends TelaBase {

    private final JComboBox<Paciente> paciente = new JComboBox<>();
    private final JTextArea historico = new JTextArea(2, 30), plano = new JTextArea(2, 30), progresso = new JTextArea(2, 30);
    private final JTable tabela = tabela("ID", "Data", "Hora", "Fisioterapeuta", "Status", "Anotações");
    private boolean carregando;

    public TelaTratamentos(TelaPrincipal p) {
        super(p, "Tratamentos e evolução");
        initComponents();
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Paciente", paciente);
        campo(form, 1, "Histórico de lesões", new JScrollPane(historico));
        campo(form, 2, "Plano de tratamento", new JScrollPane(plano));
        campo(form, 3, "Progresso", new JScrollPane(progresso));
        layout(form, tabela);
        paciente.addActionListener(e -> {
            if (!carregando) {
                mostrar();
            }
        });
        botao("Salvar tratamento", this::salvar);
        botao("Voltar", this::voltar);
    }

    public void preencheTabela() {
        try {
            ArrayList<Paciente> ps = new PacienteDAO().lerBanco();
            carregando = true;
            paciente.removeAllItems();
            for (Paciente p : ps) {
                paciente.addItem(p);
            }
            carregando = false;
            mostrar();
        } catch (SQLException e) {
            carregando = false;
            erro(e);
        }
    }

    private void mostrar() {
        Paciente p = (Paciente) paciente.getSelectedItem();
        historico.setText(p == null ? "" : p.getHistoricoLesoes());
        plano.setText(p == null ? "" : p.getPlanoTratamento());
        progresso.setText(p == null ? "" : p.getProgresso());
        try {
            ArrayList<Object[]> rows = new ArrayList<>();
            if (p != null) {
                for (SessaoFisioterapia s : new SessaoDAO().lerBanco()) {
                    if (s.getPaciente().getId() == p.getId()) {
                        rows.add(new Object[]{s.getId(), java.time.LocalDate.parse(s.getData()).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")), s.getHora(), s.getFisioterapeuta().getNome(), s.getStatus(), s.getAnotacoes()});
                    }
                }
            }
            linhas(tabela, rows);
        } catch (SQLException e) {
            erro(e);
        }
    }

    private void salvar() {
        Paciente p = (Paciente) paciente.getSelectedItem();
        if (p == null) {
            aviso("Selecione um paciente.");
            return;
        }
        Paciente novo = new Paciente(p.getId(), p.getNome(), p.getIdade(), historico.getText(), plano.getText(), progresso.getText());
        try {
            new PacienteDAO().atualizarBanco(novo);
            p.setHistoricoLesoes(novo.getHistoricoLesoes());
            p.setPlanoTratamento(novo.getPlanoTratamento());
            p.setProgresso(novo.getProgresso());
            aviso("Tratamento atualizado.");
        } catch (SQLException e) {
            erro(e);
        }
    }
}
