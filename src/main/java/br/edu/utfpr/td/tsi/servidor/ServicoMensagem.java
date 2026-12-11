package br.edu.utfpr.td.tsi.servidor;

import java.util.logging.Logger;

import br.edu.utfpr.td.tsi.Mensagem;

public class ServicoMensagem implements Runnable {
    private static Logger logger = Logger.getLogger(ServicoMensagem.class.getSimpleName());

    private final Mensagem mensagem;

    public ServicoMensagem(Mensagem mensagem) {
        this.mensagem = mensagem;
    }

    @Override
    public void run() {
        logger.fine(mensagem.toString());

        Servidor.lock.lock();
        try {
            for (Participante participante : Servidor.participantes) {
                participante.enviar(mensagem);
            }
        } finally {
            Servidor.lock.unlock();
        }
    }

}