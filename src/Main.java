import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class Main {
    private JFrame frame;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTable table;
    private DefaultTableModel tableModel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Database.initialize();
            new Main().createAndShowUI();
        });
    }

    private void createAndShowUI() {
        frame = new JFrame("Task List - SQLite");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        titleField = new JTextField();
        descriptionArea = new JTextArea(4, 20);
        fieldsPanel.add(labeled("Título", titleField));
        fieldsPanel.add(labeled("Descripción", new JScrollPane(descriptionArea)));
        formPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("Agregar");
        JButton updateButton = new JButton("Actualizar");
        JButton deleteButton = new JButton("Eliminar");
        JButton toggleButton = new JButton("Completar/Desmarcar");
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(toggleButton);
        formPanel.add(buttonsPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Título", "Descripción", "Completada"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(table);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formPanel, tableScroll);
        splitPane.setDividerLocation(200);
        frame.getContentPane().add(splitPane);

        addButton.addActionListener(this::onAdd);
        updateButton.addActionListener(this::onUpdate);
        deleteButton.addActionListener(this::onDelete);
        toggleButton.addActionListener(this::onToggle);

        refreshTable();
        frame.setVisible(true);
    }

    private JPanel labeled(String label, Component component) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private void onAdd(ActionEvent e) {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "El título es obligatorio");
            return;
        }
        Database.insertTask(new Task(title, description));
        clearForm();
        refreshTable();
    }

    private void onUpdate(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        boolean completed = (Boolean) tableModel.getValueAt(row, 3);
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "El título es obligatorio");
            return;
        }
        Task task = new Task(id, title, description, completed);
        Database.updateTask(task);
        clearForm();
        refreshTable();
    }

    private void onDelete(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(frame, "¿Eliminar tarea?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Database.deleteTask(id);
            clearForm();
            refreshTable();
        }
    }

    private void onToggle(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        String description = (String) tableModel.getValueAt(row, 2);
        boolean completed = (Boolean) tableModel.getValueAt(row, 3);
        Task task = new Task(id, title, description, !completed);
        Database.updateTask(task);
        refreshTable();
    }

    private void clearForm() {
        titleField.setText("");
        descriptionArea.setText("");
        table.clearSelection();
    }

    private void refreshTable() {
        List<Task> tasks = Database.getAllTasks();
        tableModel.setRowCount(0);
        for (Task task : tasks) {
            tableModel.addRow(new Object[]{task.getId(), task.getTitle(), task.getDescription(), task.isCompleted()});
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    titleField.setText((String) tableModel.getValueAt(row, 1));
                    descriptionArea.setText((String) tableModel.getValueAt(row, 2));
                }
            }
        });
    }
}

