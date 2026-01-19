package client;

import ui.GameTimer;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GameWindow extends JFrame {
    private ServerConnection connection;
    private String myName;

    private JLabel titleLabel;
    private JLabel categoryLabel;
    private JLabel letterLabel;
    private JTextField wordField;
    private JButton sendButton;
    private JButton startButton;
    private JTextArea logArea;
    private JTextArea playersArea;
    private GameTimer timerPanel;

    private Map<String, Integer> scores = new HashMap<>();
    private boolean canPlay = false;
    private boolean gameStarted = false;

    public GameWindow(String serverAddress, String playerName) {
        this.myName = playerName;

        setTitle("Соображарий - " + playerName);
        setSize(700, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        createUI();
        connectToServer(serverAddress);

        setVisible(true);
    }

    private void createUI() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 245, 250));

        // Верхняя панель
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        titleLabel = new JLabel("Игрок: " + myName, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // Информация о раунде
        JPanel roundInfo = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        roundInfo.setBackground(Color.WHITE);

        JPanel categoryPanel = new JPanel();
        categoryPanel.setBackground(Color.WHITE);
        JLabel catText = new JLabel("Категория: ");
        categoryLabel = new JLabel("-");
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 16));
        categoryPanel.add(catText);
        categoryPanel.add(categoryLabel);

        JPanel letterPanel = new JPanel();
        letterPanel.setBackground(Color.WHITE);
        JLabel letText = new JLabel("Буква: ");
        letterLabel = new JLabel("-");
        letterLabel.setFont(new Font("Arial", Font.BOLD, 16));
        letterPanel.add(letText);
        letterPanel.add(letterLabel);

        roundInfo.add(categoryPanel);
        roundInfo.add(letterPanel);
        topPanel.add(roundInfo, BorderLayout.CENTER);

        // Кнопка начала игры
        startButton = new JButton("Начать игру");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setBackground(new Color(0, 150, 0));
        startButton.setForeground(Color.WHITE);
        startButton.setEnabled(false);
        startButton.addActionListener(e -> {
            connection.startGame();
            startButton.setEnabled(false);
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(startButton);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Центральная панель
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(240, 245, 250));

        // Левая часть
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setPreferredSize(new Dimension(220, 0));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        timerPanel = new GameTimer();
        timerPanel.setPreferredSize(new Dimension(180, 180));
        timerPanel.setBackground(Color.WHITE);

        JLabel playersTitle = new JLabel("Игроки и счет:");
        playersTitle.setFont(new Font("Arial", Font.BOLD, 14));

        playersArea = new JTextArea(15, 20);
        playersArea.setEditable(false);
        playersArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        playersArea.setBackground(new Color(250, 252, 255));
        playersArea.setText("Ожидание игроков...\n");
        JScrollPane playersScroll = new JScrollPane(playersArea);

        leftPanel.add(timerPanel, BorderLayout.NORTH);
        leftPanel.add(playersTitle, BorderLayout.CENTER);
        leftPanel.add(playersScroll, BorderLayout.SOUTH);

        // Правая часть
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(240, 245, 250));

        JLabel logTitle = new JLabel("Ход игры:");
        logTitle.setFont(new Font("Arial", Font.BOLD, 14));

        logArea = new JTextArea(20, 35);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(250, 252, 255));
        logArea.setText("Добро пожаловать, " + myName + "!\n");
        JScrollPane logScroll = new JScrollPane(logArea);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        inputPanel.setBackground(new Color(240, 245, 250));

        JLabel wordLabel = new JLabel("Ваше слово:");
        wordLabel.setFont(new Font("Arial", Font.BOLD, 14));

        wordField = new JTextField(20);
        wordField.setFont(new Font("Arial", Font.PLAIN, 14));
        wordField.setEnabled(false);

        sendButton = new JButton("Отправить");
        sendButton.setFont(new Font("Arial", Font.BOLD, 13));
        sendButton.setBackground(new Color(0, 120, 200));
        sendButton.setForeground(Color.WHITE);
        sendButton.setEnabled(false);
        sendButton.setPreferredSize(new Dimension(120, 35));

        wordField.addActionListener(e -> sendWord());
        sendButton.addActionListener(e -> sendWord());

        inputPanel.add(wordLabel);
        inputPanel.add(wordField);
        inputPanel.add(sendButton);

        rightPanel.add(logTitle, BorderLayout.NORTH);
        rightPanel.add(logScroll, BorderLayout.CENTER);
        rightPanel.add(inputPanel, BorderLayout.SOUTH);

        centerPanel.add(leftPanel, BorderLayout.WEST);
        centerPanel.add(rightPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void connectToServer(String address) {
        new Thread(() -> {
            try {
                connection = new ServerConnection(address, 1234, this);
                connection.register(myName);
                log("Подключено к серверу " + address);
            } catch (Exception e) {
                log("Ошибка подключения: " + e.getMessage());
                JOptionPane.showMessageDialog(this,
                        "Не удалось подключиться к серверу\n" + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }).start();
    }

    private void sendWord() {
        if (!canPlay) {
            log("Сейчас нельзя вводить слово");
            return;
        }

        String word = wordField.getText().trim();
        if (word.isEmpty()) {
            log("Введите слово!");
            return;
        }

        connection.sendWord(word);
        log("Вы: " + word);
        wordField.setText("");
        canPlay = false;
        wordField.setEnabled(false);
        sendButton.setEnabled(false);
    }

    public void log(String text) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(text + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    public void updatePlayerList(List<String> players) {
        SwingUtilities.invokeLater(() -> {
            playersArea.setText("");
            for (String player : players) {
                if (player != null && !player.isEmpty()) {
                    int score = scores.getOrDefault(player, 0);
                    playersArea.append(player + ": " + score + " очков\n");
                }
            }

            if (players.size() >= 2 && !gameStarted) {
                startButton.setEnabled(true);
                log("Можно начать игру. Игроков: " + players.size());
            }
        });
    }

    public void gameStarted() {
        SwingUtilities.invokeLater(() -> {
            gameStarted = true;
            startButton.setEnabled(false);
            log("Игра началась! Всего 5 раундов, 30 секунд на раунд");
        });
    }

    public void startNewRound(String category, String letter) {
        SwingUtilities.invokeLater(() -> {
            categoryLabel.setText(category);
            letterLabel.setText(letter);
            log("Новый раунд: " + category + " на букву " + letter);

            canPlay = true;
            wordField.setEnabled(true);
            sendButton.setEnabled(true);
            wordField.requestFocus();
        });
    }

    public void updateTime(int time) {
        SwingUtilities.invokeLater(() -> {
            timerPanel.setTime(time);
            if (time <= 5 && time > 0) {
                log("Осталось " + time + " секунд!");
            }
            if (time == 0) {
                canPlay = false;
                wordField.setEnabled(false);
                sendButton.setEnabled(false);
            }
        });
    }

    public void roundWon(String winner, String word) {
        SwingUtilities.invokeLater(() -> {
            if (winner.equals(myName)) {
                log("Вы выиграли раунд! Слово: " + word);
            } else {
                log(winner + " выиграл раунд! Слово: " + word);
            }
        });
    }

    @SuppressWarnings("unchecked")
    public void updateScores(Map<String, Integer> newScores) {
        SwingUtilities.invokeLater(() -> {
            scores.clear();
            scores.putAll(newScores);

            playersArea.setText("");
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                playersArea.append(entry.getKey() + ": " + entry.getValue() + " очков\n");
            }
        });
    }

    public void gameOver(String winner) {
        SwingUtilities.invokeLater(() -> {
            log("Игра окончена!");
            log("Победитель: " + winner);

            String message;
            if (winner.equals(myName)) {
                message = "Поздравляем! Вы победили!";
            } else if (winner.equals("Ничья")) {
                message = "Ничья!";
            } else {
                message = "Победил " + winner;
            }

            JOptionPane.showMessageDialog(this,
                    message,
                    "Игра окончена",
                    JOptionPane.INFORMATION_MESSAGE);

            canPlay = false;
            wordField.setEnabled(false);
            sendButton.setEnabled(false);
            gameStarted = false;

            // Включение кнопки начала игры
            if (scores.size() >= 2) {
                startButton.setEnabled(true);
            }
        });
    }

    public void showError(String error) {
        SwingUtilities.invokeLater(() -> {
            log("Ошибка: " + error);
            canPlay = true;
            wordField.setEnabled(true);
            sendButton.setEnabled(true);
            wordField.requestFocus();
        });
    }
}