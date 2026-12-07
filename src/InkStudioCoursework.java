
import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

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
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class InkStudioCoursework {

    JScrollPane scrollPane;
    JTable table;

    String connectionUrl =
            "jdbc:sqlserver://127.0.0.1:1433;"
            + "DatabaseName=InkStudioDB;"
            + "encrypt=true;"
            + "trustServerCertificate=true;"
            + "user=katerina_schiessl;"
            + "password=PASS;";

    public JMenuBar createMenuBar() {

        JMenuBar menuBar;
        JMenu menu;
        JMenuItem menuItem;

        menuBar = new JMenuBar();

        menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        menuItem = new JMenuItem("Exit", KeyEvent.VK_X);

        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        menu.add(menuItem);
        menuBar.add(menu);

        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);

        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });

        menu.add(menuItem);

        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);

        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });

        menu.add(menuItem);

        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);

        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });

        menu.add(menuItem);
        menuBar.add(menu);

        return menuBar;
    }

    public Container createContentPane() {

        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());

        table.setPreferredScrollableViewportSize(
                new Dimension(700, 200));

        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        scrollPane = new JScrollPane(table);

        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    private TableModel selectData() {

        try (
            Connection conn =
                    DriverManager.getConnection(connectionUrl);

            Statement stmt = conn.createStatement()
        ) {

            String strSelect =
                    "SELECT * FROM Appointments ORDER BY id";

            ResultSet rset = stmt.executeQuery(strSelect);

            Vector<String> columnNames = new Vector<>();

            columnNames.add("ID");
            columnNames.add("Client");
            columnNames.add("Artist");
            columnNames.add("Tattoo Description");
            columnNames.add("Price");
            columnNames.add("Appointment Date");

            Vector<Vector<Object>> data = new Vector<>();

            while (rset.next()) {

                int id = rset.getInt("id");
                String clientName = rset.getString("clientName");
                String artistName = rset.getString("artistName");
                String description =
                        rset.getString("tattooDescription");
                BigDecimal price = rset.getBigDecimal("price");
                Date appointmentDate =
                        rset.getDate("appointmentDate");

                Vector<Object> currentRow = new Vector<>();

                currentRow.add(id);
                currentRow.add(clientName);
                currentRow.add(artistName);
                currentRow.add(description);
                currentRow.add(price);
                currentRow.add(appointmentDate);

                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    null,
                    ex.toString()
            );
        }

        return new DefaultTableModel();
    }

    private void refreshTable() {

        table.setModel(selectData());
    }

    private void createNew() {

        JFrame frame = new JFrame("Create new appointment");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel contentPane = new JPanel(new FlowLayout());

        contentPane.add(new JLabel("Client:"));

        JTextField tfClient = new JTextField(20);
        contentPane.add(tfClient);

        contentPane.add(new JLabel("Artist:"));

        JTextField tfArtist = new JTextField(20);
        contentPane.add(tfArtist);

        contentPane.add(new JLabel("Tattoo description:"));

        JTextField tfDescription = new JTextField(20);
        contentPane.add(tfDescription);

        contentPane.add(new JLabel("Price:"));

        JTextField tfPrice = new JTextField(10);
        contentPane.add(tfPrice);

        contentPane.add(new JLabel("Appointment date (YYYY-MM-DD):"));

        JTextField tfDate = new JTextField(10);
        contentPane.add(tfDate);

        Button bInsert = new Button("Create appointment");

        bInsert.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {

                try {

                    String client = tfClient.getText().trim();
                    String artist = tfArtist.getText().trim();
                    String description =
                            tfDescription.getText().trim();

                    BigDecimal price =
                            new BigDecimal(tfPrice.getText().trim());

                    Date appointmentDate =
                            Date.valueOf(tfDate.getText().trim());

                    if (client.isEmpty()
                            || artist.isEmpty()
                            || description.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                frame,
                                "Please fill in all fields."
                        );

                        return;
                    }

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

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            frame,
                            "Invalid input. Check the price and date format.\n"
                            + ex.getMessage()
                    );
                }
            }
        });

        contentPane.add(bInsert);

        frame.setContentPane(contentPane);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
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
                "Confirm deletion",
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
                            "DELETE FROM Appointments WHERE id = ?")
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
                    ex.toString()
            );
        }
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
                    ex.toString()
            );
        }

        return false;
    }

    private static void createAndShowGUI() {

        JFrame frame = new JFrame("Ink Studio | Katerina Schiessl | FN: 24180261 | Appointment Management");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        InkStudioCoursework demo = new InkStudioCoursework();

        frame.setJMenuBar(demo.createMenuBar());

        frame.setContentPane(demo.createContentPane());

        frame.pack();

        frame.setSize(850, 400);
        frame.setLocationRelativeTo(null);

        frame.setVisible(true);
    }

    public static void main(String[] args) {

        javax.swing.SwingUtilities.invokeLater(new Runnable() {

            public void run() {
                createAndShowGUI();
            }
        });
    }
}
