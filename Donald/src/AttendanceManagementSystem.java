import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.*;

// Interface for attendance operations


// Student model

// Attendance record: studentId -> date -> status




public class AttendanceManagementSystem extends JFrame implements ActionListener {

    // Colors
    static final Color BG = new Color(15, 23, 42);
    static final Color CARD = new Color(30, 41, 59);
    static final Color ACCENT = new Color(99, 102, 241);
    static final Color ACCENT2 = new Color(139, 92, 246);
    static final Color TEXT = new Color(248, 250, 252);
    static final Color MUTED = new Color(148, 163, 184);
    static final Color PRESENT_COLOR = new Color(34, 197, 94);
    static final Color ABSENT_COLOR = new Color(239, 68, 68);
    static final Color LATE_COLOR = new Color(234, 179, 8);
    static final Color BORDER = new Color(51, 65, 85);
    //tabbed color
    private final String[] courses = {"CSC201", "MTH202", "HCI206", "ENG101", "PHY202", "BUS301"};

    private void buildWelcomeScreen() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BG);

        // --- Logo area (150px tall) ---
        JPanel logoPanel = new JPanel();
        logoPanel.setPreferredSize(new Dimension(0, 300));
        logoPanel.setBackground(BG);

        ImageIcon logoIcon = new ImageIcon("../resources/th.webp");
        Image scaled = logoIcon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
        logoIcon = new ImageIcon(scaled);

        JLabel logoLabel = new JLabel(logoIcon);
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoPanel.add(logoLabel);

        // --- Welcome text ---
        JLabel welcome = new JLabel("Welcome to Elizade University Attendance Management System");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcome.setForeground(TEXT);
        welcome.setHorizontalAlignment(SwingConstants.CENTER);

        // --- Course dropdown + button ---
        JComboBox<String> courseDropdown = new JComboBox<>(courses);
        courseDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        JButton btnContinue = accentButton("Continue");
        btnContinue.addActionListener(e -> {
            String selectedCourse = (String) courseDropdown.getSelectedItem();
            getContentPane().removeAll();
            buildHeader();
            buildTabs();
            revalidate();
            repaint();
        });

        JPanel coursePanel = new JPanel(new FlowLayout());
        coursePanel.setBackground(BG);
        coursePanel.add(new JLabel("Choose your course:"));
        coursePanel.add(courseDropdown);
        coursePanel.add(btnContinue);

        // --- Stack welcome + coursePanel vertically ---
        JPanel centerBlock = new JPanel();
        centerBlock.setLayout(new BoxLayout(centerBlock, BoxLayout.Y_AXIS));
        centerBlock.setBackground(BG);
        centerBlock.add(welcome);
        centerBlock.add(Box.createVerticalStrut(20)); // spacing
        centerBlock.add(coursePanel);

        // --- Assemble ---
        panel.add(logoPanel, BorderLayout.NORTH);
        panel.add(centerBlock, BorderLayout.CENTER);

        add(panel, BorderLayout.CENTER);
    }



    // Data
    List<Student> students = new ArrayList<>();
    AttendanceManager manager = new AttendanceManager();
    String currentDate;

    // UI Components
    JTabbedPane tabbedPane;

    // --- Mark Attendance Tab ---
    JTextField txtDate;
    DefaultTableModel markTableModel;
    JTable markTable;
    JButton btnMarkAll, btnSaveAttendance, btnMarkPresent, btnMarkAbsent, btnMarkLate;
    JLabel lblDateStatus;

    // --- Add Student Tab ---
    JTextField txtStudentId, txtStudentName, txtDepartment;
    JButton btnAddStudent, btnClearStudent;
    JLabel lblAddStatus;
    DefaultTableModel studentTableModel;
    JTable studentTable;

    // --- Reports Tab ---
    JTextField txtReportDate;
    JButton btnGenerateReport, btnExportSummary;
    DefaultTableModel reportTableModel;
    JTable reportTable;
    JLabel lblSummary;

    // --- Summary Tab ---
    DefaultTableModel summaryTableModel;
    JTable summaryTable;
    JButton btnRefreshSummary;

    public AttendanceManagementSystem() {
        currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        setTitle("Attendance Management System");
        setSize(950, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        // Seed some demo students
        seedDemoData();

        buildWelcomeScreen();


        setLocationRelativeTo(null);
        setVisible(true);
    }

    void seedDemoData() {
        students.add(new Student("S001", "Adaeze Okonkwo", "Computer Science"));
        students.add(new Student("S002", "Emeka Chukwu", "Engineering"));
        students.add(new Student("S003", "Fatima Aliyu", "Business Admin"));
        students.add(new Student("S004", "Chidi Nwosu", "Computer Science"));
        students.add(new Student("S005", "Ngozi Eze", "Engineering"));

        // Seed some past attendance
        String[] pastDates = {"2025-06-20", "2025-06-21", "2025-06-22"};
        String[] statuses = {"Present", "Absent", "Present", "Late", "Present"};
        for (String d : pastDates) {
            manager.addDate(d);
            for (int i = 0; i < students.size(); i++) {
                manager.markAttendance(students.get(i).id, d, statuses[i % statuses.length]);
            }
        }
        manager.addDate(currentDate);
    }

    void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(0, 70));

        JLabel title = new JLabel("  📋 Attendance Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Track and manage student attendance  ");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    void buildTabs() {
        UIManager.put("TabbedPane.selectedForeground", Color.GRAY);
        UIManager.put("TabbedPane.foreground", Color.BLUE);
        UIManager.put("TabbedPane.background", Color.LIGHT_GRAY);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(Color.white);
        tabbedPane.setForeground(Color.BLUE);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        tabbedPane.addTab("✅  Mark Attendance", buildMarkTab());
        tabbedPane.addTab("👤  Students", buildStudentTab());
        tabbedPane.addTab("📊  Reports", buildReportTab());
        tabbedPane.addTab("📈  Summary", buildSummaryTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ===================== MARK ATTENDANCE TAB =====================
    JPanel buildMarkTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(CARD);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel lblDate = styledLabel("Date:");
        txtDate = styledTextField(currentDate, 130);
        JButton btnLoadDate = accentButton("Load Date");
        btnMarkAll = accentButton("Mark All Present");
        btnMarkAll.setBackground(PRESENT_COLOR);

        lblDateStatus = new JLabel("  Showing: " + currentDate);
        lblDateStatus.setForeground(MUTED);
        lblDateStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        btnLoadDate.addActionListener(e -> loadDateForMarking());
        btnMarkAll.addActionListener(e -> markAllPresent());

        topPanel.add(lblDate);
        topPanel.add(txtDate);
        topPanel.add(btnLoadDate);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(btnMarkAll);
        topPanel.add(lblDateStatus);

        // Table
        String[] cols = {"ID", "Name", "Department", "Status"};
        markTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 3; }
        };
        markTable = buildStyledTable(markTableModel);

        // Status column as combo
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Present", "Absent", "Late", "—"});
        styleCombo(statusCombo);
        markTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statusCombo));
        markTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());

        refreshMarkTable(currentDate);

        JScrollPane scroll = new JScrollPane(markTable);
        styleScrollPane(scroll);

        // Bottom buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomPanel.setBackground(CARD);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        btnMarkPresent = accentButton("✔ Selected → Present");
        btnMarkPresent.setBackground(PRESENT_COLOR);
        btnMarkAbsent = accentButton("✖ Selected → Absent");
        btnMarkAbsent.setBackground(ABSENT_COLOR);
        btnMarkLate = accentButton("⏰ Selected → Late");
        btnMarkLate.setBackground(LATE_COLOR);
        btnSaveAttendance = accentButton("💾 Save Attendance");

        btnMarkPresent.addActionListener(e -> markSelected("Present"));
        btnMarkAbsent.addActionListener(e -> markSelected("Absent"));
        btnMarkLate.addActionListener(e -> markSelected("Late"));
        btnSaveAttendance.addActionListener(e -> saveAttendance());

        bottomPanel.add(btnMarkPresent);
        bottomPanel.add(btnMarkAbsent);
        bottomPanel.add(btnMarkLate);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(btnSaveAttendance);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    void loadDateForMarking() {
        String date = txtDate.getText().trim();
        if (date.isEmpty()) { showError("Enter a date (yyyy-MM-dd)"); return; }
        manager.addDate(date);
        refreshMarkTable(date);
        lblDateStatus.setText("  Showing: " + date);
    }

    void refreshMarkTable(String date) {
        markTableModel.setRowCount(0);
        Map<String, String> dayRecords = manager.getAttendanceForDate(date);
        for (Student s : students) {
            String status = dayRecords.getOrDefault(s.id, "—");
            markTableModel.addRow(new Object[]{s.id, s.name, s.department, status});
        }
    }

    void markAllPresent() {
        for (int i = 0; i < markTableModel.getRowCount(); i++)
            markTableModel.setValueAt("Present", i, 3);
    }

    void markSelected(String status) {
        int[] rows = markTable.getSelectedRows();
        if (rows.length == 0) { showError("Select at least one student."); return; }
        for (int r : rows) markTableModel.setValueAt(status, r, 3);
    }

    void saveAttendance() {
        String date = txtDate.getText().trim();
        if (date.isEmpty()) date = currentDate;
        manager.addDate(date);
        for (int i = 0; i < markTableModel.getRowCount(); i++) {
            String id = (String) markTableModel.getValueAt(i, 0);
            String status = (String) markTableModel.getValueAt(i, 3);
            if (!status.equals("—")) manager.markAttendance(id, date, status);
        }
        JOptionPane.showMessageDialog(this, "✅ Attendance saved for " + date + "!",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
        refreshSummaryTable();
    }

    // ===================== STUDENT TAB =====================
    JPanel buildStudentTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel formTitle = new JLabel("Add New Student");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(TEXT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(formTitle, gbc);
        gbc.gridwidth = 1;

        txtStudentId = styledTextField("", 180);
        txtStudentName = styledTextField("", 180);
        txtDepartment = styledTextField("", 180);

        addFormRow(form, gbc, "Student ID:", txtStudentId, 1);
        addFormRow(form, gbc, "Full Name:", txtStudentName, 2);
        addFormRow(form, gbc, "Department:", txtDepartment, 3);

        btnAddStudent = accentButton("➕ Add Student");
        btnClearStudent = accentButton("Clear");
        btnClearStudent.setBackground(new Color(71, 85, 105));
        btnAddStudent.addActionListener(this);
        btnClearStudent.addActionListener(this);

        lblAddStatus = new JLabel(" ");
        lblAddStatus.setForeground(PRESENT_COLOR);
        lblAddStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(CARD);
        btnRow.add(btnAddStudent);
        btnRow.add(btnClearStudent);
        btnRow.add(lblAddStatus);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        form.add(btnRow, gbc);

        // Student table
        String[] cols = {"ID", "Name", "Department"};
        studentTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = buildStyledTable(studentTableModel);
        JScrollPane scroll = new JScrollPane(studentTable);
        styleScrollPane(scroll);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), "  Enrolled Students  ",
                0, 0, new Font("Segoe UI", Font.BOLD, 13), MUTED));

        refreshStudentTable();

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    void addFormRow(JPanel form, GridBagConstraints gbc, String label, JTextField field, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        JLabel lbl = styledLabel(label);
        form.add(lbl, gbc);
        gbc.gridx = 1;
        form.add(field, gbc);
    }

    void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : students)
            studentTableModel.addRow(new Object[]{s.id, s.name, s.department});
    }

    // ===================== REPORTS TAB =====================
    JPanel buildReportTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(CARD);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel lbl = styledLabel("Report Date:");
        txtReportDate = styledTextField(currentDate, 130);
        btnGenerateReport = accentButton("📊 Generate Report");
        btnExportSummary = accentButton("📋 Print Summary");
        btnExportSummary.setBackground(new Color(71, 85, 105));

        btnGenerateReport.addActionListener(e -> generateReport());
        btnExportSummary.addActionListener(e -> printSummary());

        lblSummary = new JLabel("   ");
        lblSummary.setForeground(MUTED);
        lblSummary.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        topPanel.add(lbl);
        topPanel.add(txtReportDate);
        topPanel.add(btnGenerateReport);
        topPanel.add(btnExportSummary);
        topPanel.add(lblSummary);

        String[] cols = {"ID", "Name", "Department", "Status", "Overall %"};
        reportTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reportTable = buildStyledTable(reportTableModel);
        reportTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());

        JScrollPane scroll = new JScrollPane(reportTable);
        styleScrollPane(scroll);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    void generateReport() {
        String date = txtReportDate.getText().trim();
        if (date.isEmpty()) { showError("Enter a date."); return; }
        reportTableModel.setRowCount(0);
        Map<String, String> dayRecords = manager.getAttendanceForDate(date);
        int present = 0, absent = 0, late = 0;
        for (Student s : students) {
            String status = dayRecords.getOrDefault(s.id, "—");
            double pct = manager.getAttendancePercentage(s.id);
            reportTableModel.addRow(new Object[]{s.id, s.name, s.department, status,
                    String.format("%.1f%%", pct)});
            if (status.equals("Present")) present++;
            else if (status.equals("Absent")) absent++;
            else if (status.equals("Late")) late++;
        }
        lblSummary.setText(String.format("   Present: %d  |  Absent: %d  |  Late: %d", present, absent, late));
    }

    void printSummary() {
        if (reportTableModel.getRowCount() == 0) { showError("Generate a report first."); return; }
        StringBuilder sb = new StringBuilder("ATTENDANCE REPORT — " + txtReportDate.getText() + "\n");
        sb.append("=".repeat(60)).append("\n");
        sb.append(String.format("%-8s %-20s %-18s %-10s %s%n", "ID", "Name", "Department", "Status", "Overall%"));
        sb.append("-".repeat(60)).append("\n");
        for (int i = 0; i < reportTableModel.getRowCount(); i++) {
            sb.append(String.format("%-8s %-20s %-18s %-10s %s%n",
                    reportTableModel.getValueAt(i, 0),
                    reportTableModel.getValueAt(i, 1),
                    reportTableModel.getValueAt(i, 2),
                    reportTableModel.getValueAt(i, 3),
                    reportTableModel.getValueAt(i, 4)));
        }
        sb.append("\n").append(lblSummary.getText());
        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Attendance Report", JOptionPane.PLAIN_MESSAGE);
    }

    // ===================== SUMMARY TAB =====================
    JPanel buildSummaryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setBackground(CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel lbl = new JLabel("Overall Attendance Summary — All Students");
        lbl.setForeground(TEXT);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefreshSummary = accentButton("🔄 Refresh");
        btnRefreshSummary.addActionListener(e -> refreshSummaryTable());
        topBar.add(lbl);
        topBar.add(Box.createHorizontalStrut(20));
        topBar.add(btnRefreshSummary);

        // Dynamic columns: ID, Name, then one per date, then %
        summaryTableModel = new DefaultTableModel() {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        summaryTable = buildStyledTable(summaryTableModel);
        summaryTable.getDefaultRenderer(Object.class);
        JScrollPane scroll = new JScrollPane(summaryTable);
        styleScrollPane(scroll);

        refreshSummaryTable();

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    void refreshSummaryTable() {
        List<String> dates = manager.getAllDates();
        Vector<String> colNames = new Vector<>();
        colNames.add("ID"); colNames.add("Name"); colNames.add("Department");
        colNames.addAll(dates);
        colNames.add("% Attendance");
        summaryTableModel.setDataVector(new Vector<>(), colNames);

        for (Student s : students) {
            Vector<Object> row = new Vector<>();
            row.add(s.id); row.add(s.name); row.add(s.department);
            Map<String, String> rec = manager.getAllRecords().getOrDefault(s.id, new HashMap<>());
            for (String d : dates) row.add(rec.getOrDefault(d, "—"));
            double pct = manager.getAttendancePercentage(s.id);
            row.add(String.format("%.1f%%", pct));
            summaryTableModel.addRow(row);
        }
        summaryTable.getColumnModel().getColumn(summaryTableModel.getColumnCount() - 1)
                .setCellRenderer(new PercentCellRenderer());
    }

    // ===================== ACTION PERFORMED =====================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAddStudent) {
            String id = txtStudentId.getText().trim();
            String name = txtStudentName.getText().trim();
            String dept = txtDepartment.getText().trim();
            if (id.isEmpty() || name.isEmpty() || dept.isEmpty()) {
                showError("Fill in all student fields."); return;
            }
            for (Student s : students) {
                if (s.id.equals(id)) { showError("Student ID already exists."); return; }
            }
            students.add(new Student(id, name, dept));
            refreshStudentTable();
            refreshMarkTable(txtDate.getText().trim().isEmpty() ? currentDate : txtDate.getText().trim());
            lblAddStatus.setText("✔ Student added!");
            txtStudentId.setText(""); txtStudentName.setText(""); txtDepartment.setText("");
        }
        if (e.getSource() == btnClearStudent) {
            txtStudentId.setText(""); txtStudentName.setText(""); txtDepartment.setText("");
            lblAddStatus.setText(" ");
        }
    }

    // ===================== HELPERS =====================
    JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    JTextField styledTextField(String text, int width) {
        JTextField f = new JTextField(text);
        f.setPreferredSize(new Dimension(width, 32));
        f.setBackground(new Color(51, 65, 85));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    JButton accentButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.addMouseListener(new MouseAdapter() {
            Color orig = b.getBackground();
            public void mouseEntered(MouseEvent e) { b.setBackground(b.getBackground().darker()); }
            public void mouseExited(MouseEvent e) { b.setBackground(orig); }
        });
        return b;
    }

    JTable buildStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(99, 102, 241, 80));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(MUTED);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        // Alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? CARD : new Color(38, 50, 70));
                else c.setBackground(new Color(99, 102, 241, 100));
                c.setForeground(TEXT);
                ((JLabel)c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
        return table;
    }

    void styleScrollPane(JScrollPane s) {
        s.setBorder(BorderFactory.createLineBorder(BORDER));
        s.getViewport().setBackground(CARD);
        s.setBackground(CARD);
    }

    void styleCombo(JComboBox<String> c) {
        c.setBackground(new Color(51, 65, 85));
        c.setForeground(TEXT);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ===================== CUSTOM RENDERERS =====================
    class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                                                       boolean sel, boolean focus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
            String status = val == null ? "" : val.toString();
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            switch (status) {
                case "Present": lbl.setForeground(PRESENT_COLOR); lbl.setText("● Present"); break;
                case "Absent": lbl.setForeground(ABSENT_COLOR); lbl.setText("● Absent"); break;
                case "Late": lbl.setForeground(LATE_COLOR); lbl.setText("● Late"); break;
                default: lbl.setForeground(MUTED); lbl.setText(status);
            }
            if (!sel) lbl.setBackground(row % 2 == 0 ? CARD : new Color(38, 50, 70));
            return lbl;
        }
    }

    class PercentCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                                                       boolean sel, boolean focus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            if (!sel) lbl.setBackground(row % 2 == 0 ? CARD : new Color(38, 50, 70));
            try {
                double pct = Double.parseDouble(val.toString().replace("%", ""));
                if (pct >= 75) lbl.setForeground(PRESENT_COLOR);
                else if (pct >= 50) lbl.setForeground(LATE_COLOR);
                else lbl.setForeground(ABSENT_COLOR);
            } catch (Exception ex) { lbl.setForeground(MUTED); }
            return lbl;
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(AttendanceManagementSystem::new);
    }
}