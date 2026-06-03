package view;

import controller.PatientController;
import model.Patient;
import util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.util.List;

public class PatientPanel extends JPanel {

    private final PatientController controller = new PatientController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Age", "Gender", "Contact", "Address", "Disease", "Admitted"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField fName = new JTextField(14);
    private final JTextField fAge = new JTextField(6);
    private final JComboBox<String> fGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField fContact = new JTextField(14);
    private final JTextField fAddress = new JTextField(14);
    private final JTextField fDisease = new JTextField(14);
    private final JTextField fSearch = new JTextField(14);
    private Integer editingId = null;

    // Premium colors
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(59, 130, 246);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color BORDER_COLOR = new Color(51, 65, 85);
    private static final Color SUCCESS = new Color(34, 197, 94);
    private static final Color DANGER = new Color(239, 68, 68);

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);

    public PatientPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildFormSection(), BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);
        add(buildButtonSection(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) loadIntoForm(r);
        });

        styleTable();
        refresh("");
    }

    private JPanel buildFormSection() {
        JPanel form = new JPanel();
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        form.setLayout(new GridBagLayout());

        JLabel title = new JLabel("👤 Patient Information");
        title.setFont(HEADER_FONT);
        title.setForeground(TEXT_PRIMARY);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 6;
        form.add(title, g);
        g.gridwidth = 1;
        g.gridy = 1;

        addFormField(form, g, "Name", fName, 0);
        addFormField(form, g, "Age", fAge, 1);
        addFormField(form, g, "Gender", fGender, 2);
        addFormField(form, g, "Contact", fContact, 3);
        addFormField(form, g, "Address", fAddress, 4);
        addFormField(form, g, "Disease", fDisease, 5);

        g.gridy = 2;
        g.gridx = 0;
        g.gridwidth = 6;
        g.fill = GridBagConstraints.HORIZONTAL;
        JPanel buttons = buildFormButtons();
        form.add(buttons, g);

        return form;
    }

    private void addFormField(JPanel parent, GridBagConstraints g, String label, Component field, int col) {
        g.gridx = col;
        g.gridy = 1;
        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(TEXT_SECONDARY);
        parent.add(lbl, g);

        g.gridy = 2;
        styleInput(field);
        parent.add(field, g);
    }

    private void styleInput(Component field) {
        if (field instanceof JTextField) {
            JTextField tf = (JTextField) field;
            tf.setBackground(new Color(20, 30, 48));
            tf.setForeground(TEXT_PRIMARY);
            tf.setCaretColor(ACCENT);
            tf.setFont(LABEL_FONT);
            tf.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        } else if (field instanceof JComboBox) {
            JComboBox<?> cb = (JComboBox<?>) field;
            cb.setBackground(new Color(20, 30, 48));
            cb.setForeground(TEXT_PRIMARY);
            cb.setFont(LABEL_FONT);
        }
    }

    private JPanel buildFormButtons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setBackground(CARD_BG);

        JButton add = createButton("➕ Add", SUCCESS);
        JButton update = createButton("✏️ Update", ACCENT);
        JButton delete = createButton("🗑️ Delete", DANGER);
        JButton clear = createButton("↺ Clear", TEXT_SECONDARY);

        add.addActionListener(e -> save(false));
        update.addActionListener(e -> save(true));
        delete.addActionListener(e -> delete());
        clear.addActionListener(e -> clear());

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        return buttons;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(adjustColor(color, 20));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });

        return btn;
    }

    private Color adjustColor(Color c, int offset) {
        return new Color(
                Math.min(255, c.getRed() + offset),
                Math.min(255, c.getGreen() + offset),
                Math.min(255, c.getBlue() + offset));
    }

    private JPanel buildTableSection() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(BG);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel buildButtonSection() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottom.setBackground(BG);

        JLabel searchLabel = new JLabel("🔍 Search:");
        searchLabel.setForeground(TEXT_PRIMARY);
        searchLabel.setFont(LABEL_FONT);

        styleInput(fSearch);
        fSearch.setMaximumSize(new Dimension(250, 35));

        JButton searchBtn = createButton("Go", ACCENT);
        searchBtn.addActionListener(e -> refresh(fSearch.getText().trim()));

        bottom.add(searchLabel);
        bottom.add(fSearch);
        bottom.add(searchBtn);

        return bottom;
    }

    private void styleTable() {
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setFont(LABEL_FONT);
        table.setRowHeight(32);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(20, 30, 48));
        header.setForeground(ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    }

    private void refresh(String search) {
        try {
            List<Patient> list = controller.list(search);
            model.setRowCount(0);
            for (Patient p : list) {
                model.addRow(new Object[]{p.getId(), p.getFullName(), p.getAge(),
                        p.getGender(), p.getContact(), p.getAddress(), p.getDisease(), p.getDateAdmitted()});
            }
        } catch (Exception ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void loadIntoForm(int r) {
        editingId = (Integer) model.getValueAt(r, 0);
        fName.setText((String) model.getValueAt(r, 1));
        fAge.setText(String.valueOf(model.getValueAt(r, 2)));
        fGender.setSelectedItem(model.getValueAt(r, 3));
        fContact.setText((String) model.getValueAt(r, 4));
        fAddress.setText((String) model.getValueAt(r, 5));
        fDisease.setText((String) model.getValueAt(r, 6));
    }

    private void save(boolean update) {
        if (!Validator.notEmpty(fName.getText(), "Name")) return;
        if (!Validator.notEmpty(fAge.getText(), "Age")) return;
        if (!Validator.isInt(fAge.getText())) {
            showError("Validation Error", "Age must be numeric.");
            return;
        }
        if (!Validator.notEmpty(fContact.getText(), "Contact")) return;
        if (!Validator.isPhone(fContact.getText())) {
            showError("Validation Error", "Invalid contact number.");
            return;
        }

        Patient p = new Patient();
        p.setFullName(fName.getText().trim());
        p.setAge(Integer.parseInt(fAge.getText().trim()));
        p.setGender((String) fGender.getSelectedItem());
        p.setContact(fContact.getText().trim());
        p.setAddress(fAddress.getText().trim());
        p.setDisease(fDisease.getText().trim());
        p.setDateAdmitted(new Date(System.currentTimeMillis()));

        try {
            if (update) {
                if (editingId == null) {
                    showError("Error", "Select a patient from the table first.");
                    return;
                }
                p.setId(editingId);
                controller.update(p);
                showSuccess("Success", "Patient updated successfully.");
            } else {
                controller.add(p);
                showSuccess("Success", "Patient added successfully.");
            }
            clear();
            refresh("");
        } catch (Exception ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void delete() {
        if (editingId == null) {
            showError("Error", "Select a patient first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this patient?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.delete(editingId);
                showSuccess("Success", "Record deleted.");
                clear();
                refresh("");
            } catch (Exception ex) {
                showError("Database Error", ex.getMessage());
            }
        }
    }

    private void clear() {
        editingId = null;
        fName.setText("");
        fAge.setText("");
        fContact.setText("");
        fAddress.setText("");
        fDisease.setText("");
        fGender.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showSuccess(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
