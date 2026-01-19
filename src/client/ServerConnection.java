package client;

import common.Message;
import javax.swing.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class ServerConnection {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private GameWindow window;

    public ServerConnection(String address, int port, GameWindow window) throws IOException {
        this.window = window;
        socket = new Socket(address, port);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        new Thread(this::listenToServer).start();
    }

    public void register(String name) {
        sendMessage(new Message(Message.Type.REGISTER)
                .addData("name", name));
    }

    public void startGame() {
        sendMessage(new Message(Message.Type.START_GAME));
    }

    public void sendWord(String word) {
        sendMessage(new Message(Message.Type.SEND_WORD)
                .addData("word", word));
    }

    private void sendMessage(Message message) {
        if (out != null) {
            try {
                out.writeObject(message);
                out.flush();
            } catch (IOException e) {
                System.err.println("Ошибка отправки: " + e.getMessage());
            }
        }
    }

    private void listenToServer() {
        try {
            while (true) {
                Message message = (Message) in.readObject();
                processServerMessage(message);
            }
        } catch (IOException | ClassNotFoundException e) {
            SwingUtilities.invokeLater(() -> {
                window.log("Отключен от сервера");
            });
        }
    }

    @SuppressWarnings("unchecked")
    private void processServerMessage(Message msg) {
        try {
            switch (msg.type) {
                case START_GAME:
                    window.gameStarted();
                    break;

                case NEW_ROUND:
                    window.startNewRound(
                            (String) msg.data.get("category"),
                            (String) msg.data.get("letter")
                    );
                    break;

                case TIME_LEFT:
                    window.updateTime((Integer) msg.data.get("time"));
                    break;

                case ROUND_WIN:
                    window.roundWon(
                            (String) msg.data.get("winner"),
                            (String) msg.data.get("word")
                    );
                    break;

                case UPDATE_SCORE:
                    window.updateScores((Map<String, Integer>) msg.data.get("scores"));
                    break;

                case GAME_OVER:
                    window.gameOver((String) msg.data.get("winner"));
                    break;

                case ERROR:
                    window.showError((String) msg.data.get("message"));
                    break;

                case PLAYER_LIST:
                    window.updatePlayerList((List<String>) msg.data.get("players"));
                    break;
            }
        } catch (Exception e) {
            System.err.println("Ошибка обработки сообщения: " + e.getMessage());
        }
    }

}