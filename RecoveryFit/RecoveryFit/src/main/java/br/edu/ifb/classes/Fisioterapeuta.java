package br.edu.ifb.classes;

import java.util.ArrayList;

public class Fisioterapeuta {

    private int id;
    private String nome;
    private String registroProfissional;
    private String especialidade;

    public Fisioterapeuta() {
    }

    public Fisioterapeuta(int id, String nome, String registroProfissional, String especialidade) {
        this.id = id;
        this.nome = nome;
        this.registroProfissional = registroProfissional;
        this.especialidade = especialidade;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRegistroProfissional() {
        return registroProfissional;
    }

    public void setRegistroProfissional(String registroProfissional) {
        this.registroProfissional = registroProfissional;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
    private ArrayList<Paciente> pacientes = new ArrayList<>();

    public ArrayList<Paciente> getPacientes() {
        return pacientes;
    }

    public void setPacientes(ArrayList<Paciente> pacientes) {
        this.pacientes = pacientes;
    }

    @Override
    public String toString() {
        return nome + " (#" + id + ")";
    }
}
