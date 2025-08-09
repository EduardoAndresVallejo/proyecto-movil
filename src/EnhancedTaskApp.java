import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class EnhancedTaskApp {
    // Colores modernos
    private static final Color PRIMARY_COLOR = new Color(64, 123, 255);
    private static final Color SUCCESS_COLOR = new Color(52, 199, 89);
    private static final Color DANGER_COLOR = new Color(255, 59, 48);
    private static final Color WARNING_COLOR = new Color(255, 149, 0);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 229, 234);
    private static final Color TEXT_PRIMARY = new Color(28, 28, 30);
    private static final Color TEXT_SECONDARY = new Color(99, 99, 102);

    private JFrame frame;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> categoryComboBox;
    private JComboBox<String> filterComboBox;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JLabel statsLabel;
    private StatsPanel statsPanel;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Database.initialize();
            new EnhancedTaskApp().createAndShowUI();
        });
    }

    private void createAndShowUI() {
        frame = new JFrame("📋 Administrador de tareas Pro - Mejorado");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1300, 800);
        frame.setLocationRelativeTo(null);
        frame.setBackground(BACKGROUND_COLOR);

        // Panel principal con bordes
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Contenido central con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BACKGROUND_COLOR);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Panel de gestión de tareas
        JPanel tasksPanel = new JPanel(new BorderLayout(20, 0));
        tasksPanel.setBackground(BACKGROUND_COLOR);

        JPanel formPanel = createFormPanel();
        formPanel.setPreferredSize(new Dimension(380, 0));

        JPanel tablePanel = createTablePanel();

        tasksPanel.add(formPanel, BorderLayout.WEST);
        tasksPanel.add(tablePanel, BorderLayout.CENTER);

        // Panel de estadísticas
        statsPanel = new StatsPanel();
        JScrollPane statsScrollPane = new JScrollPane(statsPanel);
        statsScrollPane.setBackground(BACKGROUND_COLOR);
        statsScrollPane.setBorder(null);

        tabbedPane.addTab("📋 Gestión de Tareas", tasksPanel);
        tabbedPane.addTab("📊 Estadísticas", statsScrollPane);

        // Listener para actualizar estadísticas al cambiar de pestaña
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                statsPanel.refreshData();
            }
        });

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = createFooterPanel();
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        frame.add(mainPanel);
        updateComboBoxes();
        refreshTable();
        updateStats();
        frame.setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("📋 Administrador de tareas Pro - Mejorado");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Gestiona tareas con categorías y estadísticas avanzadas");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5));
        headerPanel.add(subtitleLabel);

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel formTitle = createSectionLabel("✨ Crear Nueva Tarea");
        formPanel.add(formTitle);
        formPanel.add(Box.createVerticalStrut(20));

        // Campo título
        JLabel titleLabel = createFieldLabel("Título:");
        formPanel.add(titleLabel);
        formPanel.add(Box.createVerticalStrut(5));
        titleField = createStyledTextField();
        titleField.setToolTipText("Ingresa el título de la tarea");
        formPanel.add(titleField);
        formPanel.add(Box.createVerticalStrut(15));

        // Campo descripción
        JLabel descLabel = createFieldLabel("Descripción:");
        formPanel.add(descLabel);
        formPanel.add(Box.createVerticalStrut(5));
        descriptionArea = createStyledTextArea();
        descriptionArea.setToolTipText("Descripción detallada de la tarea");
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setPreferredSize(new Dimension(0, 80));
        descScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        formPanel.add(descScroll);
        formPanel.add(Box.createVerticalStrut(15));

        // Campo categoría
        JLabel categoryLabel = createFieldLabel("Categoría:");
        formPanel.add(categoryLabel);
        formPanel.add(Box.createVerticalStrut(5));
        categoryComboBox = createStyledComboBox();
        categoryComboBox.setEditable(true);
        categoryComboBox.setToolTipText("Selecciona o escribe una categoría");
        formPanel.add(categoryComboBox);
        formPanel.add(Box.createVerticalStrut(20));

        // Botones
        JPanel buttonPanel = createButtonPanel();
        formPanel.add(buttonPanel);

        return formPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);

        JButton addBtn = createStyledButton("➕ Agregar", PRIMARY_COLOR);
        addBtn.addActionListener(this::onAdd);

        JButton updateBtn = createStyledButton("✏️ Actualizar", WARNING_COLOR);
        updateBtn.addActionListener(this::onUpdate);

        JButton clearBtn = createStyledButton("🗑️ Limpiar", TEXT_SECONDARY);
        clearBtn.addActionListener(e -> clearForm());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(clearBtn);

        return buttonPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(CARD_COLOR);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            new EmptyBorder(20, 20, 20, 20)
        ));

        // Header con filtros
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setBackground(CARD_COLOR);

        JLabel tableTitle = createSectionLabel("📝 Lista de Tareas");
        tableHeader.add(tableTitle, BorderLayout.WEST);

        // Panel de filtros
        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtersPanel.setBackground(CARD_COLOR);
        
        JLabel filterLabel = createFieldLabel("Filtrar:");
        filterComboBox = createStyledComboBox();
        filterComboBox.addActionListener(e -> filterTasks());
        
        filtersPanel.add(filterLabel);
        filtersPanel.add(filterComboBox);
        
        tableHeader.add(filtersPanel, BorderLayout.CENTER);

        // Controles
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controlsPanel.setBackground(CARD_COLOR);

        JButton deleteBtn = createStyledButton("🗑️ Eliminar", DANGER_COLOR);
        deleteBtn.addActionListener(this::onDelete);

        JButton toggleBtn = createStyledButton("✅ Cambiar Estado", SUCCESS_COLOR);
        toggleBtn.addActionListener(this::onToggle);

        JButton refreshBtn = createStyledButton("🔄 Actualizar", TEXT_SECONDARY);
        refreshBtn.addActionListener(e -> {
            updateComboBoxes();
            refreshTable();
            updateStats();
        });

        controlsPanel.add(deleteBtn);
        controlsPanel.add(toggleBtn);
        controlsPanel.add(refreshBtn);

        tableHeader.add(controlsPanel, BorderLayout.EAST);
        tablePanel.add(tableHeader, BorderLayout.NORTH);

        // Tabla
        createTable();
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void createTable() {
        String[] columns = {"ID", "Título", "Descripción", "Categoría", "Estado", "Fecha"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), PRIMARY_COLOR.getBlue(), 30));
        table.setSelectionForeground(TEXT_PRIMARY);

        // Configurar columnas
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);

        // Renderers personalizados
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new CategoryCellRenderer());

        // Header personalizado
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(BACKGROUND_COLOR);
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        // Listener para selección
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    titleField.setText((String) tableModel.getValueAt(row, 1));
                    descriptionArea.setText((String) tableModel.getValueAt(row, 2));
                    String category = (String) tableModel.getValueAt(row, 3);
                    categoryComboBox.setSelectedItem(category != null ? category : "General");
                }
            }
        });

        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != -1) {
                    table.setToolTipText("Clic para seleccionar la tarea");
                }
            }
        });
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(BACKGROUND_COLOR);
        footerPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        statusLabel = new JLabel("Listo");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SECONDARY);

        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsLabel.setForeground(TEXT_PRIMARY);

        JLabel timeLabel = new JLabel("Última actualización: " + 
            new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(TEXT_SECONDARY);

        footerPanel.add(statusLabel, BorderLayout.WEST);
        footerPanel.add(statsLabel, BorderLayout.CENTER);
        footerPanel.add(timeLabel, BorderLayout.EAST);

        return footerPanel;
    }

    // Métodos auxiliares para crear componentes estilizados
    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(0, 35));
        return field;
    }

    private JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea(3, 20);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 12, 8, 12));
        return area;
    }

    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> comboBox = new JComboBox<>();
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        comboBox.setPreferredSize(new Dimension(0, 35));
        comboBox.setBackground(Color.WHITE);
        return comboBox;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    // Métodos de funcionalidad
    private void updateComboBoxes() {
        List<String> categories = Database.getCategories();
        
        // Actualizar combobox de categorías
        categoryComboBox.removeAllItems();
        categoryComboBox.addItem("General");
        categoryComboBox.addItem("Trabajo");
        categoryComboBox.addItem("Personal");
        categoryComboBox.addItem("Urgente");
        categoryComboBox.addItem("Estudio");
        for (String category : categories) {
            if (!isDefaultCategory(category)) {
                categoryComboBox.addItem(category);
            }
        }
        
        // Actualizar combobox de filtros
        filterComboBox.removeAllItems();
        filterComboBox.addItem("Todas las categorías");
        for (String category : categories) {
            filterComboBox.addItem(category);
        }
        filterComboBox.addItem("Solo completadas");
        filterComboBox.addItem("Solo pendientes");
    }

    private boolean isDefaultCategory(String category) {
        return category.equals("General") || category.equals("Trabajo") || 
               category.equals("Personal") || category.equals("Urgente") || 
               category.equals("Estudio");
    }

    private void filterTasks() {
        String selectedFilter = (String) filterComboBox.getSelectedItem();
        if (selectedFilter == null || selectedFilter.equals("Todas las categorías")) {
            refreshTable();
            return;
        }
        
        List<Task> allTasks = Database.getAllTasks();
        tableModel.setRowCount(0);
        
        for (Task task : allTasks) {
            boolean shouldInclude = false;
            
            if (selectedFilter.equals("Solo completadas")) {
                shouldInclude = task.isCompleted();
            } else if (selectedFilter.equals("Solo pendientes")) {
                shouldInclude = !task.isCompleted();
            } else {
                shouldInclude = task.getCategory().equals(selectedFilter);
            }
            
            if (shouldInclude) {
                String dateStr = task.getCreatedDate() != null ? 
                    task.getCreatedDate().substring(0, 10) : 
                    new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                
                tableModel.addRow(new Object[]{
                    task.getId(), 
                    task.getTitle(), 
                    task.getDescription(), 
                    task.getCategory(),
                    task.isCompleted(),
                    dateStr
                });
            }
        }
        updateStats();
    }

    private void onAdd(ActionEvent e) {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        
        if (title.isEmpty()) {
            showStyledMessage("El título es obligatorio", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (category == null || category.trim().isEmpty()) {
            category = "General";
        }
        
        Task task = new Task(title, description, category.trim());
        Database.insertTask(task);
        clearForm();
        updateComboBoxes();
        refreshTable();
        updateStats();
        updateStatus("Tarea agregada correctamente", SUCCESS_COLOR);
    }

    private void onUpdate(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showStyledMessage("Selecciona una tarea para actualizar", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        boolean completed = (Boolean) tableModel.getValueAt(row, 4);
        
        if (title.isEmpty()) {
            showStyledMessage("El título es obligatorio", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (category == null || category.trim().isEmpty()) {
            category = "General";
        }
        
        // Buscar la tarea original para obtener la fecha
        List<Task> allTasks = Database.getAllTasks();
        Task originalTask = allTasks.stream()
            .filter(t -> t.getId().equals(id))
            .findFirst()
            .orElse(null);
        
        if (originalTask != null) {
            Task task = new Task(id, title, description, completed, category.trim(), originalTask.getCreatedDate());
            Database.updateTask(task);
            clearForm();
            updateComboBoxes();
            refreshTable();
            updateStats();
            updateStatus("Tarea actualizada correctamente", SUCCESS_COLOR);
        }
    }

    private void onDelete(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showStyledMessage("Selecciona una tarea para eliminar", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(frame, 
            "¿Estás seguro de que deseas eliminar esta tarea?", 
            "Confirmar eliminación", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (confirm == JOptionPane.YES_OPTION) {
            Database.deleteTask(id);
            clearForm();
            updateComboBoxes();
            refreshTable();
            updateStats();
            updateStatus("Tarea eliminada correctamente", DANGER_COLOR);
        }
    }

    private void onToggle(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showStyledMessage("Selecciona una tarea para cambiar su estado", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        String description = (String) tableModel.getValueAt(row, 2);
        String category = (String) tableModel.getValueAt(row, 3);
        boolean completed = (Boolean) tableModel.getValueAt(row, 4);
        
        // Buscar la tarea original para obtener la fecha
        List<Task> allTasks = Database.getAllTasks();
        Task originalTask = allTasks.stream()
            .filter(t -> t.getId().equals(id))
            .findFirst()
            .orElse(null);
        
        if (originalTask != null) {
            Task task = new Task(id, title, description, !completed, category, originalTask.getCreatedDate());
            Database.updateTask(task);
            refreshTable();
            updateStats();
            updateStatus(completed ? "Tarea marcada como pendiente" : "Tarea marcada como completada", SUCCESS_COLOR);
        }
    }

    private void clearForm() {
        titleField.setText("");
        descriptionArea.setText("");
        categoryComboBox.setSelectedItem("General");
        table.clearSelection();
    }

    private void refreshTable() {
        List<Task> tasks = Database.getAllTasks();
        tableModel.setRowCount(0);
        
        for (Task task : tasks) {
            String dateStr = task.getCreatedDate() != null ? 
                task.getCreatedDate().substring(0, 10) : 
                new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            
            tableModel.addRow(new Object[]{
                task.getId(), 
                task.getTitle(), 
                task.getDescription(), 
                task.getCategory(),
                task.isCompleted(),
                dateStr
            });
        }
    }

    private void updateStats() {
        int total = tableModel.getRowCount();
        int completed = 0;
        
        for (int i = 0; i < total; i++) {
            if ((Boolean) tableModel.getValueAt(i, 4)) {
                completed++;
            }
        }
        
        int pending = total - completed;
        statsLabel.setText(String.format("📊 Total: %d | ✅ Completadas: %d | ⏳ Pendientes: %d", 
            total, completed, pending));
    }

    private void updateStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
        
        Timer timer = new Timer(3000, e -> statusLabel.setForeground(TEXT_SECONDARY));
        timer.setRepeats(false);
        timer.start();
    }

    private void showStyledMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(frame, message, title, messageType);
    }

    // Renderers personalizados
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value instanceof Boolean) {
                boolean completed = (Boolean) value;
                if (completed) {
                    setText("✅ Completada");
                    setForeground(SUCCESS_COLOR);
                } else {
                    setText("⏳ Pendiente");
                    setForeground(WARNING_COLOR);
                }
                setFont(new Font("Segoe UI", Font.BOLD, 11));
            }
            
            if (!isSelected) {
                setBackground(Color.WHITE);
            }
            
            return c;
        }
    }

    private static class CategoryCellRenderer extends DefaultTableCellRenderer {
        private static final Color[] CATEGORY_COLORS = {
            new Color(64, 123, 255),   // Azul
            new Color(52, 199, 89),    // Verde
            new Color(255, 149, 0),    // Naranja
            new Color(255, 59, 48),    // Rojo
            new Color(88, 86, 214),    // Morado
            new Color(255, 204, 0),    // Amarillo
        };

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, 
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value instanceof String) {
                String category = (String) value;
                setText("🏷️ " + category);
                
                int colorIndex = Math.abs(category.hashCode()) % CATEGORY_COLORS.length;
                setForeground(CATEGORY_COLORS[colorIndex]);
                setFont(new Font("Segoe UI", Font.BOLD, 11));
            }
            
            if (!isSelected) {
                setBackground(Color.WHITE);
            }
            
            return c;
        }
    }
}
