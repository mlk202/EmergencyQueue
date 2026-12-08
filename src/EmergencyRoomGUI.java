import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EmergencyRoomGUI extends JFrame {

    private static final Color BACKGROUND = new Color(0xF5F6F8);

    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(0xE1E4E8);

    private static final Color TEXT = new Color(0x1F2328);
    private static final Color MUTED = new Color(0x6E7781);

    private static final Color ACCENT = new Color(0xC62828);
    private static final Font BASE_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private static final String[] URGENCY_NAMES = {
            "Critical", "Very urgent", "Urgent", "Less urgent", "Non-urgent"
    };

    private EmergencyQueue queue = new HeapEmergencyQueue(10);
    private int nextId = 1;
    private long arrivalCounter = 1;
    private PatientDataset dataset = PatientDataset.load();
    private int datasetRow = 0;

    private JTextField nameField = new JTextField(12);
    private JTextField complaintField = new JTextField(12);
    private JComboBox<String> urgencyBox = new JComboBox<>(urgencyOptions());
    private JTextField idField = new JTextField(4);

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"#", "ID", "Name", "Complaint", "Urgency"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(tableModel);
    private JLabel nextNameLabel = new JLabel();
    private JLabel nextInfoLabel = new JLabel();
    private JLabel countLabel = new JLabel();
    private JLabel statusLabel = new JLabel(" ");

    public EmergencyRoomGUI() {
        super("Emergency Room Queue");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BACKGROUND);
        root.setBorder(new EmptyBorder(18, 20, 14, 20));
        setContentPane(root);

        styleInputs();
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        addSample("Ali Yilmaz", "Cut finger", 4);
        addSample("Ayse Kaya", "Chest pain", 1);
        addSample("Can Demir", "Broken arm", 3);
        addSample("Deniz Ak", "High fever", 2);
        refresh();

        setSize(860, 560);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Emergency Room Queue");
        title.setFont(BASE_FONT.deriveFont(Font.BOLD, 22f));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Patients are treated by urgency, then by arrival time");
        subtitle.setFont(BASE_FONT);
        subtitle.setForeground(MUTED);

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JPanel nextCard = card(new GridLayout(3, 1));
        nextCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT),
                new EmptyBorder(8, 14, 8, 18)));
        JLabel nextTitle = new JLabel("NEXT PATIENT");
        nextTitle.setFont(BASE_FONT.deriveFont(Font.BOLD, 11f));
        nextTitle.setForeground(MUTED);
        nextNameLabel.setFont(BASE_FONT.deriveFont(Font.BOLD, 16f));
        nextNameLabel.setForeground(TEXT);
        nextInfoLabel.setFont(BASE_FONT);
        nextInfoLabel.setForeground(MUTED);
        nextCard.add(nextTitle);
        nextCard.add(nextNameLabel);
        nextCard.add(nextInfoLabel);
        header.add(nextCard, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        JPanel form = card(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.add(label("Name"));
        form.add(nameField);
        form.add(label("Complaint"));
        form.add(complaintField);
        form.add(label("Urgency"));
        form.add(urgencyBox);
        JButton addButton = primaryButton("Add Patient");
        addButton.addActionListener(e -> addPatient());
        form.add(addButton);
        center.add(form, BorderLayout.NORTH);

        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(CARD);

        JPanel listPanel = new JPanel(new BorderLayout(0, 6));
        listPanel.setOpaque(false);
        countLabel.setFont(BASE_FONT.deriveFont(Font.BOLD));
        countLabel.setForeground(TEXT);
        listPanel.add(countLabel, BorderLayout.NORTH);
        listPanel.add(scroll, BorderLayout.CENTER);
        center.add(listPanel, BorderLayout.CENTER);
        return center;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);

        JButton callButton = primaryButton("Call Next Patient");
        callButton.addActionListener(e -> callNext());
        JButton loadButton = secondaryButton("Load 20 Patients");
        loadButton.addActionListener(e -> loadFromDataset(20));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(callButton);
        left.add(loadButton);
        actions.add(left, BorderLayout.WEST);

        JPanel edit = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        edit.setOpaque(false);
        edit.add(label("Patient ID"));
        edit.add(idField);
        JButton updateButton = secondaryButton("Update Urgency");
        updateButton.addActionListener(e -> updateUrgency());
        JButton removeButton = secondaryButton("Remove");
        removeButton.addActionListener(e -> removePatient());
        edit.add(updateButton);
        edit.add(removeButton);
        actions.add(edit, BorderLayout.EAST);

        statusLabel.setFont(BASE_FONT);
        statusLabel.setForeground(MUTED);

        footer.add(actions, BorderLayout.NORTH);
        footer.add(statusLabel, BorderLayout.SOUTH);
        return footer;
    }

    private void styleInputs() {
        for (JTextField field : new JTextField[]{nameField, complaintField, idField}) {
            field.setFont(BASE_FONT);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 6, 5, 6)));
        }
        urgencyBox.setFont(BASE_FONT);
        urgencyBox.setBackground(CARD);
        urgencyBox.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    private void styleTable() {
        table.setFont(BASE_FONT);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xFDECEC));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(BASE_FONT.deriveFont(Font.BOLD, 12f));
        header.setBackground(BACKGROUND);
        header.setForeground(MUTED);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 30));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(t, value, selected, false, row, column);
                cell.setBorder(new EmptyBorder(0, 10, 0, 10));
                cell.setForeground(TEXT);
                cell.setFont(BASE_FONT);
                if (column == 4 && value != null && value.toString().startsWith("1")) {
                    cell.setForeground(ACCENT);
                    cell.setFont(BASE_FONT.deriveFont(Font.BOLD));
                }
                return cell;
            }
        });

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                idField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
            }
        });
    }

    private void addPatient() {
        String name = nameField.getText().trim();
        String complaint = complaintField.getText().trim();
        if (name.isEmpty() || complaint.isEmpty()) {
            showStatus("Please enter a name and a complaint.");
            return;
        }
        int urgency = urgencyBox.getSelectedIndex() + 1;
        Patient p = new Patient(nextId++, name, complaint, urgency, arrivalCounter++);
        queue.add(p);
        nameField.setText("");
        complaintField.setText("");
        showStatus("Added " + p.getName() + ".");
        refresh();
    }

    private void callNext() {
        Patient p = queue.poll();
        showStatus(p == null ? "No patients waiting." : "Called " + p.getName() + " for treatment.");
        refresh();
    }

    private void updateUrgency() {
        Integer id = readId();
        if (id == null) {
            return;
        }
        int urgency = urgencyBox.getSelectedIndex() + 1;
        boolean updated = queue.updateUrgency(id, urgency);
        showStatus(updated
                ? "Patient #" + id + " is now " + URGENCY_NAMES[urgency - 1].toLowerCase() + "."
                : "Patient #" + id + " not found.");
        refresh();
    }

    private void removePatient() {
        Integer id = readId();
        if (id == null) {
            return;
        }
        Patient p = queue.remove(id);
        showStatus(p == null ? "Patient #" + id + " not found." : "Removed " + p.getName() + " from the queue.");
        refresh();
    }

    private void loadFromDataset(int howMany) {
        if (dataset == null) {
            showStatus("Dataset file data/patients.csv not found.");
            return;
        }
        if (datasetRow >= dataset.size()) {
            showStatus("All " + dataset.size() + " patients from the dataset have been loaded.");
            return;
        }
        int loaded = 0;
        while (loaded < howMany && datasetRow < dataset.size()) {
            queue.add(dataset.createPatient(datasetRow, nextId++, arrivalCounter++));
            datasetRow++;
            loaded++;
        }
        showStatus("Loaded " + loaded + " patients from the dataset (" + datasetRow + " of "
                + dataset.size() + " used).");
        refresh();
    }

    private void refresh() {
        List<Patient> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            ordered.add(queue.poll());
        }
        tableModel.setRowCount(0);
        for (int i = 0; i < ordered.size(); i++) {
            Patient p = ordered.get(i);
            tableModel.addRow(new Object[]{
                    i + 1, p.getId(), p.getName(), p.getComplaint(),
                    p.getUrgency() + " - " + URGENCY_NAMES[p.getUrgency() - 1]
            });
            queue.add(p);
        }

        Patient next = queue.peek();
        if (next == null) {
            nextNameLabel.setText("No one waiting");
            nextInfoLabel.setText(" ");
        } else {
            nextNameLabel.setText(next.getName());
            nextInfoLabel.setText(next.getComplaint() + "  \u00B7  " + URGENCY_NAMES[next.getUrgency() - 1]);
        }
        countLabel.setText("Waiting list  (" + queue.size() + ")");
    }

    private Integer readId() {
        try {
            return Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException e) {
            showStatus("Enter a patient ID, or click a row in the list.");
            return null;
        }
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }

    private void addSample(String name, String complaint, int urgency) {
        queue.add(new Patient(nextId++, name, complaint, urgency, arrivalCounter++));
    }

    private static String[] urgencyOptions() {
        String[] options = new String[URGENCY_NAMES.length];
        for (int i = 0; i < options.length; i++) {
            options[i] = (i + 1) + " - " + URGENCY_NAMES[i];
        }
        return options;
    }

    private static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(8, 10, 8, 10)));
        return panel;
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BASE_FONT);
        label.setForeground(MUTED);
        return label;
    }

    private static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BASE_FONT.deriveFont(Font.BOLD));
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BASE_FONT);
        button.setBackground(CARD);
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(7, 14, 7, 14)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Button.select", new Color(0xB71C1C));
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new EmergencyRoomGUI().setVisible(true));
    }
}
