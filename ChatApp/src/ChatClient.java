import java.io.*;
import java.net.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.text.*;

public class ChatClient {
    private static Socket socket;
    private static BufferedReader in;
    private static PrintWriter out;
    private static JTextPane chatPane;
    private static JTextField inputField;
    private static JButton sendButton;

    public static void main(String[] args) {
        JFrame frame = new JFrame("Chat Client");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 400);

        chatPane = new JTextPane();
        chatPane.setEditable(false);
        chatPane.setFont(new Font("Arial", Font.PLAIN, 14));
        chatPane.setBackground(new Color(255, 255, 204));
        JScrollPane scrollPane = new JScrollPane(chatPane);

        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.PLAIN, 14));
        inputField.setBackground(Color.CYAN);
        inputField.setForeground(Color.BLACK);

        sendButton = new JButton("Send");
        sendButton.setFont(new Font("Arial", Font.BOLD, 14));
        sendButton.setBackground(Color.BLUE);
        sendButton.setForeground(Color.YELLOW);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(inputField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);
        frame.getContentPane().add(panel, BorderLayout.SOUTH);
        frame.setVisible(true);

        try {
            socket = new Socket("localhost", 5000);
            appendColoredText("Connected to the server.\n", Color.GREEN);

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            sendButton.addActionListener(e -> sendMessage());
            inputField.addActionListener(e -> sendMessage());

            String serverMessage;
            while ((serverMessage = in.readLine()) != null) {
                appendColoredText("Server: " + serverMessage + "\n", Color.RED);
                if (serverMessage.equalsIgnoreCase("exit")) {
                    appendColoredText("Server disconnected.\n", Color.GRAY);
                    break;
                }
            }

            socket.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private static void sendMessage() {
        String message = inputField.getText();
        if (!message.isEmpty()) {
            appendColoredText("Client: " + message + "\n", new Color(0, 128, 0)); // Green
            out.println(message);
            inputField.setText("");

            if (message.equalsIgnoreCase("exit")) {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                System.exit(0);
            }
        }
    }

    private static void appendColoredText(String text, Color color) {
        StyledDocument doc = chatPane.getStyledDocument();
        Style style = chatPane.addStyle("ColorStyle", null);
        StyleConstants.setForeground(style, color);
        try {
            doc.insertString(doc.getLength(), text, style);
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }
}
