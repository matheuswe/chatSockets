package br.edu.utfpr.td.tsi.servidor;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class Servidor {
    static {
        Locale.setDefault(Locale.ENGLISH);

        Path caminhoAtual = Paths.get("");
        String pastaAtual = caminhoAtual.toAbsolutePath().toString();
        String arquivoLog = pastaAtual + "/logging.properties";
        try {
            InputStream is = new FileInputStream(arquivoLog);
            LogManager.getLogManager().readConfiguration(is);
            is.close();
        } catch (SecurityException | IOException e) {
            Logger.getLogger(Servidor.class.getSimpleName())
                    .warning("Nao foi possivel abrir " + arquivoLog + ". Usando configuracao padrao do Java.");
        }
    }

    private static Logger logger = Logger.getLogger(Servidor.class.getSimpleName());

    private static final int PORTA = 50123;
    private static final int TAMANHO_POOL = 5;

    static final List<Participante> participantes = new ArrayList<>();
    static final Lock lock = new ReentrantLock();

    static final ExecutorService fofoqueiro = Executors.newSingleThreadExecutor();

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(TAMANHO_POOL);

        try (ServerSocket listener = new ServerSocket(PORTA)) {
            logger.info("Servidor aguardando conexoes na porta " + PORTA);

            while (true) {
                Socket socket = listener.accept();
                logger.info("Nova conexao recebida de " + socket.getInetAddress().getHostAddress());

                Participante participante = new Participante(socket);
                pool.execute(participante);
                logger.fine("Tarefa Participante enviada para o pool de threads");
            }
        } catch (IOException e) {
            logger.severe("Erro no servidor: " + e.getMessage());
        }

        pool.shutdown();
        fofoqueiro.shutdown();
        logger.info("Servidor encerrado");
    }

    public static void adicionarParticipante(Participante participante) {
        lock.lock();
        try {
            participantes.add(participante);
            logger.fine("Participante adicionado. Total na lista: " + participantes.size());
        } finally {
            lock.unlock();
        }
    }

    public static void removerParticipante(Participante participante) {
        lock.lock();
        try {
            boolean removido = participantes.remove(participante);
            if (removido) {
                logger.fine("Participante removido. Total na lista: " + participantes.size());
            }
        } finally {
            lock.unlock();
        }
    }

}