import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class BookingWindow extends JFrame {

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "Booking ID",
                            "Customer",
                            "Phone",
                            "Package",
                            "Travelers",
                            "Start Date",
                            "Total (INR)",
                            "Status"
                    }, 0
            ) {

                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    BookingWindow(JFrame parent) {

        setTitle("Customer Bookings");

        setSize(950, 520);

        setLocationRelativeTo(parent);

        setLayout(new BorderLayout(8, 8));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel p = new JPanel();

        JButton add = new JButton("New Booking");

        JButton cancel = new JButton("Cancel Booking");

        JButton refresh = new JButton("Refresh");

        p.add(add);
        p.add(cancel);
        p.add(refresh);

        add(p, BorderLayout.SOUTH);

        add.addActionListener(e -> newBooking());

        cancel.addActionListener(e -> cancelBooking());

        refresh.addActionListener(e -> load());

        load();
    }

    // Display bookings
    private void load() {

        model.setRowCount(0);

        String query =
                "SELECT b.id,b.customer_name,b.phone,p.name," +
                        "b.travelers,b.start_date,b.total_amount,b.status " +
                        "FROM bookings b JOIN packages p " +
                        "ON p.id=b.package_id ORDER BY b.id DESC";

        try (
                Connection c = Database.connect();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery(query)
        ) {

            while (r.next()) {

                model.addRow(new Object[]{

                        r.getInt(1),

                        r.getString(2),

                        r.getString(3),

                        r.getString(4),

                        r.getInt(5),

                        r.getString(6),

                        r.getDouble(7),

                        r.getString(8)
                });
            }

        } catch (SQLException e) {

            error(e);
        }
    }

    // Create new booking
    private void newBooking() {

        JTextField customer = new JTextField();

        JTextField phone = new JTextField();

        JTextField email = new JTextField();

        JTextField travelers = new JTextField("1");

        JTextField date = new JTextField(
                LocalDate.now().plusDays(7).toString()
        );

        JComboBox<PackageChoice> pack = new JComboBox<>();

        loadPackages(pack);

        JPanel p = new JPanel(
                new GridLayout(0, 2, 8, 8)
        );

        p.add(new JLabel("Customer name:"));
        p.add(customer);

        p.add(new JLabel("Phone:"));
        p.add(phone);

        p.add(new JLabel("Email:"));
        p.add(email);

        p.add(new JLabel("Tour package:"));
        p.add(pack);

        p.add(new JLabel("Number of travelers:"));
        p.add(travelers);

        p.add(new JLabel("Start date (YYYY-MM-DD):"));
        p.add(date);

        int result = JOptionPane.showConfirmDialog(
                this,
                p,
                "Create Booking",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String name = customer.getText().trim();

            if (name.isEmpty()) {

                throw new IllegalArgumentException(
                        "Customer name is required."
                );
            }

            int count = Integer.parseInt(
                    travelers.getText().trim()
            );

            if (count < 1) {

                throw new IllegalArgumentException(
                        "Traveler count must be at least 1."
                );
            }

            LocalDate.parse(date.getText().trim());

            PackageChoice pc =
                    (PackageChoice) pack.getSelectedItem();

            if (pc == null) {

                throw new IllegalArgumentException(
                        "Create a tour package first."
                );
            }

            double total = pc.price * count;

            String query =
                    "INSERT INTO bookings(" +
                            "customer_name,phone,email,package_id," +
                            "travelers,start_date,total_amount,status" +
                            ") VALUES(?,?,?,?,?,?,?,'Confirmed')";

            try (
                    Connection c = Database.connect();
                    PreparedStatement s = c.prepareStatement(query)
            ) {

                s.setString(1, name);

                s.setString(2, phone.getText().trim());

                s.setString(3, email.getText().trim());

                s.setInt(4, pc.id);

                s.setInt(5, count);

                s.setString(6, date.getText().trim());

                s.setDouble(7, total);

                s.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Booking confirmed!\nTotal amount: ₹%.2f",
                            total
                    )
            );

            load();

        } catch (Exception e) {

            error(e);
        }
    }

    // Load available tour packages
    private void loadPackages(JComboBox<PackageChoice> combo) {

        String query =
                "SELECT id,name,price_per_person FROM packages ORDER BY name";

        try (
                Connection c = Database.connect();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery(query)
        ) {

            while (r.next()) {

                combo.addItem(
                        new PackageChoice(
                                r.getInt(1),
                                r.getString(2),
                                r.getDouble(3)
                        )
                );
            }

        } catch (SQLException e) {

            error(e);
        }
    }

    // Cancel booking
    private void cancelBooking() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this, "Select a booking first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);

        if (JOptionPane.showConfirmDialog(
                this,
                "Cancel this booking?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {

            return;
        }

        try (
                Connection c = Database.connect();
                PreparedStatement s = c.prepareStatement(
                        "UPDATE bookings SET status='Cancelled' WHERE id=?"
                )
        ) {

            s.setInt(1, id);

            s.executeUpdate();

            load();

        } catch (SQLException e) {

            error(e);
        }
    }

    private void error(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Package information
    private record PackageChoice(
            int id,
            String name,
            double price
    ) {

        public String toString() {

            return name + " — ₹" +
                    String.format("%.2f", price) +
                    " / person";
        }
    }
}
