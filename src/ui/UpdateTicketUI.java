package ui;

import javax.swing.*;
import models.User;

public class UpdateTicketUI {

    public static void show(User user) {
        JFrame frame = new JFrame("Update Ticket");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(null);

        JLabel label = new JLabel("Update Ticket - Feature Coming Soon!");
        label.setBounds(100, 150, 300, 30);
        frame.add(label);

        JButton back = new JButton("Back to Dashboard");
        back.setBounds(150, 250, 200, 30);
        frame.add(back);

        back.addActionListener(e -> {
            frame.dispose();
            new DashBoardUI(user).show();
        });

        frame.setVisible(true);
    }
}
