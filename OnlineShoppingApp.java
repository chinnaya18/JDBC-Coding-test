import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.*;

public class OnlineShoppingApp extends JFrame {

    // ========== COLORS ==========
    private static final Color PRIMARY      = new Color(180, 0, 0);
    private static final Color PRIMARY_DARK = new Color(130, 0, 0);
    private static final Color ACCENT       = new Color(220, 40, 40);
    private static final Color BG_DARK      = new Color(30, 30, 30);
    private static final Color BG_CARD      = new Color(45, 45, 45);
    private static final Color TEXT_WHITE    = new Color(245, 245, 245);
    private static final Color TEXT_GRAY     = new Color(180, 180, 180);
    private static final Color ROW_EVEN     = new Color(38, 38, 38);
    private static final Color ROW_ODD      = new Color(50, 50, 50);
    private static final Color ROW_HOVER    = new Color(70, 30, 30);
    private static final Color GREEN        = new Color(40, 160, 60);
    private static final Color ORANGE       = new Color(200, 140, 0);

    private final ShoppingDAO dao = new ShoppingDAO();
    private JTable table;
    private JLabel statusLabel;
    private JLabel rowCountLabel;
    private int hoveredRow = -1;

    // CRUD components
    private JPanel crudPanel;         // bottom panel with form + buttons
    private JPanel formPanel;         // holds input fields
    private JPanel crudBtnBar;        // Add / Update / Delete / Clear buttons
    private String currentEntity;     // "Products", "Customers", "Orders" or null
    private JPanel centerPanel;       // holds table + crud panel

    public OnlineShoppingApp() {
        setTitle("Online Shopping System - JDBC Project");
        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(createTitleBar(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ==================== TITLE BAR ====================
    private JPanel createTitleBar() {
        JPanel titleBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_DARK, getWidth(), 0, ACCENT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        titleBar.setPreferredSize(new Dimension(0, 60));
        titleBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("\u26BF  Online Shopping System by 25MX204");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_WHITE);
        titleBar.add(title, BorderLayout.WEST);

        JLabel clock = new JLabel("JDBC \u2022 MySQL \u2022 Swing");
        clock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clock.setForeground(new Color(255, 200, 200));
        titleBar.add(clock, BorderLayout.EAST);

        return titleBar;
    }

    // ==================== MAIN CONTENT ====================
    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(BG_DARK);
        main.add(createSidebar(), BorderLayout.WEST);
        main.add(createCenterPanel(), BorderLayout.CENTER);
        return main;
    }

    // ==================== CENTER (Table + CRUD form) ====================
    private JPanel createCenterPanel() {
        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG_DARK);
        centerPanel.add(createTablePanel(), BorderLayout.CENTER);

        // CRUD panel (hidden initially)
        crudPanel = new JPanel(new BorderLayout(0, 6));
        crudPanel.setBackground(BG_CARD);
        crudPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        crudPanel.setVisible(false);

        // Form area
        formPanel = new JPanel();
        formPanel.setBackground(BG_CARD);
        crudPanel.add(formPanel, BorderLayout.CENTER);

        // Button bar
        crudBtnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        crudBtnBar.setBackground(BG_CARD);
        crudPanel.add(crudBtnBar, BorderLayout.SOUTH);

        centerPanel.add(crudPanel, BorderLayout.SOUTH);
        return centerPanel;
    }

