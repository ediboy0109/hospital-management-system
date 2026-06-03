package view;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class HomePanel extends JPanel {

    // Premium color palette
    private static final Color BG              = new Color(15, 23, 42);      // Deep dark slate
    private static final Color CARD_BG         = new Color(30, 41, 59);      // Lighter slate
    private static final Color ACCENT_PRIMARY  = new Color(59, 130, 246);    // Sky blue
    private static final Color ACCENT_SECONDARY= new Color(34, 197, 94);     // Emerald green
    private static final Color TEXT_PRIMARY    = new Color(241, 245, 249);   // Almost white
    private static final Color TEXT_SECONDARY  = new Color(148, 163, 184);   // Muted blue-gray
    private static final Color BORDER_COLOR    = new Color(51, 65, 85);      // Subtle borders
    private static final Color HOVER_BG        = new Color(51, 65, 85);      // Hover state
    private static final Color SUCCESS_COLOR   = new Color(34, 197, 94);     // Green accent
    private static final Color WARNING_COLOR   = new Color(251, 146, 60);    // Orange accent
    private static final Color DANGER_COLOR    = new Color(239, 68, 68);     // Red accent

    private static final Font TITLE_FONT       = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font HEADER_FONT      = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font LABEL_FONT       = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font STAT_FONT        = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font SMALL_FONT       = new Font("Segoe UI", Font.PLAIN, 11);

    public HomePanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(buildContent(), BorderLayout.CENTER);

        add(main);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setPreferredSize(new Dimension(0, 80));

        JPanel leftSection = new JPanel(new BorderLayout());
        leftSection.setBackground(BG);

        JLabel titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Welcome back! Here's your hospital overview");
        subtitleLabel.setFont(LABEL_FONT);
        subtitleLabel.setForeground(TEXT_SECONDARY);

        JPanel titlePanel = new JPanel(new BorderLayout(0, 8));
        titlePanel.setBackground(BG);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);

        leftSection.add(titlePanel, BorderLayout.WEST);
        header.add(leftSection, BorderLayout.CENTER);

        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);

        // Quick stats row
        content.add(buildStatsRow());
        content.add(Box.createVerticalStrut(20));

        // Module grid
        content.add(buildModuleGrid());

        return content;
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setBackground(BG);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        row.add(createStatCard("Active Patients", "1,247", SUCCESS_COLOR, "📊"));
        row.add(createStatCard("Appointments Today", "24", ACCENT_PRIMARY, "📅"));
        row.add(createStatCard("Available Doctors", "18", WARNING_COLOR, "👨‍⚕️"));
        row.add(createStatCard("Revenue (Today)", "₹45,230", DANGER_COLOR, "💰"));

        return row;
    }

    private JPanel createStatCard(String label, String value, Color accentColor, String icon) {
        JPanel card = new RoundedPanel(8, CARD_BG);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(BORDER_COLOR, 1, 8),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JPanel iconPanel = new JPanel();
        iconPanel.setBackground(CARD_BG);
        iconPanel.setPreferredSize(new Dimension(50, 50));
        iconPanel.setLayout(new GridBagLayout());
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        iconPanel.add(iconLabel);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(CARD_BG);

        JLabel labelText = new JLabel(label);
        labelText.setFont(LABEL_FONT);
        labelText.setForeground(TEXT_SECONDARY);
        labelText.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueText = new JLabel(value);
        valueText.setFont(STAT_FONT);
        valueText.setForeground(accentColor);
        valueText.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(labelText);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(valueText);

        card.add(iconPanel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildModuleGrid() {
        JPanel grid = new JPanel(new GridLayout(3, 3, 16, 16));
        grid.setBackground(BG);

        String[][] modules = {
            {"Dashboard", "📊", "#3B82F6"},
            {"Patients", "👥", "#06B6D4"},
            {"Doctors", "👨‍⚕️", "#8B5CF6"},
            {"Appointments", "📅", "#EC4899"},
            {"Prescriptions", "💊", "#F59E0B"},
            {"Billing", "💳", "#10B981"},
            {"Reports", "📈", "#6366F1"},
            {"Medical Store", "🏥", "#EF4444"},
            {"Settings", "⚙️", "#6B7280"}
        };

        for (String[] module : modules) {
            grid.add(createModuleCard(module[0], module[1]));
        }

        return grid;
    }

    private JPanel createModuleCard(String title, String icon) {
        JPanel card = new RoundedPanel(12, CARD_BG) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Draw a subtle gradient overlay on hover
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new CompoundBorder(
                new RoundBorder(BORDER_COLOR, 1, 12),
                BorderFactory.createEmptyBorder(24, 16, 24, 16)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel hoverHint = new JLabel("→ Click to access", SwingConstants.CENTER);
        hoverHint.setFont(SMALL_FONT);
        hoverHint.setForeground(TEXT_SECONDARY);
        hoverHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        hoverHint.setVisible(false);

        card.add(Box.createVerticalGlue());
        card.add(iconLabel);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(hoverHint);
        card.add(Box.createVerticalGlue());

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(HOVER_BG);
                hoverHint.setVisible(true);
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_BG);
                hoverHint.setVisible(false);
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("Module clicked: " + title);
            }
        });

        return card;
    }

    // Custom rounded panel with smooth corners
    static class RoundedPanel extends JPanel {
        private final int arc;

        public RoundedPanel(int arc, Color bg) {
            this.arc = arc;
            setBackground(bg);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            super.paintComponent(g);
        }
    }

    // Custom border for rounded corners
    static class RoundBorder implements Border {
        private final Color color;
        private final int thickness;
        private final int arc;

        public RoundBorder(Color color, int thickness, int arc) {
            this.color = color;
            this.thickness = thickness;
            this.arc = arc;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    static class CompoundBorder implements Border {
        private final Border outer;
        private final Border inner;

        public CompoundBorder(Border outer, Border inner) {
            this.outer = outer;
            this.inner = inner;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            outer.paintBorder(c, g, x, y, width, height);
            Insets outerInsets = outer.getBorderInsets(c);
            inner.paintBorder(c, g, x + outerInsets.left, y + outerInsets.top,
                    width - outerInsets.left - outerInsets.right,
                    height - outerInsets.top - outerInsets.bottom);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            Insets outerInsets = outer.getBorderInsets(c);
            Insets innerInsets = inner.getBorderInsets(c);
            return new Insets(
                    outerInsets.top + innerInsets.top,
                    outerInsets.left + innerInsets.left,
                    outerInsets.bottom + innerInsets.bottom,
                    outerInsets.right + innerInsets.right);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
