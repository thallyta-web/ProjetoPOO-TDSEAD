package br.edu.ifb.telas;

import javax.swing.*;
import java.sql.SQLException;
import java.time.*;
import java.time.format.*;
import java.util.ArrayList;
import br.edu.ifb.classes.*;
import br.edu.ifb.dao.*;

public class TelaAgendamentos extends TelaBase {

    private final SessaoDAO dao = new SessaoDAO();
    private final JComboBox<Paciente> paciente = new JComboBox<>();
    private final JComboBox<Fisioterapeuta> fisio = new JComboBox<>();
    private final JTextField data = new JTextField(12), hora = new JTextField(8);
    private final JTextArea anotacoes = new JTextArea(2, 30);
    private final JLabel status = new JLabel("Agendada");
    private final JTable tabela = tabela("ID", "Paciente", "Fisioterapeuta", "Data", "Hora", "Status", "Anotações");
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private ArrayList<SessaoFisioterapia> sessoes = new ArrayList<>();

    public TelaAgendamentos(TelaPrincipal p) {
        super(p, "Agendamentos");
        initComponents();
        preencheTabela();
    }

    private void initComponents() {
        JPanel form = formulario();
        campo(form, 0, "Paciente", paciente);
        campo(form, 1, "Fisioterapeuta", fisio);
        campo(form, 2, "Data (dd/mm/aaaa)", data);
        campo(form, 3, "Hora (HH:mm)", hora);
        campo(form, 4, "Anotações", new JScrollPane(anotacoes));
        campo(form, 5, "Status", status);
        layout(form, tabela);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                selecionar();
            }
        });
        botao("Agendar", () -> gravar(false));
        botao("Atualizar", () -> gravar(true));
        botao("Finalizar sessão", () -> encerrar("Realizada"));
        botao("Cancelar sessão", () -> encerrar("Cancelada"));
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
        ArrayList<Paciente> ps = new PacienteDAO().lerBanco();
        ArrayList<Fisioterapeuta> fs = new FisioterapeutaDAO().lerBanco();
        sessoes = dao.lerBanco();
        paciente.removeAllItems();
        for (Paciente p : ps) {
            paciente.addItem(p);
        }
        fisio.removeAllItems();
        for (Fisioterapeuta f : fs) {
            fisio.addItem(f);
        }
        ArrayList<Object[]> rows = new ArrayList<>();
        for (SessaoFisioterapia s : sessoes) {
            rows.add(new Object[]{s.getId(), s.getPaciente().getNome(), s.getFisioterapeuta().getNome(), LocalDate.parse(s.getData()).format(formato), s.getHora(), s.getStatus(), s.getAnotacoes()});
        }
        linhas(tabela, rows);
    }

    private SessaoFisioterapia selecionada() {
        int codigo = id(tabela);
        for (SessaoFisioterapia s : sessoes) {
            if (s.getId() == codigo) {
                return s;
            }
        }
        throw new IllegalArgumentException("Sessão não localizada.");
    }

    private void selecionar() {
        SessaoFisioterapia s = selecionada();
        for (int i = 0; i < paciente.getItemCount(); i++) {
            if (paciente.getItemAt(i).getId() == s.getPaciente().getId()) {
                paciente.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < fisio.getItemCount(); i++) {
            if (fisio.getItemAt(i).getId() == s.getFisioterapeuta().getId()) {
                fisio.setSelectedIndex(i);
            }
        }
        data.setText(LocalDate.parse(s.getData()).format(formato));
        hora.setText(s.getHora());
        anotacoes.setText(s.getAnotacoes());
        status.setText(s.getStatus());
    }

    private void limpar() {
        tabela.clearSelection();
        if (paciente.getItemCount() > 0) {
            paciente.setSelectedIndex(0);
        }
        if (fisio.getItemCount() > 0) {
            fisio.setSelectedIndex(0);
        }
        data.setText("");
        hora.setText("");
        anotacoes.setText("");
        status.setText("Agendada");
    }

    private void gravar(boolean atualizar) {
        try {
            SessaoFisioterapia s = new SessaoFisioterapia();
            if (atualizar) {
                SessaoFisioterapia anterior = selecionada();
                if (!anterior.getStatus().equals("Agendada")) {
                    throw new IllegalArgumentException("Apenas sessões agendadas podem ser alteradas.");
                }
                s.setId(anterior.getId());
            }
            if (paciente.getSelectedItem() == null || fisio.getSelectedItem() == null) {
                throw new IllegalArgumentException("Cadastre paciente e fisioterapeuta antes de agendar.");
            }
            LocalDate d = LocalDate.parse(data.getText().trim(), formato);
            LocalTime h = LocalTime.parse(hora.getText().trim(), DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT));
            if (LocalDateTime.of(d, h).isBefore(LocalDateTime.now())) {
                if (!atualizar) {
                    throw new IllegalArgumentException("Agendamento não pode estar no passado.");
                }
                SessaoFisioterapia anterior = selecionada();
                if (!anterior.getData().equals(d.toString()) || !anterior.getHora().equals(h.toString())) {
                    throw new IllegalArgumentException("Não reagende para o passado.");
                }
            }
            s.setPaciente((Paciente) paciente.getSelectedItem());
            s.setFisioterapeuta((Fisioterapeuta) fisio.getSelectedItem());
            s.setData(d.toString());
            s.setHora(h.format(DateTimeFormatter.ofPattern("HH:mm")));
            s.setAnotacoes(anotacoes.getText());
            s.setStatus("Agendada");
            if (dao.conflito(s)) {
                throw new IllegalArgumentException("Paciente ou fisioterapeuta já tem sessão neste horário.");
            }
            if (atualizar) {
                dao.atualizarBanco(s);
            } else {
                dao.inserirBanco(s);
            }
        } catch (DateTimeParseException e) {
            aviso("Informe data e hora válidas: dd/MM/aaaa e HH:mm.");
            return;
        } catch (SQLException | IllegalArgumentException e) {
            erro(e);
            return;
        }
        depois("Sessão salva.");
    }

    private void encerrar(String novo) {
        try {
            SessaoFisioterapia s = selecionada();
            if (!s.getStatus().equals("Agendada")) {
                throw new IllegalArgumentException("Sessão já encerrada.");
            }
            if (novo.equals("Realizada") && LocalDateTime.parse(s.getData() + "T" + s.getHora()).isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Não finalize uma sessão futura.");
            }
            if (!confirmar("Alterar status para " + novo + "?")) {
                return;
            }
            s.setAnotacoes(anotacoes.getText());
            s.setStatus(novo);
            dao.atualizarBanco(s);
        } catch (SQLException | IllegalArgumentException e) {
            erro(e);
            return;
        }
        depois("Status atualizado.");
    }

    private void depois(String msg) {
        limpar();
        try {
            carregar();
            aviso(msg);
        } catch (SQLException e) {
            aviso(msg + " A tabela não pôde ser atualizada.");
        }
    }
}
