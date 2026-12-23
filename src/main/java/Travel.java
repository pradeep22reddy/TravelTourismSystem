

import javax.swing.*;
import java.awt.*;

public class Travel {

        public static void main(String[] args) {

            // Initialize database
            Database.initialize();

            // Start GUI
            SwingUtilities.invokeLater(() -> {
                new Dashboard().setVisible(true);
            });
        }
    }

    class Dashboard extends JFrame {

        Dashboard() {

            setTitle("Travel & Tourism Management System");
            setSize(900, 600);

            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            setLayout(new BorderLayout(15, 15));

            // Heading
            JLabel heading = new JLabel(
                    "TRAVEL & TOURISM MANAGEMENT",
                    SwingConstants.CENTER
            );

            heading.setFont(
                    new Font("SansSerif", Font.BOLD, 25)
            );

            heading.setBorder(
                    BorderFactory.createEmptyBorder(25, 10, 15, 10)
            );

            add(heading, BorderLayout.NORTH);

            // Dashboard buttons
            JPanel grid = new JPanel(new GridLayout(2, 2, 18, 18));

            grid.setBorder(
                    BorderFactory.createEmptyBorder(20, 45, 35, 45)
            );

            addButton(grid, "Destinations", () ->
                    new DataWindow("destinations", this).setVisible(true)
            );

            addButton(grid, "Hotels", () ->
                    new DataWindow("hotels", this).setVisible(true)
            );

            addButton(grid, "Tour Packages", () ->
                    new DataWindow("packages", this).setVisible(true)
            );

            addButton(grid, "Customer Bookings", () ->
                    new BookingWindow(this).setVisible(true)
            );

            add(grid, BorderLayout.CENTER);

            // Footer
            JLabel footer = new JLabel(
                    "Manage destinations • hotels • packages • reservations",
                    SwingConstants.CENTER
            );

            footer.setBorder(
                    BorderFactory.createEmptyBorder(0, 10, 18, 10)
            );

            add(footer, BorderLayout.SOUTH);
        }

        private void addButton(
                JPanel panel,
                String text,
                Runnable action
        ) {

            JButton button = new JButton(text);

            button.setFont(
                    new Font("SansSerif", Font.BOLD, 19)
            );

            button.setFocusPainted(false);

            button.addActionListener(e -> action.run());

            panel.add(button);
        }
    }
