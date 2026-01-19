package server;

import common.Message;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class GameServer {
    private ServerSocket server;
    private List<PlayerHandler> players = new CopyOnWriteArrayList<>();
    private Map<String, Integer> scores = new ConcurrentHashMap<>();
    private boolean gameRunning = false;
    private int currentRound = 0;
    private final int TOTAL_ROUNDS = 5;
    private final int ROUND_TIME = 30;
    private String currentLetter = "";
    private String currentCategory = "";
    private Timer roundTimer;


    public static void main(String[] args) {
        new GameServer().start();
    }

    public void start() {
        try {
            server = new ServerSocket(1234);
            System.out.println("Сервер запущен");
            System.out.println("Порт: 1234");
            System.out.println("Ожидаем игроков (2-10 человек)...");

            while (true) {
                Socket socket = server.accept();
                PlayerHandler player = new PlayerHandler(socket, this);
                players.add(player);
                new Thread(player).start();
                System.out.println("Новое подключение. Всего: " + players.size());
            }

        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }
    }

    private int getActivePlayersCount() {
        int count = 0;
        for (PlayerHandler p : players) {
            if (p.isRegistered()) count++;
        }
        return count;
    }

    public synchronized void registerPlayer(String name, PlayerHandler player) {
        if (gameRunning) {
            player.send(new Message(Message.Type.ERROR)
                    .addData("message", "Игра уже идет"));
            return;
        }

        for (PlayerHandler p : players) {
            if (name.equals(p.getPlayerName())) {
                player.send(new Message(Message.Type.ERROR)
                        .addData("message", "Имя уже занято"));
                return;
            }
        }

        player.setPlayerName(name);
        scores.put(name, 0);
        System.out.println("Игрок зарегистрирован: " + name);

        broadcastPlayersList();
        player.send(new Message(Message.Type.PLAYER_LIST)
                .addData("players", getPlayersList()));

        if (players.size() >= 10) {
            System.out.println("Максимум игроков (10)");
        }
    }

    public synchronized void startGame(String initiator) {
        if (gameRunning) {
            sendToPlayer(initiator, new Message(Message.Type.ERROR)
                    .addData("message", "Игра уже идет"));
            return;
        }

        int activePlayers = getActivePlayersCount();
        if (activePlayers < 2) {
            sendToPlayer(initiator, new Message(Message.Type.ERROR)
                    .addData("message", "Нужно минимум 2 игрока"));
            return;
        }

        gameRunning = true;
        currentRound = 0;
        scores.clear();


        for (PlayerHandler p : players) {
            if (p.isRegistered()) {
                String name = p.getPlayerName();
                scores.put(name, 0);
            }
        }

        System.out.println("Игра началась");
        System.out.println("Раундов: " + TOTAL_ROUNDS);

        broadcast(new Message(Message.Type.START_GAME));
        nextRound();
    }

    private void broadcastPlayersList() {
        broadcast(new Message(Message.Type.PLAYER_LIST)
                .addData("players", getPlayersList()));
    }

    private List<String> getPlayersList() {
        List<String> list = new ArrayList<>();
        for (PlayerHandler p : players) {
            if (p.isRegistered()) {
                list.add(p.getPlayerName());
            }
        }
        return list;
    }

    private void nextRound() {
        currentRound++;

        if (currentRound > TOTAL_ROUNDS) {
            endGame();
            return;
        }

        System.out.println("Раунд " + currentRound + " из " + TOTAL_ROUNDS);

        String[] categories = {"Город", "Животное", "Еда", "Имя", "Растение"};
        String[] letters = {"А","Б","В","Г","Д","Е","Ж","З","И","К","Л","М","Н","О","П","Р","С","Т","У","Ф"};

        Random rand = new Random();
        currentCategory = categories[rand.nextInt(categories.length)];
        currentLetter = letters[rand.nextInt(letters.length)];

        System.out.println("Категория: " + currentCategory);
        System.out.println("Буква: " + currentLetter);

        broadcast(new Message(Message.Type.NEW_ROUND)
                .addData("category", currentCategory)
                .addData("letter", currentLetter));
        startRoundTimer();
    }

    private void startRoundTimer() {
        if (roundTimer != null) {
            roundTimer.cancel();
        }

        roundTimer = new Timer();
        final int[] timeLeft = {ROUND_TIME};

        roundTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                broadcast(new Message(Message.Type.TIME_LEFT)
                        .addData("time", timeLeft[0]));

                if (timeLeft[0] > 0) {
                    timeLeft[0]--;
                } else {
                    roundTimer.cancel();
                    System.out.println("Время вышло");

                    broadcastScores();

                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {}

                    if (gameRunning) {
                        nextRound();
                    }
                }
            }
        }, 0, 1000);
    }

    public synchronized void processWord(String playerName, String word) {
        if (!gameRunning) {
            sendToPlayer(playerName, new Message(Message.Type.ERROR)
                    .addData("message", "Игра не началась"));
            return;
        }

        word = word.trim();
        System.out.println(playerName + " отправил слово: '" + word + "'");

        // слово не пустое
        if (word.isEmpty()) {
            sendToPlayer(playerName, new Message(Message.Type.ERROR)
                    .addData("message", "Введите слово!"));
            return;
        }

        // минимум 2 буквы
        if (word.length() <= 1) {
            sendToPlayer(playerName, new Message(Message.Type.ERROR)
                    .addData("message", "Слово должно содержать минимум 2 буквы"));
            return;
        }

        // слово без цифр и символов
        if (!word.matches("[а-яА-Яa-zA-ZёЁ]+")) {
            sendToPlayer(playerName, new Message(Message.Type.ERROR)
                    .addData("message", "Слово должно содержать только буквы"));
            return;
        }

        if (!word.toUpperCase().startsWith(currentLetter.toUpperCase())) {
            sendToPlayer(playerName, new Message(Message.Type.ERROR)
                    .addData("message", "Слово должно начинаться с буквы '" + currentLetter + "'"));
            return;
        }

        int currentScore = scores.getOrDefault(playerName, 0);
        scores.put(playerName, currentScore + 1);

        if (roundTimer != null) {
            roundTimer.cancel();
        }

        System.out.println(playerName + " выиграл раунд! Слово: " + word);

        broadcast(new Message(Message.Type.ROUND_WIN)
                .addData("winner", playerName)
                .addData("word", word));

        broadcastScores();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
        }

        if (gameRunning) {
            nextRound();
        }
    }

    private void broadcastScores() {
        broadcast(new Message(Message.Type.UPDATE_SCORE)
                .addData("scores", new HashMap<>(scores)));
    }

    private void endGame() {
        gameRunning = false;

        String winner = "";
        int maxScore = -1;
        boolean draw = false;

        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                winner = entry.getKey();
                draw = false;
            } else if (entry.getValue() == maxScore) {
                draw = true;
            }
        }

        if (draw) {
            winner = "Ничья";
        }

        System.out.println("Игра окончена");
        System.out.println("Победитель: " + winner);

        broadcast(new Message(Message.Type.GAME_OVER)
                .addData("winner", winner));

        scores.clear();

        for (PlayerHandler p : players) {
            p.setPlayerName(null);
        }

        System.out.println("Ожидаем новую игру");
    }

    public void broadcast(Message message) {
        for (PlayerHandler p : players) {
            if (p.isRegistered()) {
                p.send(message);
            }
        }
    }

    public void sendToPlayer(String playerName, Message message) {
        for (PlayerHandler p : players) {
            if (playerName.equals(p.getPlayerName())) {
                p.send(message);
                break;
            }
        }
    }

    public void removePlayer(PlayerHandler player) {
        players.remove(player);
        String name = player.getPlayerName();
        if (name != null) {
            scores.remove(name);
            System.out.println("Игрок вышел: " + name);
            broadcastPlayersList();
        }
        System.out.println("Осталось игроков: " + getActivePlayersCount());
    }
}