    // ==================== SIDEBAR ====================
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(BG_CARD);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(60, 60, 60)));

        sidebar.add(createSectionLabel("\u2263  REPORT QUERIES"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(createSideBtn("\u25B8  Unique Cities",          e -> { hideCrud(); runQuery("Unique Cities", () -> dao.getUniqueCities()); }));
        sidebar.add(createSideBtn("\u25B8  Qty Per Product",        e -> { hideCrud(); runQuery("Qty Per Product", () -> dao.getTotalQuantityPerProduct()); }));
        sidebar.add(createSideBtn("\u25B8  Customers > \u20B95000", e -> { hideCrud(); runQuery("Customers > Rs.5000", () -> dao.getCustomersAbove5000()); }));
        sidebar.add(createSideBtn("\u25B8  Order Details",          e -> { hideCrud(); runQuery("Order Details", () -> dao.getOrderDetails()); }));
        sidebar.add(createSideBtn("\u25B8  Highest Price",          e -> { hideCrud(); runQuery("Highest Price Product", () -> dao.getHighestPricedProduct()); }));
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createSectionLabel("\u2263  MANAGE DATA"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(createSideBtn("\u25A0  Products",   e -> openCrudPanel("Products")));
        sidebar.add(createSideBtn("\u25A0  Customers",  e -> openCrudPanel("Customers")));
        sidebar.add(createSideBtn("\u25A0  Orders",     e -> openCrudPanel("Orders")));

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(createSideBtn("\u2716  Exit", e -> System.exit(0)));
        sidebar.add(Box.createVerticalStrut(10));

        return sidebar;
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(ACCENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(220, 30));
        return lbl;
    }

    private JButton createSideBtn(String text, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(BG_CARD);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 40));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(PRIMARY); btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(BG_CARD); btn.setFont(new Font("Segoe UI", Font.PLAIN, 13)); }
            public void mousePressed(MouseEvent e)  { btn.setBackground(PRIMARY_DARK); }
            public void mouseReleased(MouseEvent e) { btn.setBackground(PRIMARY); }
        });
        btn.addActionListener(action);
        return btn;
    }

    // ==================== TABLE PANEL ====================
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table = new JTable(new DefaultTableModel()) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (row == hoveredRow) c.setBackground(ROW_HOVER);
                else c.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                c.setForeground(TEXT_WHITE);
                return c;
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_WHITE);
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(TEXT_WHITE);
        table.setGridColor(new Color(60, 60, 60));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        table.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != hoveredRow) { hoveredRow = row; table.repaint(); }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            public void mouseExited(MouseEvent e) { hoveredRow = -1; table.repaint(); }
        });

        // Click row to fill form fields
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (currentEntity != null && table.getSelectedRow() >= 0) {
                    fillFormFromSelectedRow();
                }
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY_DARK);
        header.setForeground(TEXT_WHITE);
        header.setPreferredSize(new Dimension(0, 34));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));

        rowCountLabel = new JLabel("  \u25C9  Select a query or manage data from the sidebar");
        rowCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rowCountLabel.setForeground(TEXT_GRAY);
        rowCountLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        panel.add(rowCountLabel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ==================== STATUS BAR ====================
    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(25, 25, 25));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(60, 60, 60)));

        statusLabel = new JLabel("  \u2714  Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_GRAY);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JLabel techLabel = new JLabel("Java Swing \u2022 JDBC \u2022 MySQL  ");
        techLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        techLabel.setForeground(new Color(100, 100, 100));

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(techLabel, BorderLayout.EAST);
        return bar;
    }

    // ==================== QUERY RUNNER ====================
    @FunctionalInterface
    interface QuerySupplier { DefaultTableModel get() throws SQLException; }

    private void runQuery(String title, QuerySupplier supplier) {
        try {
            DefaultTableModel model = supplier.get();
            table.setModel(model);
            styleTableHeader();
            statusLabel.setText("  \u2714  " + title);
            statusLabel.setForeground(new Color(100, 220, 100));
            rowCountLabel.setText("  \u25C9  " + title + "  \u2014  " + model.getRowCount() + " row(s)");
        } catch (SQLException ex) {
            statusLabel.setText("  \u2718  Error: " + ex.getMessage());
            statusLabel.setForeground(ACCENT);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleTableHeader() {
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY_DARK);
        header.setForeground(TEXT_WHITE);
        header.setPreferredSize(new Dimension(0, 34));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
    }

    // ==================== CRUD – INLINE PANEL ====================

    private void hideCrud() {
        currentEntity = null;
        crudPanel.setVisible(false);
        centerPanel.revalidate();
    }

    private void openCrudPanel(String entity) {
        currentEntity = entity;

        // Load data
        try {
            DefaultTableModel model;
            if (entity.equals("Products"))       model = dao.getAllProducts();
            else if (entity.equals("Customers")) model = dao.getAllCustomers();
            else                                  model = dao.getAllOrders();
            table.setModel(model);
            styleTableHeader();
            rowCountLabel.setText("  \u25C9  Manage " + entity + "  \u2014  " + model.getRowCount() + " row(s)  |  Click a row to fill the form");
            statusLabel.setText("  \u2714  Loaded " + entity);
            statusLabel.setForeground(new Color(100, 220, 100));
        } catch (SQLException ex) {
            statusLabel.setText("  \u2718  Error loading: " + ex.getMessage());
            statusLabel.setForeground(ACCENT);
            return;
        }

        // Build form fields
        buildForm(entity);

        // Build CRUD action buttons
        buildCrudButtons(entity);

        crudPanel.setVisible(true);
        centerPanel.revalidate();
        centerPanel.repaint();
    }

    // ---------- Build form for entity ----------
    private void buildForm(String entity) {
        formPanel.removeAll();
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        if (entity.equals("Products")) {
            addFormField(gbc, 0, "ID:");
            addFormField(gbc, 1, "Product Name:");
            addFormField(gbc, 2, "Category:");
            addFormField(gbc, 3, "Price:");
        } else if (entity.equals("Customers")) {
            addFormField(gbc, 0, "ID:");
            addFormField(gbc, 1, "Customer Name:");
            addFormField(gbc, 2, "City:");
        } else {
            addFormField(gbc, 0, "ID:");
            addFormField(gbc, 1, "Customer ID:");
            addFormField(gbc, 2, "Product ID:");
            addFormField(gbc, 3, "Quantity:");
            addFormField(gbc, 4, "Order Date (YYYY-MM-DD):");
        }
        formPanel.revalidate();
        formPanel.repaint();
    }

    private void addFormField(GridBagConstraints gbc, int col, String label) {
        gbc.gridx = col * 2;
        gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_GRAY);
        formPanel.add(lbl, gbc);

        gbc.gridx = col * 2 + 1;
        gbc.weightx = 1.0;
        JTextField tf = createStyledField(10);
        tf.setName("field_" + col);
        formPanel.add(tf, gbc);
    }

    private JTextField createStyledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(new Color(60, 60, 60));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 2),
                        BorderFactory.createEmptyBorder(4, 7, 4, 7)));
            }
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(80, 80, 80)),
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)));
            }
        });
        return tf;
    }

    // ---------- Get field values from form ----------
    private String getField(int index) {
        for (Component c : formPanel.getComponents()) {
            if (c instanceof JTextField && c.getName() != null && c.getName().equals("field_" + index)) {
                return ((JTextField) c).getText().trim();
            }
        }
        return "";
    }

    private void clearFormFields() {
        for (Component c : formPanel.getComponents()) {
            if (c instanceof JTextField) ((JTextField) c).setText("");
        }
    }

    // ---------- Fill form from selected table row ----------
    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int fieldIdx = 0;
        for (Component c : formPanel.getComponents()) {
            if (c instanceof JTextField && c.getName() != null) {
                int col = Integer.parseInt(c.getName().replace("field_", ""));
                Object val = table.getValueAt(row, col);
                ((JTextField) c).setText(val != null ? val.toString() : "");
            }
        }
    }

    // ---------- Build CRUD buttons ----------
    private void buildCrudButtons(String entity) {
        crudBtnBar.removeAll();

        crudBtnBar.add(createActionBtn("\u2795  Add",    GREEN,  e -> doAdd(entity)));
        crudBtnBar.add(createActionBtn("\u270E  Update", ORANGE, e -> doUpdate(entity)));
        crudBtnBar.add(createActionBtn("\u2716  Delete", PRIMARY, e -> doDelete(entity)));
        crudBtnBar.add(createActionBtn("\u21BA  Clear",  new Color(80, 80, 80), e -> clearFormFields()));

        crudBtnBar.revalidate();
        crudBtnBar.repaint();
    }

    private JButton createActionBtn(String text, Color bg, ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 34));

        Color hoverBg = bg.brighter();
        Color pressBg = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
            public void mousePressed(MouseEvent e)  { btn.setBackground(pressBg); }
            public void mouseReleased(MouseEvent e) { btn.setBackground(hoverBg); }
        });
        btn.addActionListener(action);
        return btn;
    }

    // ==================== CRUD ACTIONS ====================

    private void doAdd(String entity) {
        try {
            if (entity.equals("Products")) {
                dao.addProduct(getField(1), getField(2), Double.parseDouble(getField(3)));
            } else if (entity.equals("Customers")) {
                dao.addCustomer(getField(1), getField(2));
            } else {
                dao.addOrder(Integer.parseInt(getField(1)), Integer.parseInt(getField(2)),
                        Integer.parseInt(getField(3)), getField(4));
            }
            refreshTable(entity);
            clearFormFields();
            statusLabel.setText("  \u2714  " + entity + " added successfully!");
            statusLabel.setForeground(new Color(100, 220, 100));
        } catch (Exception ex) {
            statusLabel.setText("  \u2718  Add failed: " + ex.getMessage());
            statusLabel.setForeground(ACCENT);
        }
    }

    private void doUpdate(String entity) {
        try {
            String idStr = getField(0);
            if (idStr.isEmpty()) { statusLabel.setText("  \u2718  Enter an ID to update"); statusLabel.setForeground(ACCENT); return; }
            int id = Integer.parseInt(idStr);
            if (entity.equals("Products")) {
                dao.updateProduct(id, getField(1), getField(2), Double.parseDouble(getField(3)));
            } else if (entity.equals("Customers")) {
                dao.updateCustomer(id, getField(1), getField(2));
            } else {
                dao.updateOrder(id, Integer.parseInt(getField(1)), Integer.parseInt(getField(2)),
                        Integer.parseInt(getField(3)), getField(4));
            }
            refreshTable(entity);
            clearFormFields();
            statusLabel.setText("  \u2714  " + entity + " updated successfully!");
            statusLabel.setForeground(new Color(100, 220, 100));
        } catch (Exception ex) {
            statusLabel.setText("  \u2718  Update failed: " + ex.getMessage());
            statusLabel.setForeground(ACCENT);
        }
    }

    private void doDelete(String entity) {
        try {
            String idStr = getField(0);
            if (idStr.isEmpty()) { statusLabel.setText("  \u2718  Enter an ID to delete"); statusLabel.setForeground(ACCENT); return; }
            int id = Integer.parseInt(idStr);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete " + entity + " with ID " + id + "?", "Confirm Delete",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (entity.equals("Products"))       dao.deleteProduct(id);
                else if (entity.equals("Customers")) dao.deleteCustomer(id);
                else                                  dao.deleteOrder(id);
                refreshTable(entity);
                clearFormFields();
                statusLabel.setText("  \u2714  " + entity + " deleted successfully!");
                statusLabel.setForeground(new Color(100, 220, 100));
            }
        } catch (Exception ex) {
            statusLabel.setText("  \u2718  Delete failed: " + ex.getMessage());
            statusLabel.setForeground(ACCENT);
        }
    }

    // ---------- REFRESH TABLE ----------
    private void refreshTable(String entity) throws SQLException {
        DefaultTableModel model;
        if (entity.equals("Products"))       model = dao.getAllProducts();
        else if (entity.equals("Customers")) model = dao.getAllCustomers();
        else                                  model = dao.getAllOrders();
        table.setModel(model);
        styleTableHeader();
        rowCountLabel.setText("  \u25C9  Manage " + entity + "  \u2014  " + model.getRowCount() + " row(s)  |  Click a row to fill the form");
    }

    // ==================== MAIN ====================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(OnlineShoppingApp::new);
    }
}
