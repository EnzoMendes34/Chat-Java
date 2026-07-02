import javax.swing.*;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

public class Servidor {

    private static final CopyOnWriteArrayList<ClienteHandler> clients = new CopyOnWriteArrayList<>();
    private static ServerSocket serverSocket;

    public static void main(String[] args) {
        try {
            String portaStr = JOptionPane.showInputDialog(null,
                    "Digite a porta do servidor: ",
                    "Configuração do Servidor",
                    JOptionPane.PLAIN_MESSAGE,
                    null, null, "12345").toString();

            int porta = Integer.parseInt(portaStr);

            serverSocket = new ServerSocket(porta);
            JOptionPane.showMessageDialog(null,
                    "Servidor iniciado com sucesso! \nPorta: " + porta,
                    "Servidor ativo", JOptionPane.INFORMATION_MESSAGE);

            System.out.println("Servidor rodando na porta " + porta);

            while(true) {
                Socket socket = serverSocket.accept();
                System.out.println("Cliente conectado: " + socket.getInetAddress());

                ClienteHandler handler = new ClienteHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao iniciar servidor: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    //removendo clientes quando eles desconectam
    public static void removerCliente(ClienteHandler cliente) {
        clients.remove(cliente);
        System.out.println("Cliente desconectado. Total conectados: " + clients.size());
    }

    public static void broadcast(String nome, String mensagem, ClienteHandler origem) {
        String msgFormatada = nome + " -> " + mensagem;

        for (ClienteHandler clienteHandler : clients) {
            if (clienteHandler != origem) {
                clienteHandler.enviarMensagem(msgFormatada);
            }
        }
    }
}

//classe auxiliar
class ClienteHandler implements Runnable {
    private final Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;
    private String nomeUsuario = "Desconhecido";

    public ClienteHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            nomeUsuario = reader.readLine();
            if (nomeUsuario == null || nomeUsuario.trim().isEmpty()) {
                nomeUsuario = "Cliente_" + socket.getPort();
            }

            System.out.println(nomeUsuario + " Entrou no chat.");

            String mensagem;
            while ((mensagem = reader.readLine()) != null) {
                if ("Sair".equalsIgnoreCase(mensagem.trim())) {
                    break;
                }
                if(!mensagem.trim().isEmpty()) {
                    Servidor.broadcast(nomeUsuario, mensagem, this);
                }
            }
        } catch (IOException e) {
            System.out.println(nomeUsuario + " Caiu.");
        } finally {
            fecharConexao();
        }
    }

    public void enviarMensagem(String mensagem) {
        try {
            if (writer != null) {
                writer.write(mensagem);
                writer.newLine();
                writer.flush();
            }
        } catch(IOException e){
            Servidor.removerCliente(this);
        }
    }

    private  void fecharConexao() {
        Servidor.removerCliente(this);
        try {
            if (writer != null) writer.close();
            if (reader != null) reader.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }
}