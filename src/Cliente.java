import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.*;
import java.net.Socket;

public class Cliente extends JFrame {

    private JTextArea chatArea;
    private JTextField messageField;
    private JTextField ipField;
    private JTextField portaField;
    private JTextField nomeField;

    private Socket socket;
    private BufferedWriter writer;
    private String nomeUsuario;

    public Cliente() {
        configurarInterface();
    }

    public void configurarInterface() {
        setTitle("Chat Java");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        JPanel configPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        configPanel.setBorder(BorderFactory.createTitledBorder("Conexão"));

        ipField = new JTextField("127.0.0.1");
        portaField = new JTextField("12345");
        nomeField = new JTextField("Cliente");

        configPanel.add(new JLabel("IP: "));
        configPanel.add(ipField);
        configPanel.add(new JLabel("Porta: "));
        configPanel.add(portaField);
        configPanel.add(new JLabel("Nome: "));
        configPanel.add(nomeField);

        //área do chat
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(chatArea);

        messageField = new JTextField();
        JButton btnEnviar = new JButton("Enviar");
        JButton btnSair = new JButton("Sair");

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(btnEnviar, BorderLayout.EAST);

        mainPanel.add(configPanel, BorderLayout.NORTH);
        mainPanel.add(scroll, BorderLayout.CENTER);
        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        btnEnviar.addActionListener(e -> enviarMensagem());
        btnSair.addActionListener(e -> sair());
        messageField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    enviarMensagem();
                }
            }
        });
    }

    public void conectar() throws IOException {
        nomeUsuario = nomeField.getText().trim();
        if(nomeUsuario.isEmpty()) nomeUsuario = "Cliente";

        try{
            socket = new Socket(ipField.getText(), Integer.parseInt(portaField.getText()));

            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            writer.write(nomeUsuario);
            writer.newLine();
            writer.flush();

            setTitle("Chat - " + nomeUsuario);
        } catch (NumberFormatException e ) {
            throw new IOException("Porta inválida, utilize apenas números.");
        }

    }

    private void enviarMensagem() {
        String mensagem = messageField.getText().trim();
        if (mensagem.isEmpty()) return;

        try {
            writer.write(mensagem);
            writer.newLine();
            writer.flush();

            chatArea.append(nomeUsuario + " (você): " + mensagem + "\n");
            messageField.setText("");
        } catch (IOException e) {
            appendMensagem("Erro ao enviar mensagem.");
        }
    }

    public void escutar() {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()))) {
                String mensagem;
                while ((mensagem = reader.readLine()) != null) {
                    appendMensagem(mensagem);
                }
            } catch (IOException e) {
                if (socket != null && socket.isClosed()) {
                    appendMensagem("Conexão perdida com o servidor.");
                }
            }
        }).start();
    }

    private void appendMensagem(String msg) {
        SwingUtilities.invokeLater(() -> chatArea.append(msg  +"\n"));
    }

    private  void sair() {
        try {
            if (writer != null) {
                writer.write("Sair");
                writer.newLine();
                writer.flush();
            }
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
        System.exit(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Cliente cliente = new Cliente();
                cliente.setVisible(true);

                int option = JOptionPane.showConfirmDialog(null,
                        "Conectar ao servidor?", "Conexão",
                        JOptionPane.OK_CANCEL_OPTION);

                if (option == JOptionPane.OK_OPTION) {
                    cliente.conectar();
                    cliente.escutar();
                } else {
                    System.exit(0);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Erro ao conectar: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

}
