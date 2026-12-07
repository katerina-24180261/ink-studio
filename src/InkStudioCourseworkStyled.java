
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class InkStudioCourseworkStyled {

    private final String connectionUrl =
            "jdbc:sqlserver://127.0.0.1:1433;"
            + "databaseName=InkStudioDB;"
            + "encrypt=true;"
            + "trustServerCertificate=true;"
            + "user=katerina_schiessl;"
            + "password=PASS;";

    private final Color background = new Color(35, 31, 34);
    private final Color panelColor = new Color(48, 42, 46);
    private final Color alternateRow = new Color(58, 50, 55);
    private final Color burgundy = new Color(125, 53, 77);
    private final Color cream = new Color(245, 235, 228);
    private final Color muted = new Color(190, 174, 178);

    private JTable table;
    private JScrollPane scrollPane;

    public JMenuBar createMenuBar() {

        JMenuBar menuBar = new JMenuBar();

        menuBar.setBackground(background);
        menuBar.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        );

        JMenu fileMenu = new JMenu("File");
        JMenu dataMenu = new JMenu("Data");

        fileMenu.setForeground(cream);
        dataMenu.setForeground(cream);

        JMenuItem exitItem = new JMenuItem("Exit");
        JMenuItem createItem = new JMenuItem("Create new");
        JMenuItem deleteItem = new JMenuItem("Delete row");
        JMenuItem refreshItem = new JMenuItem("Refresh table");

        JMenuItem[] items = {
                exitItem, createItem, deleteItem, refreshItem
        };

        for (JMenuItem item : items) {
            item.setBackground(background);
            item.setForeground(cream);
            item.setFont(new Font("SansSerif", Font.PLAIN, 13));
        }

        exitItem.addActionListener(e -> System.exit(0));
        createItem.addActionListener(e -> createNew());
        deleteItem.addActionListener(e -> deleteRow());
        refreshItem.addActionListener(e -> refreshTable());

        fileMenu.add(exitItem);

        dataMenu.add(createItem);
        dataMenu.add(deleteItem);
        dataMenu.add(refreshItem);

        menuBar.add(fileMenu);
        menuBar.add(dataMenu);

        return menuBar;
    }

    public JPanel createContentPane() {

        JPanel contentPane =
                new JPanel(new BorderLayout(0, 18));

        contentPane.setBackground(background);
        contentPane.setBorder(
                BorderFactory.createEmptyBorder(22, 25, 20, 25)
        );

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(background);

        JPanel titlePanel = new JPanel(
                new java.awt.GridLayout(2, 1)
        );

        titlePanel.setBackground(background);

        JLabel title = new JLabel("INK STUDIO");
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(cream);

        JLabel subtitle = new JLabel("APPOINTMENT MANAGEMENT");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(muted);

        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        contentPane.add(header, BorderLayout.NORTH);

        table = new JTable(selectData());

        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setForeground(cream);
        table.setBackground(panelColor);
        table.setGridColor(new Color(75, 63, 69));
        table.setSelectionBackground(burgundy);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        table.getTableHeader().setBackground(burgundy);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(
                new Dimension(100, 42)
        );
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                Component cell =
                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                if (isSelected) {
                    cell.setBackground(burgundy);
                    cell.setForeground(Color.WHITE);
                } else {
                    cell.setBackground(
                            row % 2 == 0 ? panelColor : alternateRow
                    );
                    cell.setForeground(cream);
                }

                setBorder(
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                );

                return cell;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(renderer);
        }

        scrollPane = new JScrollPane(table);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(85, 65, 75)
                )
        );
        scrollPane.getViewport().setBackground(panelColor);

        contentPane.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 5)
        );

        actions.setBackground(background);

        JButton createButton = new JButton("+ New appointment");
        JButton deleteButton = new JButton("Delete selected");
        JButton refreshButton = new JButton("Refresh");

        styleButton(createButton, burgundy, Color.WHITE);
        styleButton(deleteButton, panelColor, cream);
        styleButton(refreshButton, panelColor, cream);

        createButton.addActionListener(e -> createNew());
        deleteButton.addActionListener(e -> deleteRow());
        refreshButton.addActionListener(e -> refreshTable());

        actions.add(refreshButton);
        actions.add(deleteButton);
        actions.add(createButton);

        contentPane.add(actions, BorderLayout.SOUTH);

        return contentPane;
    }

    private void styleButton(
            JButton button,
            Color buttonColor,
            Color textColor) {

        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(buttonColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        );

        button.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );
    }

    private DefaultTableModel selectData() {

        Vector<String> columnNames = new Vector<>();

        columnNames.add("ID");
        columnNames.add("Client");
        columnNames.add("Artist");
        columnNames.add("Tattoo Description");
        columnNames.add("Price");
        columnNames.add("Appointment Date");

        Vector<Vector<Object>> data = new Vector<>();

        try (
                Connection conn =
                        DriverManager.getConnection(connectionUrl);

                Statement stmt = conn.createStatement();

                ResultSet rset = stmt.executeQuery(
                        "SELECT * FROM Appointments ORDER BY id"
                )
        ) {

            while (rset.next()) {

                Vector<Object> currentRow = new Vector<>();

                currentRow.add(rset.getInt("id"));
                currentRow.add(rset.getString("clientName"));
                currentRow.add(rset.getString("artistName"));
                currentRow.add(rset.getString("tattooDescription"));
                currentRow.add(rset.getBigDecimal("price"));
                currentRow.add(rset.getDate("appointmentDate"));

                data.add(currentRow);
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    "Database error:\n" + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return new DefaultTableModel(data, columnNames) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {

        JFrame frame = new JFrame("Create New Appointment");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setBackground(background);

        JPanel form = new JPanel(new GridBagLayout());

        form.setBackground(background);
        form.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField tfClient = new JTextField(20);
        JTextField tfArtist = new JTextField(20);
        JTextField tfDescription = new JTextField(20);
        JTextField tfPrice = new JTextField(20);
        JTextField tfDate = new JTextField(20);

        JTextField[] fields = {
                tfClient, tfArtist, tfDescription, tfPrice, tfDate
        };

        String[] labels = {
                "Client name:",
                "Artist name:",
                "Tattoo description:",
                "Price:",
                "Appointment date (YYYY-MM-DD):"
        };

        for (int i = 0; i < labels.length; i++) {

            JLabel label = new JLabel(labels[i]);

            label.setForeground(cream);
            label.setFont(new Font("SansSerif", Font.BOLD, 13));

            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;

            form.add(label, gbc);

            fields[i].setFont(
                    new Font("SansSerif", Font.PLAIN, 13)
            );

            fields[i].setPreferredSize(
                    new Dimension(220, 32)
            );

            gbc.gridx = 1;
            gbc.weightx = 1;

            form.add(fields[i], gbc);
        }

        JButton createButton =
                new JButton("Create appointment");

        styleButton(createButton, burgundy, Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        gbc.weightx = 1;

        form.add(createButton, gbc);

        createButton.addActionListener(e -> {

            try {

                String client = tfClient.getText().trim();
                String artist = tfArtist.getText().trim();
                String description = tfDescription.getText().trim();

                if (client.isEmpty()
                        || artist.isEmpty()
                        || description.isEmpty()
                        || tfPrice.getText().trim().isEmpty()
                        || tfDate.getText().trim().isEmpty()) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Please fill in all fields."
                    );

                    return;
                }

                BigDecimal price =
                        new BigDecimal(tfPrice.getText().trim());

                if (price.compareTo(BigDecimal.ZERO) < 0) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Price cannot be negative."
                    );

                    return;
                }

                Date appointmentDate =
                        Date.valueOf(tfDate.getText().trim());

                if (insertData(
                        client,
                        artist,
                        description,
                        price,
                        appointmentDate)) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Appointment created successfully!"
                    );

                    refreshTable();
                    frame.dispose();
                }

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        frame,
                        "Please enter a valid price and date.\n"
                        + "Date format: YYYY-MM-DD"
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        frame,
                        ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        frame.setContentPane(form);
        frame.pack();
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private boolean insertData(
            String client,
            String artist,
            String description,
            BigDecimal price,
            Date appointmentDate) {

        String sqlInsert =
                "INSERT INTO Appointments "
                + "(clientName, artistName, tattooDescription, "
                + "price, appointmentDate) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conn =
                        DriverManager.getConnection(connectionUrl);

                PreparedStatement pstmt =
                        conn.prepareStatement(sqlInsert)
        ) {

            pstmt.setString(1, client);
            pstmt.setString(2, artist);
            pstmt.setString(3, description);
            pstmt.setBigDecimal(4, price);
            pstmt.setDate(5, appointmentDate);

            pstmt.executeUpdate();

            return true;

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    "Could not create appointment:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    private void deleteRow() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    null,
                    "Please select an appointment first."
            );

            return;
        }

        row = table.convertRowIndexToModel(row);

        int id = Integer.parseInt(
                table.getModel().getValueAt(row, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
                null,
                "Are you sure you want to delete this appointment?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (
                Connection conn =
                        DriverManager.getConnection(connectionUrl);

                PreparedStatement pstmt =
                        conn.prepareStatement(
                                "DELETE FROM Appointments WHERE id = ?"
                        )
        ) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();

            refreshTable();

            JOptionPane.showMessageDialog(
                    null,
                    "Appointment deleted successfully!"
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    "Could not delete appointment:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static void createAndShowGUI() {

        try {

            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName()
            );

        } catch (Exception ex) {

            System.out.println(
                    "Could not set application appearance."
            );
        }

        InkStudioCourseworkStyled demo = new InkStudioCourseworkStyled();

        JFrame frame = new JFrame("Ink Studio | Katerina Schiessl | FN: 24180261 | Tattoo Studio Appointment Management");
        
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        frame.setSize(1000, 600);
        frame.setMinimumSize(new Dimension(800, 450));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(new Runnable() {

            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }
}
