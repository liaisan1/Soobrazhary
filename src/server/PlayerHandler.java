package server;

import common.Message;
import java.io.*;
import java.net.*;

public class PlayerHandler implements Runnable {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private GameServer server;
    private String playerName;

    public PlayerHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            while (true) {
                Message message = (Message) in.readObject();

                if (message.type == Message.Type.REGISTER) {
                    String name = (String) message.data.get("name");
                    server.registerPlayer(name, this);

                } else if (message.type == Message.Type.SEND_WORD) {
                    String word = (String) message.data.get("word");
                    server.processWord(playerName, word);

                } else if (message.type == Message.Type.START_GAME) {
                    server.startGame(playerName);
                }
            }

        } catch (IOException | ClassNotFoundException e) {
            // Игрок отключился
        } finally {
            server.removePlayer(this);
            try { socket.close(); } catch (IOException e) {}
        }
    }

    public void send(Message message) {
        if (out != null) {
            try {
                out.writeObject(message);
                out.flush();
            } catch (IOException e) {
                System.err.println("Ошибка отправки: " + e.getMessage());
            }
        }
    }

    public void setPlayerName(String name) {
        this.playerName = name;
    }

    public String getPlayerName() {
        return playerName;
    }

    public boolean isRegistered() {
        return playerName != null;
    }
}