package view;

import controller.AppointmentController;
import dao.DoctorDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Doctor;
import model.Patient;
import util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private final AppointmentController controller = new AppointmentController();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<Patient> cbPatient = new JComboBox<>();
    private final JComboBox<Doctor> cbDoctor = new JComboBox<>();
    private final JTextField fDate = new JTextField(14);
    private final JTextField fTime = new JTextField(10);

    // Premium colors
    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59);
    private static final Color ACCENT = new Color(59, 130, 246);
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color BORDER_COLOR = new Color(51, 65, 85);
    private static final Color SUCCESS = new Color(34, 197, 94);
    private static final Color WARNING = new Color(251, 146, 60);
    private static final Color DANGER = new Color(239, 68, 68);

    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);

    public AppointmentPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildFormSection(), BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);
        add(buildBottomSection(), BorderLayout.SOUTH);

        styleComboBox(cbPatient);
        styleComboBox(cbDoctor);
        cbPatient.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Patient p) setText(p.getId() + " - " + p.getFullName());
                setBackground(s ? ACCENT : CARD_BG);
                setForeground(TEXT_PRIMARY);
                return this;
            }
        });

        cbDoctor.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Doctor d) setText(d.getId() + " - " + d.getName());
                setBackground(s ? ACCENT : CARD_BG);
                setForeground(TEXT_PRIMARY);
                return this;
            }
        });

        fDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        fTime.setText("10:00");
        loadCombos();
        styleTable();
        refresh();
    }

    private void styleComboBox(JComboBox<?> cb) {
        cb.setBackground(new Color(20, 30, 48));
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(LABEL_FONT);
    }

    private JPanel buildFormSection() {
        JPanel form = new JPanel();
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        form.setLayout(new GridBagLayout());

        JLabel title = new JLabel("📅 Schedule Appointment");
        title.setFont(HEADER_FONT);
        title.setForeground(TEXT_PRIMARY);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 4;
        form.add(title, g);
        g.gridwidth = 1;
        g.gridy = 1;

        addFormField(form, g, "Patient", cbPatient, 0);
        addFormField(form, g, "Doctor", cbDoctor, 1);
        addFormField(form, g, "Date (yyyy-MM-dd)", fDate, 2);
        addFormField(form, g, "Time (HH:mm)", fTime, 3);

        g.gridy = 2;
        g.gridx = 0;
        g.gridwidth = 4;
        JButton createBtn = createButton("➕ Create Appointment", SUCCESS);
        createBtn.addActionListener(e -> create());
        form.add(createBtn, g);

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
        if (field instanceof JTextField) {
            styleInput((JTextField) field);
        }
        parent.add(field, g);
    }

    private void styleInput(JTextField field) {
        field.setBackground(new Color(20, 30, 48));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT);
        field.setFont(LABEL_FONT);
        field.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(BUTTON_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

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

    private JPanel buildBottomSection() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottom.setBackground(BG);

        JButton complete = createButton("✓ Mark Completed", SUCCESS);
        JButton cancel = createButton("✕ Cancel", DANGER);
        JButton delete = createButton("🗑️ Delete", new Color(234, 88, 12));

        complete.addActionListener(e -> changeStatus("COMPLETED"));
        cancel.addActionListener(e -> changeStatus("CANCELLED"));
        delete.addActionListener(e -> deleteRow());

        bottom.add(complete);
        bottom.add(cancel);
        bottom.add(delete);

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

    private void loadCombos() {
        try {
            cbPatient.removeAllItems();
            for (Patient p : new PatientDAO().findAll(null)) cbPatient.addItem(p);
            cbDoctor.removeAllItems();
            for (Doctor d : new DoctorDAO().findAll(null)) cbDoctor.addItem(d);
        } catch (Exception ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void refresh() {
        try {
            List<Appointment> list = controller.list();
            model.setRowCount(0);
            for (Appointment a : list) {
                model.addRow(new Object[]{a.getId(), a.getPatientName(), a.getDoctorName(),
                        a.getApptDate(), a.getApptTime(), a.getStatus()});
            }
        } catch (Exception ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void create() {
        Patient p = (Patient) cbPatient.getSelectedItem();
        Doctor d = (Doctor) cbDoctor.getSelectedItem();
        if (p == null || d == null) {
            showError("Error", "Select both patient and doctor.");
            return;
        }
        if (!Validator.notEmpty(fDate.getText(), "Date")) return;
        if (!Validator.notEmpty(fTime.getText(), "Time")) return;

        Date d2;
        try {
            d2 = Date.valueOf(fDate.getText().trim());
        } catch (Exception e) {
            showError("Validation Error", "Invalid date format. Use yyyy-MM-dd.");
            return;
        }

        Appointment a = new Appointment();
        a.setPatientId(p.getId());
        a.setDoctorId(d.getId());
        a.setApptDate(d2);
        a.setApptTime(fTime.getText().trim());
        a.setStatus("SCHEDULED");

        try {
            controller.add(a);
            showSuccess("Success", "Appointment created successfully.");
            refresh();
        } catch (Exception ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void changeStatus(String status) {
        int r = table.getSelectedRow();
        if (r < 0) {
            showError("Error", "Select an appointment first.");
            return;
        }
        int id = (int) model.getValueAt(r, 0);
        try {
            controller.updateStatus(id, status);
            showSuccess("Success", "Appointment status updated.");
            refresh();
        } catch (Exception ex) {
            showError("Database Error", ex.getMessage());
        }
    }

    private void deleteRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            showError("Error", "Select an appointment first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this appointment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) model.getValueAt(r, 0);
            try {
                controller.delete(id);
                showSuccess("Success", "Appointment deleted.");
                refresh();
            } catch (Exception ex) {
                showError("Database Error", ex.getMessage());
            }
        }
    }

    private void showSuccess(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
