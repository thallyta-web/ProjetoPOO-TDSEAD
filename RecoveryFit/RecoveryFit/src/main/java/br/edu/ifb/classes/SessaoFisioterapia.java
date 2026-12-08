package br.edu.ifb.classes;

import java.util.ArrayList;

public class SessaoFisioterapia {

    private int id;
    private String data;
    private String hora;
    private Paciente paciente;
    private Fisioterapeuta fisioterapeuta;
    private String anotacoes;
    private String status;

    public SessaoFisioterapia() {
    }

    public SessaoFisioterapia(int id, String data, String hora, Paciente paciente, Fisioterapeuta fisioterapeuta, String anotacoes, String status) {
        this.id = id;
        this.data = data;
        this.hora = hora;
        this.paciente = paciente;
        this.fisioterapeuta = fisioterapeuta;
        this.anotacoes = anotacoes;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Fisioterapeuta getFisioterapeuta() {
        return fisioterapeuta;
    }

    public void setFisioterapeuta(Fisioterapeuta fisioterapeuta) {
        this.fisioterapeuta = fisioterapeuta;
    }

    public String getAnotacoes() {
        return anotacoes;
    }

    public void setAnotacoes(String anotacoes) {
        this.anotacoes = anotacoes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
