package br.edu.ifb.telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public abstract class TelaBase extends JFrame {

    protected final TelaPrincipal principal;
    protected final JPanel corpo = new JPanel(new BorderLayout(12, 12));
    protected final JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    protected final Color verde = new Color(4, 120, 87), grafite = new Color(31, 41, 55);

    protected TelaBase(TelaPrincipal principal, String titulo) {
        super("RecoveryFit | " + titulo);
        this.principal = principal;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1080, 720);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBackground(new Color(243, 244, 246));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel cab = new JLabel("RECOVERYFIT  /  " + titulo);
        cab.setFont(new Font("SansSerif", Font.BOLD, 23));
        cab.setForeground(grafite);
        raiz.add(cab, BorderLayout.NORTH);
        raiz.add(corpo, BorderLayout.CENTER);
        raiz.add(acoes, BorderLayout.SOUTH);
        setContentPane(raiz);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                voltar();
            }
        });
    }

    protected void voltar() {
        if (principal != null) {
            principal.atualizarIndicadores();
            principal.setVisible(true);
        }
        dispose();
    }

    protected JButton botao(String texto, Runnable evento) {
        JButton b = new JButton(texto);
        b.setBackground(verde);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.addActionListener(e -> evento.run());
        acoes.add(b);
        return b;
    }

    protected JTable tabela(String... colunas) {
        JTable t = new JTable(new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        });
        t.setRowHeight(27);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        return t;
    }

    protected JPanel formulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados do registro"));
        return p;
    }

    protected void campo(JPanel p, int linha, String nome, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = linha;
        g.gridx = 0;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(4, 8, 4, 8);
        p.add(new JLabel(nome), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(c, g);
    }

    protected void layout(JPanel form, JTable tab) {
        JScrollPane f = new JScrollPane(form);
        f.setPreferredSize(new Dimension(420, 260));
        corpo.add(f, BorderLayout.NORTH);
        corpo.add(new JScrollPane(tab), BorderLayout.CENTER);
    }

    protected int id(JTable t) {
        int row = t.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Selecione um registro na tabela.");
        }
        return ((Number) t.getValueAt(row, 0)).intValue();
    }

    protected String texto(JTable t, int col) {
        Object v = t.getValueAt(t.getSelectedRow(), col);
        return v == null ? "" : v.toString();
    }

    protected void erro(Exception e) {
        String msg = e.getMessage();
        if (e instanceof SQLException && msg != null) {
            if (msg.contains("FOREIGN KEY")) {
                msg = "Registro possui vínculos ou referência inválida.";
            } else if (msg.contains("UNIQUE")) {
                msg = "Registro duplicado ou horário em conflito.";
            }
        }
        JOptionPane.showMessageDialog(this, msg == null ? e.toString() : msg, "RecoveryFit", JOptionPane.ERROR_MESSAGE);
    }

    protected void aviso(String s) {
        JOptionPane.showMessageDialog(this, s);
    }

    protected boolean confirmar(String s) {
        return JOptionPane.showConfirmDialog(this, s, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected String obrigatorio(String s, String nome) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Preencha: " + nome);
        }
        return s.trim();
    }

    protected int numero(String s, String nome, int min, int max) {
        try {
            int n = Integer.parseInt(s.trim());
            if (n < min || n > max) {
                throw new NumberFormatException();
            }
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nome + ": informe um inteiro entre " + min + " e " + max + ".");
        }
    }

    protected void linhas(JTable t, java.util.List<Object[]> rows) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Object[] row : rows) {
            m.addRow(row);
        }
    }
}
