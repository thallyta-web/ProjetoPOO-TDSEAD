package br.edu.ifb.classes;

import java.util.ArrayList;

public class Paciente {

    private int id;
    private String nome;
    private int idade;
    private String historicoLesoes;
    private String planoTratamento;
    private String progresso;

    public Paciente() {
    }

    public Paciente(int id, String nome, int idade, String historicoLesoes, String planoTratamento, String progresso) {
        this.id = id;
        this.nome = nome;
        this.idade = idade;
        this.historicoLesoes = historicoLesoes;
        this.planoTratamento = planoTratamento;
        this.progresso = progresso;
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

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public String getHistoricoLesoes() {
        return historicoLesoes;
    }

    public void setHistoricoLesoes(String historicoLesoes) {
        this.historicoLesoes = historicoLesoes;
    }

    public String getPlanoTratamento() {
        return planoTratamento;
    }

    public void setPlanoTratamento(String planoTratamento) {
        this.planoTratamento = planoTratamento;
    }

    public String getProgresso() {
        return progresso;
    }

    public void setProgresso(String progresso) {
        this.progresso = progresso;
    }

    @Override
    public String toString() {
        return nome + " (#" + id + ")";
    }
}
