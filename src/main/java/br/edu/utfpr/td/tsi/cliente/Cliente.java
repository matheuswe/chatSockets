package br.edu.utfpr.td.tsi.cliente;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Scanner;
import java.util.logging.LogManager;
import java.util.logging.Logger;

import br.edu.utfpr.td.tsi.Comando;
import br.edu.utfpr.td.tsi.Mensagem;

public class Cliente {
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
            Logger.getLogger(Cliente.class.getSimpleName())
                    .warning("Nao foi possivel abrir " + arquivoLog + ". Usando configuracao padrao do Java.");
        }
    }

    private static Logger logger = Logger.getLogger(Cliente.class.getSimpleName());

    private static final int PORTA = 50123;
    private static final String COMANDO_SAIR = "##sair##";

    public static void main(String[] args) {
        if (args.length != 2) {
            logger.severe("Passe o IP do servidor e o apelido na linha de comando. Exemplo: localhost Matheus");
            return;
        }

        String ip = args[0];
        String apelido = args[1];

        logger.info("Conectando ao servidor " + ip + " na porta " + PORTA + "...");

        try (Socket socket = new Socket(ip, PORTA)) {
            ObjectOutputStream saida = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
            logger.info(apelido + " conectado ao servidor " + ip);

            Receptor receptor = new Receptor(entrada);
            Thread threadReceptor = new Thread(receptor);
            threadReceptor.start();

            Mensagem mensagemEntrar = new Mensagem(Comando.ENTRAR, apelido, apelido + " entrou no chat");
            saida.writeObject(mensagemEntrar);
            saida.flush();
            logger.fine("Mensagem ENTRAR enviada ao servidor");

            logger.info("Digite suas mensagens e tecle Enter. Para sair digite " + COMANDO_SAIR);

            Scanner teclado = new Scanner(System.in);
            boolean conectado = true;

            while (conectado && teclado.hasNextLine()) {
                String texto = teclado.nextLine();

                if (texto.equals(COMANDO_SAIR)) {
                    Mensagem mensagemSair = new Mensagem(Comando.SAIR, apelido, COMANDO_SAIR);
                    saida.writeObject(mensagemSair);
                    saida.flush();
                    logger.fine("Mensagem SAIR enviada ao servidor");
                    conectado = false;
                } else {
                    Mensagem mensagemTexto = new Mensagem(Comando.TEXTO, apelido, texto);
                    saida.writeObject(mensagemTexto);
                    saida.flush();
                    logger.fine("Mensagem enviada ao servidor: " + texto);
                }
            }

            receptor.parar();
            logger.info(apelido + " desconectou do chat");
        } catch (UnknownHostException e) {
            logger.severe("Servidor nao encontrado: " + ip);
        } catch (IOException e) {
            logger.severe("Erro na comunicacao com o servidor: " + e.getMessage());
        }
    }

}