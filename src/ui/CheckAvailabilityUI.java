package ui;

import dao.TrainDAO;
import models.Train;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CheckAvailabilityUI {

    private final TrainDAO trainDAO = new TrainDAO();

    public void show() {
        JFrame frame = new JFrame("Check Ticket Availability");
        frame.setSize(700, 480);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel sourceLabel = new JLabel("Source:");
        sourceLabel.setBounds(30, 30, 80, 25);
        frame.add(sourceLabel);

        JTextField sourceField = new JTextField();
        sourceField.setBounds(120, 30, 200, 25);
        frame.add(sourceField);

        JLabel destLabel = new JLabel("Destination:");
        destLabel.setBounds(30, 70, 80, 25);
        frame.add(destLabel);

        JTextField destField = new JTextField();
        destField.setBounds(120, 70, 200, 25);
        frame.add(destField);

        JButton checkBtn = new JButton("Check Trains");
        checkBtn.setBounds(120, 110, 140, 30);
        frame.add(checkBtn);

        String[] columnNames = {
                "Train ID", "Train Name", "From", "To", "Departure", "Arrival"
        };

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(22);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 160, 630, 250);
        frame.add(scrollPane);

        checkBtn.addActionListener(e -> {
            String source = sourceField.getText().trim();
            String dest = destField.getText().trim();

            if (source.isEmpty() || dest.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter both source and destination.");
                return;
            }

            model.setRowCount(0); 

            try {
                List<Train> trains = trainDAO.findByRoute(source, dest);
                if (trains.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "No trains found for the given route.");
                } else {
                    for (Train train : trains) {
                        model.addRow(new Object[]{
                                train.getId(),
                                train.getName(),
                                train.getSource(),
                                train.getDestination(),
                                train.getDepartureTime(),
                                train.getArrivalTime()
                        });
                    }
                    autoResizeColumns(table); 
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error fetching trains: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }

    private void autoResizeColumns(JTable table) {
        for (int column = 0; column < table.getColumnCount(); column++) {
            int width = 75; 
            for (int row = 0; row < table.getRowCount(); row++) {
                TableCellRenderer renderer = table.getCellRenderer(row, column);
                Component comp = table.prepareRenderer(renderer, row, column);
                width = Math.max(comp.getPreferredSize().width + 10, width);
            }
        
            TableCellRenderer headerRenderer = table.getTableHeader().getDefaultRenderer();
            Component headerComp = headerRenderer.getTableCellRendererComponent(
                    table, table.getColumnModel().getColumn(column).getHeaderValue(), false, false, 0, column);
            width = Math.max(width, headerComp.getPreferredSize().width + 10);

            table.getColumnModel().getColumn(column).setPreferredWidth(width);
        }
    }

    // For quick manual testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CheckAvailabilityUI().show());
    }
}
