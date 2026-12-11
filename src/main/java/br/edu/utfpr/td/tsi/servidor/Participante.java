package br.edu.utfpr.td.tsi.servidor;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Logger;

import br.edu.utfpr.td.tsi.Comando;
import br.edu.utfpr.td.tsi.Mensagem;

public class Participante implements Runnable {
    private static Logger logger = Logger.getLogger(Participante.class.getSimpleName());

    private Socket socket;
    private ObjectOutputStream saida;
    private ObjectInputStream entrada;
    private String apelido;

    public Participante(Socket socket) {
        this.socket = socket;
        this.apelido = "desconhecido";
    }

    @Override
    public void run() {
        logger.fine("Participante iniciado na thread " + Thread.currentThread().getName());

        try {
            saida = new ObjectOutputStream(socket.getOutputStream());
            entrada = new ObjectInputStream(socket.getInputStream());

            boolean ativo = true;

            while (ativo) {
                Mensagem mensagem = (Mensagem) entrada.readObject();

                if (mensagem.comando == Comando.ENTRAR) {
                    apelido = mensagem.apelido;
                    Servidor.adicionarParticipante(this);
                    logger.info(apelido + " entrou no chat");
                    Servidor.fofoqueiro.execute(new ServicoMensagem(mensagem));
                } else if (mensagem.comando == Comando.SAIR) {
                    logger.info(apelido + " pediu para sair do chat");
                    ativo = false;
                    Mensagem mensagemSaiu = new Mensagem(Comando.SAIR, apelido, apelido + " saiu do chat");
                    Servidor.fofoqueiro.execute(new ServicoMensagem(mensagemSaiu));
                } else {
                    logger.fine("Mensagem recebida " + mensagem);
                    Servidor.fofoqueiro.execute(new ServicoMensagem(mensagem));
                }
            }
        } catch (EOFException e) {
            logger.info("O cliente " + apelido + " fechou a conexao sem avisar");
        } catch (IOException e) {
            logger.severe("Erro na comunicacao com " + apelido + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            logger.severe("Objeto recebido nao e uma Mensagem: " + e.getMessage());
        } finally {
            Servidor.removerParticipante(this);
            try {
                socket.close();
            } catch (IOException e) {
                logger.severe("Erro ao fechar o socket de " + apelido + ": " + e.getMessage());
            }
            logger.info("Conexao com " + apelido + " encerrada");
        }
    }

    public void enviar(Mensagem mensagem) {
        try {
            saida.writeObject(mensagem);
            saida.flush();
        } catch (IOException e) {
            logger.severe("Erro ao enviar mensagem para " + apelido + ": " + e.getMessage());
        }
    }

}