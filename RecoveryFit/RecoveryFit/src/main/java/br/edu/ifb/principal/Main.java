package br.edu.ifb.principal;
import javax.swing.*;
import br.edu.ifb.conexao.Conexao;
import br.edu.ifb.telas.TelaPrincipal;
public class Main {
    public static void main(String[] args){ SwingUtilities.invokeLater(()->{ try{ UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); Conexao.inicializar(); new TelaPrincipal().setVisible(true); }catch(Exception e){ JOptionPane.showMessageDialog(null,"Falha ao iniciar RecoveryFit: "+e.getMessage(),"Erro",JOptionPane.ERROR_MESSAGE); } }); }
}
