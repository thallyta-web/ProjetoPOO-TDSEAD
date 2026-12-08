package br.edu.ifb.telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.*;
import java.time.format.*;
import java.util.*;
import br.edu.ifb.classes.*;

public class TelaRelatorios extends TelaBase {

    private final JComboBox<String> tipo = new JComboBox<>(new String[]{"Sessões realizadas", "Evolução dos pacientes", "Desempenho dos fisioterapeutas"});
    private final JComboBox<Object> paciente = new JComboBox<>(), fisio = new JComboBox<>();
    private final JTextField inicio = new JTextField(10), fim = new JTextField(10);
    private final JTextArea detalhes = new JTextArea(8, 40);
    private final JTable tabela = tabela("Resultado");
    private final JLabel total = new JLabel(" ");
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public TelaRelatorios(TelaPrincipal p) {
        super(p, "Relatórios");
        initComponents();
        try {
            Estudio e = new Estudio();
            e.atualizar();
            paciente.addItem("Todos");
            for (Paciente x : e.getPacientes()) {
                paciente.addItem(x);
            }
            fisio.addItem("Todos");
            for (Fisioterapeuta x : e.getFisioterapeutas()) {
                fisio.addItem(x);
            }
        } catch (SQLException e) {
            erro(e);
        }
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Relatório", tipo);
        campo(form, 1, "Paciente", paciente);
        campo(form, 2, "Fisioterapeuta", fisio);
        campo(form, 3, "Início (opcional, dd/mm/aaaa)", inicio);
        campo(form, 4, "Fim (opcional, dd/mm/aaaa)", fim);
        campo(form, 5, "Resumo", total);
        corpo.add(form, BorderLayout.NORTH);
        detalhes.setEditable(false);
        detalhes.setLineWrap(true);
        detalhes.setWrapStyleWord(true);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabela), new JScrollPane(detalhes));
        split.setResizeWeight(.55);
        corpo.add(split, BorderLayout.CENTER);
        botao("Gerar relatório", this::preencheTabela);
        botao("Voltar", this::voltar);
    }

    public void preencheTabela() {
        try {
            LocalDate a = inicio.getText().isBlank() ? null : LocalDate.parse(inicio.getText().trim(), fmt), b = fim.getText().isBlank() ? null : LocalDate.parse(fim.getText().trim(), fmt);
            if (a != null && b != null && a.isAfter(b)) {
                throw new IllegalArgumentException("Período inicial maior que o final.");
            }
            Object psel = paciente.getSelectedItem(), fsel = fisio.getSelectedItem();
            int pid = psel instanceof Paciente ? ((Paciente) psel).getId() : 0, fid = fsel instanceof Fisioterapeuta ? ((Fisioterapeuta) fsel).getId() : 0;
            Estudio est = new Estudio();
            est.atualizar();
            ArrayList<SessaoFisioterapia> ss = new ArrayList<>();
            for (SessaoFisioterapia s : est.getAgenda()) {
                LocalDate d = LocalDate.parse(s.getData());
                if ((a == null || !d.isBefore(a)) && (b == null || !d.isAfter(b)) && (pid == 0 || pid == s.getPaciente().getId()) && (fid == 0 || fid == s.getFisioterapeuta().getId())) {
                    ss.add(s);
                }
            }
            ArrayList<Object[]> rows = new ArrayList<>();
            String[] cols;
            StringBuilder texto = new StringBuilder();
            if (tipo.getSelectedIndex() == 0) {
                cols = new String[]{"Paciente", "Fisioterapeuta", "Data", "Hora", "Anotações"};
                for (SessaoFisioterapia s : ss) {
                    if (s.getStatus().equals("Realizada")) {
                        rows.add(new Object[]{s.getPaciente().getNome(), s.getFisioterapeuta().getNome(), LocalDate.parse(s.getData()).format(fmt), s.getHora(), s.getAnotacoes()});
                    }
                }
                total.setText("Sessões realizadas: " + rows.size());
            } else if (tipo.getSelectedIndex() == 1) {
                cols = new String[]{"Paciente", "Histórico de lesões", "Plano de tratamento", "Progresso", "Realizadas"};
                for (Paciente p : est.getPacientes()) {
                    if (pid != 0 && p.getId() != pid) {
                        continue;
                    }
                    int n = 0;
                    boolean vinculo = false;
                    StringBuilder notas = new StringBuilder();
                    for (SessaoFisioterapia s : ss) {
                        if (s.getPaciente().getId() == p.getId()) {
                            vinculo = true;
                            if (s.getStatus().equals("Realizada")) {
                                n++;
                            }
                            notas.append(LocalDate.parse(s.getData()).format(fmt)).append(" | ").append(s.getStatus()).append(" | ").append(s.getAnotacoes()).append("\n");
                        }
                    }
                    if ((fid != 0 || a != null || b != null) && !vinculo) {
                        continue;
                    }
                    rows.add(new Object[]{p.getNome(), p.getHistoricoLesoes(), p.getPlanoTratamento(), p.getProgresso(), n});
                    texto.append(p.getNome()).append("\n").append(notas).append("\n");
                }
                total.setText("Pacientes: " + rows.size());
            } else {
                cols = new String[]{"Fisioterapeuta", "Agendadas", "Realizadas", "Canceladas", "Pacientes atendidos"};
                for (Fisioterapeuta f : est.getFisioterapeutas()) {
                    if (fid != 0 && fid != f.getId()) {
                        continue;
                    }
                    int ag = 0, re = 0, ca = 0;
                    HashSet<Integer> atendidos = new HashSet<>();
                    for (SessaoFisioterapia s : ss) {
                        if (s.getFisioterapeuta().getId() == f.getId()) {
                            switch (s.getStatus()) {
                                case "Agendada":
                                    ag++;
                                    break;
                                case "Realizada":
                                    re++;
                                    atendidos.add(s.getPaciente().getId());
                                    break;
                                case "Cancelada":
                                    ca++;
                                    break;
                            }
                        }
                    }
                    rows.add(new Object[]{f.getNome(), ag, re, ca, atendidos.size()});
                }
                total.setText("Profissionais: " + rows.size());
                texto.append("Indicadores operacionais; não medem qualidade clínica.");
            }
            DefaultTableModel m = (DefaultTableModel) tabela.getModel();
            m.setDataVector(new Object[0][], cols);
            linhas(tabela, rows);
            detalhes.setText(texto.toString());
        } catch (DateTimeParseException e) {
            aviso("Informe datas válidas (dd/MM/aaaa).");
        } catch (SQLException | IllegalArgumentException e) {
            erro(e);
        }
    }
}
