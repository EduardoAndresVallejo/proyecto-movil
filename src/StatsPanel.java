import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

public class StatsPanel extends JPanel {
    private static final Color[] CATEGORY_COLORS = {
        new Color(64, 123, 255),   // Azul
        new Color(52, 199, 89),    // Verde
        new Color(255, 149, 0),    // Naranja
        new Color(255, 59, 48),    // Rojo
        new Color(88, 86, 214),    // Morado
        new Color(255, 204, 0),    // Amarillo
        new Color(255, 45, 85),    // Rosa
        new Color(48, 209, 88),    // Verde lima
    };

    private Map<String, Integer> categoryStats;
    private Map<String, Integer> completionStats;

    public StatsPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 400));
        refreshData();
    }

    public void refreshData() {
        this.categoryStats = Database.getCategoryStats();
        this.completionStats = Database.getCompletionStats();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Dibujar título
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2d.setColor(new Color(28, 28, 30));
        FontMetrics fm = g2d.getFontMetrics();
        String title = "📊 Estadísticas de Tareas";
        int titleX = (width - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 30);

        if (categoryStats == null || categoryStats.isEmpty()) {
            // Mostrar mensaje cuando no hay datos
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2d.setColor(new Color(99, 99, 102));
            String noDataMsg = "No hay tareas para mostrar estadísticas";
            fm = g2d.getFontMetrics();
            int msgX = (width - fm.stringWidth(noDataMsg)) / 2;
            g2d.drawString(noDataMsg, msgX, height / 2);
            g2d.dispose();
            return;
        }

        // Calcular total de tareas
        int totalTasks = categoryStats.values().stream().mapToInt(Integer::intValue).sum();
        if (totalTasks == 0) {
            g2d.dispose();
            return;
        }

        // Dibujar gráfico circular (por categorías)
        int pieSize = Math.min(width / 3, height - 100);
        int pieX = 50;
        int pieY = 60;

        drawPieChart(g2d, pieX, pieY, pieSize, categoryStats, totalTasks, "Tareas por Categoría");

        // Dibujar gráfico de barras (completadas vs pendientes)
        int barChartX = pieX + pieSize + 50;
        int barChartY = pieY;
        int barChartWidth = width - barChartX - 50;
        int barChartHeight = height - barChartY - 50;

        drawBarChart(g2d, barChartX, barChartY, barChartWidth, barChartHeight);

        g2d.dispose();
    }

    private void drawPieChart(Graphics2D g2d, int x, int y, int size, Map<String, Integer> data, int total, String title) {
        // Título del gráfico
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.setColor(new Color(28, 28, 30));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(title, x + (size - fm.stringWidth(title)) / 2, y - 10);

        double startAngle = 0;
        int colorIndex = 0;
        List<String> categories = new ArrayList<>(data.keySet());

        for (String category : categories) {
            int count = data.get(category);
            double angle = (360.0 * count) / total;

            // Dibujar sector
            Color color = CATEGORY_COLORS[colorIndex % CATEGORY_COLORS.length];
            g2d.setColor(color);
            g2d.fill(new Arc2D.Double(x, y, size, size, startAngle, angle, Arc2D.PIE));

            // Dibujar borde
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new Arc2D.Double(x, y, size, size, startAngle, angle, Arc2D.PIE));

            startAngle += angle;
            colorIndex++;
        }

        // Dibujar leyenda
        drawLegend(g2d, x, y + size + 20, categories, data, total);
    }

    private void drawLegend(Graphics2D g2d, int x, int y, List<String> categories, Map<String, Integer> data, int total) {
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        FontMetrics fm = g2d.getFontMetrics();
        int lineHeight = fm.getHeight() + 5;
        int currentY = y;
        int colorIndex = 0;

        for (String category : categories) {
            int count = data.get(category);
            double percentage = (100.0 * count) / total;

            // Dibujar cuadro de color
            Color color = CATEGORY_COLORS[colorIndex % CATEGORY_COLORS.length];
            g2d.setColor(color);
            g2d.fillRect(x, currentY - 10, 15, 10);

            // Dibujar texto
            g2d.setColor(new Color(28, 28, 30));
            String text = String.format("%s: %d (%.1f%%)", category, count, percentage);
            g2d.drawString(text, x + 20, currentY);

            currentY += lineHeight;
            colorIndex++;
        }
    }

    private void drawBarChart(Graphics2D g2d, int x, int y, int width, int height) {
        // Título
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2d.setColor(new Color(28, 28, 30));
        FontMetrics fm = g2d.getFontMetrics();
        String title = "Estado de Tareas por Categoría";
        g2d.drawString(title, x + (width - fm.stringWidth(title)) / 2, y - 10);

        List<String> categories = Database.getCategories();
        if (categories.isEmpty()) return;

        int barWidth = Math.max(30, (width - 100) / categories.size());
        int maxBarHeight = height - 80;

        // Encontrar el valor máximo para escalar
        int maxValue = 0;
        for (String category : categories) {
            int completed = completionStats.getOrDefault(category + "_completed", 0);
            int pending = completionStats.getOrDefault(category + "_pending", 0);
            maxValue = Math.max(maxValue, completed + pending);
        }

        if (maxValue == 0) maxValue = 1; // Evitar división por cero

        // Dibujar ejes
        g2d.setColor(new Color(229, 229, 234));
        g2d.setStroke(new BasicStroke(1));
        // Eje Y
        g2d.drawLine(x + 50, y + 20, x + 50, y + maxBarHeight + 20);
        // Eje X
        g2d.drawLine(x + 50, y + maxBarHeight + 20, x + width - 20, y + maxBarHeight + 20);

        // Dibujar barras
        int currentX = x + 60;
        for (String category : categories) {
            int completed = completionStats.getOrDefault(category + "_completed", 0);
            int pending = completionStats.getOrDefault(category + "_pending", 0);
            int total = completed + pending;

            if (total > 0) {
                int totalBarHeight = (total * maxBarHeight) / maxValue;
                int completedHeight = (completed * totalBarHeight) / total;
                int pendingHeight = totalBarHeight - completedHeight;

                // Barra de pendientes (parte inferior)
                g2d.setColor(new Color(255, 149, 0));
                g2d.fillRect(currentX, y + maxBarHeight + 20 - totalBarHeight, barWidth - 10, pendingHeight);

                // Barra de completadas (parte superior)
                g2d.setColor(new Color(52, 199, 89));
                g2d.fillRect(currentX, y + maxBarHeight + 20 - completedHeight, barWidth - 10, completedHeight);

                // Borde
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRect(currentX, y + maxBarHeight + 20 - totalBarHeight, barWidth - 10, totalBarHeight);
            }

            // Etiqueta de categoría
            g2d.setColor(new Color(28, 28, 30));
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            fm = g2d.getFontMetrics();
            String shortCategory = category.length() > 8 ? category.substring(0, 8) + "..." : category;
            int textX = currentX + (barWidth - 10 - fm.stringWidth(shortCategory)) / 2;
            g2d.drawString(shortCategory, textX, y + maxBarHeight + 35);

            currentX += barWidth;
        }

        // Leyenda del gráfico de barras
        drawBarChartLegend(g2d, x + width - 150, y + 20);
    }

    private void drawBarChartLegend(Graphics2D g2d, int x, int y) {
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Completadas
        g2d.setColor(new Color(52, 199, 89));
        g2d.fillRect(x, y, 15, 10);
        g2d.setColor(new Color(28, 28, 30));
        g2d.drawString("Completadas", x + 20, y + 9);

        // Pendientes
        g2d.setColor(new Color(255, 149, 0));
        g2d.fillRect(x, y + 20, 15, 10);
        g2d.setColor(new Color(28, 28, 30));
        g2d.drawString("Pendientes", x + 20, y + 29);
    }
}
