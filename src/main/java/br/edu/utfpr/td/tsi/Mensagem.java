package br.edu.utfpr.td.tsi;

import java.io.Serializable;

public final class Mensagem implements Serializable {
    private static final long serialVersionUID = 1L;

    public final Comando comando;
    public final String apelido;
    public final String texto;

    public Mensagem(Comando comando, String apelido, String texto) {
        this.comando = comando;
        this.apelido = apelido;
        this.texto = texto;
    }

    public String toString() {
        return "(" + apelido + ") - " + texto;
    }

}