package br.edu.ifb.telas;

import javax.swing.*;
import java.awt.*;
import br.edu.ifb.classes.*;
import java.sql.SQLException;

public class TelaPrincipal extends JFrame {

    private final Estudio estudio = new Estudio();
    private final JLabel[] indicadores = new JLabel[4];

    public TelaPrincipal() {
        super("RecoveryFit | Estúdio de fisioterapia esportiva");
        initComponents();
        atualizarIndicadores();
    }

    private void initComponents() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        JPanel raiz = new JPanel(new BorderLayout(16, 16));
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        raiz.setBackground(new Color(243, 244, 246));
        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        JLabel marca = new JLabel("RECOVERYFIT");
        marca.setFont(new Font("SansSerif", Font.BOLD, 38));
        marca.setForeground(new Color(4, 120, 87));
        header.add(marca);
        header.add(new JLabel("Gestão de fisioterapia e recovery | CrossFit"));
        raiz.add(header, BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(16, 16));
        centro.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setOpaque(false);
        String[] nomes = {"Pacientes", "Fisioterapeutas", "Agendadas", "Realizadas"};
        for (int i = 0; i < 4; i++) {
            JPanel card = new JPanel(new GridLayout(2, 1));
            card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
            card.add(new JLabel(nomes[i]));
            indicadores[i] = new JLabel("—");
            indicadores[i].setFont(new Font("SansSerif", Font.BOLD, 30));
            card.add(indicadores[i]);
            cards.add(card);
        }
        centro.add(cards, BorderLayout.NORTH);
        JPanel menu = new JPanel(new GridLayout(2, 4, 12, 12));
        menu.setOpaque(false);
        menu.add(botao("Pacientes", () -> abrir(new TelaPacientes(this))));
        menu.add(botao("Fisioterapeutas", () -> abrir(new TelaFisioterapeutas(this))));
        menu.add(botao("Agendamentos", () -> abrir(new TelaAgendamentos(this))));
        menu.add(botao("Tratamentos", () -> abrir(new TelaTratamentos(this))));
        menu.add(botao("Exercícios", () -> abrir(new TelaExercicios(this))));
        menu.add(botao("Equipamentos", () -> abrir(new TelaEquipamentos(this))));
        menu.add(botao("Relatórios", () -> abrir(new TelaRelatorios(this))));
        menu.add(botao("Sair", () -> dispose()));
        centro.add(menu, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(new JLabel("IFB | Programação Orientada a Objetos | Projeto acadêmico"), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JButton botao(String s, Runnable r) {
        JButton b = new JButton(s);
        b.setFont(new Font("SansSerif", Font.BOLD, 16));
        b.setBackground(new Color(4, 120, 87));
        b.setForeground(Color.WHITE);
        b.addActionListener(e -> r.run());
        return b;
    }

    private void abrir(JFrame f) {
        f.setVisible(true);
        setVisible(false);
    }

    public void atualizarIndicadores() {
        try {
            estudio.atualizar();
            int a = 0, r = 0;
            for (SessaoFisioterapia s : estudio.getAgenda()) {
                if (s.getStatus().equals("Agendada")) {
                    a++;
                }
                if (s.getStatus().equals("Realizada")) {
                    r++;
                }
            }
            int[] n = {estudio.getPacientes().size(), estudio.getFisioterapeutas().size(), a, r};
            for (int i = 0; i < 4; i++) {
                indicadores[i].setText("" + n[i]);
            }
        } catch (SQLException e) {
            for (JLabel l : indicadores) {
                l.setText("?");
            }
            JOptionPane.showMessageDialog(this, "Não foi possível consultar o banco: " + e.getMessage());
        }
    }
}
