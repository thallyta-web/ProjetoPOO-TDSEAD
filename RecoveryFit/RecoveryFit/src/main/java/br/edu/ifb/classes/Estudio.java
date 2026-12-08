package br.edu.ifb.classes;

import java.util.ArrayList;
import java.sql.SQLException;
import br.edu.ifb.dao.*;

public class Estudio {

    private String nome = "RecoveryFit";
    private ArrayList<Paciente> pacientes = new ArrayList<>();
    private ArrayList<Fisioterapeuta> fisioterapeutas = new ArrayList<>();
    private ArrayList<SessaoFisioterapia> agenda = new ArrayList<>();
    private ArrayList<Exercicio> exercicios = new ArrayList<>();
    private ArrayList<Equipamento> equipamentos = new ArrayList<>();

    public void atualizar() throws SQLException {
        pacientes = new PacienteDAO().lerBanco();
        fisioterapeutas = new FisioterapeutaDAO().lerBanco();
        agenda = new SessaoDAO().lerBanco();
        exercicios = new ExercicioDAO().lerBanco();
        equipamentos = new EquipamentoDAO().lerBanco();
        for (Fisioterapeuta f : fisioterapeutas) {
            for (Paciente p : pacientes) {
                for (SessaoFisioterapia s : agenda) {
                    if (s.getPaciente().getId() == p.getId() && s.getFisioterapeuta().getId() == f.getId() && s.getStatus().equals("Realizada")) {
                        f.getPacientes().add(p);
                        break;
                    }
                }
            }
        }
    }

    public String getNome() {
        return nome;
    }

    public ArrayList<Paciente> getPacientes() {
        return pacientes;
    }

    public ArrayList<Fisioterapeuta> getFisioterapeutas() {
        return fisioterapeutas;
    }

    public ArrayList<SessaoFisioterapia> getAgenda() {
        return agenda;
    }

    public ArrayList<Exercicio> getExercicios() {
        return exercicios;
    }

    public ArrayList<Equipamento> getEquipamentos() {
        return equipamentos;
    }
}
