package client;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.GridLayout;

public class MainClient {
    public static void main(String[] args) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField nameField = new JTextField(10);
        JTextField addressField = new JTextField(10);

        panel.add(new JLabel("Ваше имя:"));
        panel.add(nameField);
        panel.add(new JLabel("Адрес сервера:"));
        panel.add(addressField);

        nameField.setText("Игрок");
        addressField.setText("localhost");

        int result = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Подключение к игре",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();

            if (!name.isEmpty() && !address.isEmpty()) {
                new GameWindow(address, name);
            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "Нужно ввести имя и адрес сервера",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } else {
            System.exit(0);
        }
    }
}