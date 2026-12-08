package br.edu.ifb.classes;

import java.util.ArrayList;

public class Equipamento {

    private int id;
    private String nome;
    private int quantidade;
    private String disponibilidade;

    public Equipamento() {
    }

    public Equipamento(int id, String nome, int quantidade, String disponibilidade) {
        this.id = id;
        this.nome = nome;
        this.quantidade = quantidade;
        this.disponibilidade = disponibilidade;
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

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getDisponibilidade() {
        return disponibilidade;
    }

    public void setDisponibilidade(String disponibilidade) {
        this.disponibilidade = disponibilidade;
    }
}
