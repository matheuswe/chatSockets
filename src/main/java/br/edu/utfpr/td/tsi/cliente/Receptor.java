package br.edu.utfpr.td.tsi.cliente;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.logging.Logger;

import br.edu.utfpr.td.tsi.Mensagem;

public class Receptor implements Runnable {
    private static Logger logger = Logger.getLogger(Receptor.class.getSimpleName());

    private ObjectInputStream entrada;

    private volatile boolean ativo;

    public Receptor(ObjectInputStream entrada) {
        this.entrada = entrada;
        this.ativo = true;
    }

    public void parar() {
        ativo = false;
    }

    @Override
    public void run() {
        logger.fine("Receptor iniciado na thread " + Thread.currentThread().getName());

        try {
            while (ativo) {
                Mensagem mensagem = (Mensagem) entrada.readObject();
                logger.info(mensagem.toString());
            }
        } catch (IOException e) {
            if (ativo) {
                logger.severe("Conexao com o servidor perdida: " + e.getMessage());
            } else {
                logger.fine("Receptor encerrado");
            }
        } catch (ClassNotFoundException e) {
            logger.severe("Objeto recebido nao e uma Mensagem: " + e.getMessage());
        }
    }

}