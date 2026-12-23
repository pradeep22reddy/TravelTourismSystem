import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DataWindow extends JFrame {

    private final String type;

    private final DefaultTableModel model;

    private final JTable table;

    DataWindow(String type, JFrame parent) {

        this.type = type;

        setTitle(title());

        setSize(820, 500);

        setLocationRelativeTo(parent);

        setLayout(new BorderLayout(8, 8));

        model = new DefaultTableModel(columns(), 0) {

            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel();

        JButton add = new JButton("Add New");

        JButton edit = new JButton("Edit Selected");

        JButton del = new JButton("Delete Selected");

        JButton refresh = new JButton("Refresh");

        actions.add(add);
        actions.add(edit);
        actions.add(del);
        actions.add(refresh);

        add(actions, BorderLayout.SOUTH);

        add.addActionListener(e -> addRecord());

        edit.addActionListener(e -> editRecord());

        del.addActionListener(e -> deleteRecord());

        refresh.addActionListener(e -> load());

        load();
    }

    private String title() {

        return switch (type) {

            case "destinations" -> "Destinations";

            case "hotels" -> "Hotels";

            default -> "Tour Packages";
        };
    }

    private String[] columns() {

        return switch (type) {

            case "destinations" -> new String[]{
                    "ID", "Name", "Country", "Description"
            };

            case "hotels" -> new String[]{
                    "ID", "Hotel", "Destination",
                    "Category", "Price / Night"
            };

            default -> new String[]{
                    "ID", "Package", "Destination",
                    "Days", "Price / Person", "Description"
            };
        };
    }

    // Display records
    private void load() {

        model.setRowCount(0);

        String query = switch (type) {

            case "destinations" ->
                    "SELECT id,name,country,description " +
                            "FROM destinations ORDER BY id";

            case "hotels" ->
                    "SELECT h.id,h.name,d.name,h.category,h.price_per_night " +
                            "FROM hotels h JOIN destinations d " +
                            "ON d.id=h.destination_id ORDER BY h.id";

            default ->
                    "SELECT p.id,p.name,d.name,p.duration_days," +
                            "p.price_per_person,p.description " +
                            "FROM packages p JOIN destinations d " +
                            "ON d.id=p.destination_id ORDER BY p.id";
        };

        try (
                Connection c = Database.connect();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery(query)
        ) {

            while (r.next()) {

                Object[] row =
                        new Object[model.getColumnCount()];

                for (int i = 0; i < row.length; i++) {

                    row[i] = r.getObject(i + 1);
                }

                model.addRow(row);
            }

        } catch (SQLException e) {

            error(e);
        }
    }

    private void addRecord() {

        editDialog(null);
    }

    private void editRecord() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this, "Select a record first."
            );

            return;
        }

        editDialog((int) model.getValueAt(row, 0));
    }

    // Add and edit dialog
    private void editDialog(Integer id) {

        JTextField name = new JTextField();

        JTextField country = new JTextField();

        JTextField desc = new JTextField();

        JTextField category = new JTextField();

        JTextField price = new JTextField();

        JTextField days = new JTextField();

        JComboBox<Choice> destination = new JComboBox<>();

        loadDestinations(destination);

        JPanel p = new JPanel(
                new GridLayout(0, 2, 8, 8)
        );

        p.add(new JLabel("Name:"));
        p.add(name);

        if (type.equals("destinations")) {

            p.add(new JLabel("Country:"));
            p.add(country);

            p.add(new JLabel("Description:"));
            p.add(desc);

        } else {

            p.add(new JLabel("Destination:"));
            p.add(destination);

            if (type.equals("hotels")) {

                p.add(new JLabel("Category:"));
                p.add(category);

                p.add(new JLabel("Price per night:"));
                p.add(price);

            } else {

                p.add(new JLabel("Duration (days):"));
                p.add(days);

                p.add(new JLabel("Price per person:"));
                p.add(price);

                p.add(new JLabel("Description:"));
                p.add(desc);
            }
        }

        if (id != null) {

            fillFields(
                    id, name, country, desc,
                    category, price, days, destination
            );
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                p,
                (id == null ? "Add " : "Edit ") + title(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try (Connection c = Database.connect()) {

            if (type.equals("destinations")) {

                String q = id == null

                        ? "INSERT INTO destinations(name,country,description) VALUES(?,?,?)"

                        : "UPDATE destinations SET name=?,country=?,description=? WHERE id=?";

                try (PreparedStatement s = c.prepareStatement(q)) {

                    s.setString(1, required(name));

                    s.setString(2, required(country));

                    s.setString(3, desc.getText());

                    if (id != null) {
                        s.setInt(4, id);
                    }

                    s.executeUpdate();
                }

            } else if (type.equals("hotels")) {

                String q = id == null

                        ? "INSERT INTO hotels(name,destination_id,category,price_per_night) VALUES(?,?,?,?)"

                        : "UPDATE hotels SET name=?,destination_id=?,category=?,price_per_night=? WHERE id=?";

                try (PreparedStatement s = c.prepareStatement(q)) {

                    s.setString(1, required(name));

                    s.setInt(2, selectedId(destination));

                    s.setString(3, category.getText());

                    s.setDouble(4, number(price));

                    if (id != null) {
                        s.setInt(5, id);
                    }

                    s.executeUpdate();
                }

            } else {

                String q = id == null

                        ? "INSERT INTO packages(name,destination_id,duration_days,price_per_person,description) VALUES(?,?,?,?,?)"

                        : "UPDATE packages SET name=?,destination_id=?,duration_days=?,price_per_person=?,description=? WHERE id=?";

                try (PreparedStatement s = c.prepareStatement(q)) {

                    s.setString(1, required(name));

                    s.setInt(2, selectedId(destination));

                    double duration = number(days);

                    if (duration != Math.floor(duration)) {
                        throw new IllegalArgumentException(
                                "Duration must be a whole number of days."
                        );
                    }

                    s.setInt(3, (int) duration);

                    s.setDouble(4, number(price));

                    s.setString(5, desc.getText());

                    if (id != null) {
                        s.setInt(6, id);
                    }

                    s.executeUpdate();
                }
            }

            load();

        } catch (Exception e) {

            error(e);
        }
    }

    // Load existing data into edit form
    private void fillFields(
            int id,
            JTextField n,
            JTextField co,
            JTextField de,
            JTextField ca,
            JTextField pr,
            JTextField da,
            JComboBox<Choice> dest
    ) {

        String q = switch (type) {

            case "destinations" ->
                    "SELECT name,country,description FROM destinations WHERE id=" + id;

            case "hotels" ->
                    "SELECT name,destination_id,category,price_per_night FROM hotels WHERE id=" + id;

            default ->
                    "SELECT name,destination_id,duration_days,price_per_person,description FROM packages WHERE id=" + id;
        };

        try (
                Connection c = Database.connect();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery(q)
        ) {

            if (r.next()) {

                n.setText(r.getString(1));

                if (type.equals("destinations")) {

                    co.setText(r.getString(2));

                    de.setText(r.getString(3));

                } else {

                    int did = r.getInt(2);

                    for (int i = 0; i < dest.getItemCount(); i++) {

                        if (dest.getItemAt(i).id == did) {

                            dest.setSelectedIndex(i);

                        }
                    }

                    if (type.equals("hotels")) {

                        ca.setText(r.getString(3));

                        pr.setText(r.getString(4));

                    } else {

                        da.setText(r.getString(3));

                        pr.setText(r.getString(4));

                        de.setText(r.getString(5));
                    }
                }
            }

        } catch (SQLException e) {

            error(e);
        }
    }

    // Load destinations in dropdown
    private void loadDestinations(JComboBox<Choice> combo) {

        try (
                Connection c = Database.connect();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery(
                        "SELECT id,name FROM destinations ORDER BY name"
                )
        ) {

            while (r.next()) {

                combo.addItem(
                        new Choice(r.getInt(1), r.getString(2))
                );
            }

        } catch (SQLException e) {

            error(e);
        }
    }

    private int selectedId(JComboBox<Choice> c) {

        Choice x = (Choice) c.getSelectedItem();

        if (x == null) {

            throw new IllegalArgumentException(
                    "Add a destination first."
            );
        }

        return x.id;
    }

    // Delete record
    private void deleteRecord() {

        int row = table.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this, "Select a record first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);

        if (JOptionPane.showConfirmDialog(
                this,
                "Delete selected record?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {

            return;
        }

        try (
                Connection c = Database.connect();
                PreparedStatement s = c.prepareStatement(
                        "DELETE FROM " + type + " WHERE id=?"
                )
        ) {

            s.setInt(1, id);

            s.executeUpdate();

            load();

        } catch (SQLException e) {

            error(e);
        }
    }

    private String required(JTextField f) {

        String x = f.getText().trim();

        if (x.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill all required fields."
            );
        }

        return x;
    }

    private double number(JTextField f) {

        double x = Double.parseDouble(required(f));

        if (x <= 0) {

            throw new IllegalArgumentException(
                    "Numbers must be greater than zero."
            );
        }

        return x;
    }

    private void error(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private record Choice(int id, String name) {

        public String toString() {
            return name;
        }
    }
}
