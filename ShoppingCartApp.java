import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Online Shopping Cart Application (Java Swing, single file)
 *
 * Event handling used (the "event managers" of the project):
 *  - ActionListener    : buttons, menu items, combo box, text field (Enter), radio buttons
 *  - ItemListener      : payment radio buttons / category filter
 *  - DocumentListener  : live product search
 *  - ChangeListener    : quantity spinner
 *  - MouseListener     : double-click a cart row to edit quantity
 *  - KeyListener       : DELETE key removes selected cart item
 *  - WindowListener    : confirm before closing the window
 *  - ListSelectionListener : enable/disable buttons based on table selection
 */
public class ShoppingCartApp extends JFrame {

    private static final String RS = "\u20B9 ";
    private static final double GST_RATE = 18.0;

    // ---------- Model classes ----------
    static class Product {
        final int id;
        final String name;
        final String category;
        final double price;
        int stock;

        Product(int id, String name, String category, double price, int stock) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
        }
    }

    static class CartItem {
        final Product product;
        int qty;

        CartItem(Product product, int qty) {
            this.product = product;
            this.qty = qty;
        }

        double total() {
            return product.price * qty;
        }
    }

    // ---------- Data ----------
    private final List<Product> products = new ArrayList<>();
    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();
    private double discountPercent = 0;
    private String appliedCoupon = "";

    // ---------- UI components ----------
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private JTable catalogTable;
    private JTable cartTable;
    private DefaultTableModel catalogModel;
    private DefaultTableModel cartModel;
    private JSpinner qtySpinner;
    private JButton addButton, removeButton, editQtyButton, clearButton, checkoutButton, applyCouponButton;
    private JTextField couponField;
    private JLabel subtotalLabel, discountLabel, gstLabel, totalLabel, statusLabel;

    public ShoppingCartApp() {
        super("Online Shopping Cart Application");
        loadProducts();
        buildMenuBar();
        buildUI();
        registerEventHandlers();
        refreshCatalog();
        refreshCart();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
    }

    // ---------- Sample data ----------
    private void loadProducts() {
        products.add(new Product(101, "Wireless Mouse", "Electronics", 599, 25));
        products.add(new Product(102, "Bluetooth Headphones", "Electronics", 1999, 15));
        products.add(new Product(103, "USB-C Charger 65W", "Electronics", 1299, 30));
        products.add(new Product(104, "Mechanical Keyboard", "Electronics", 3499, 10));
        products.add(new Product(105, "Power Bank 20000mAh", "Electronics", 1799, 20));
        products.add(new Product(201, "Cotton T-Shirt", "Clothing", 499, 40));
        products.add(new Product(202, "Denim Jeans", "Clothing", 1499, 25));
        products.add(new Product(203, "Hooded Sweatshirt", "Clothing", 1299, 18));
        products.add(new Product(204, "Running Shoes", "Clothing", 2499, 12));
        products.add(new Product(301, "Java: The Complete Reference", "Books", 899, 20));
        products.add(new Product(302, "Data Structures in C++", "Books", 649, 22));
        products.add(new Product(303, "Python Crash Course", "Books", 749, 16));
        products.add(new Product(304, "Operating System Concepts", "Books", 999, 14));
        products.add(new Product(401, "Notebook (Pack of 5)", "Stationery", 249, 60));
        products.add(new Product(402, "Gel Pen Set (10)", "Stationery", 149, 80));
        products.add(new Product(403, "Scientific Calculator", "Stationery", 899, 20));
        products.add(new Product(404, "Backpack 30L", "Stationery", 1199, 15));
    }

    // ---------- UI construction ----------
    private void buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> confirmExit());
        fileMenu.add(exitItem);

        JMenu cartMenu = new JMenu("Cart");
        JMenuItem clearItem = new JMenuItem("Clear Cart");
        clearItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        clearItem.addActionListener(e -> clearCart());
        JMenuItem checkoutItem = new JMenuItem("Checkout");
        checkoutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK));
        checkoutItem.addActionListener(e -> openCheckout());
        cartMenu.add(clearItem);
        cartMenu.add(checkoutItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem couponsItem = new JMenuItem("Available Coupons");
        couponsItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "SAVE10     - 10% off\nWELCOME5   - 5% off\nFESTIVE20  - 20% off",
                "Coupons", JOptionPane.INFORMATION_MESSAGE));
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Online Shopping Cart Application\nJava Swing - Event Handling Project",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(couponsItem);
        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(cartMenu);
        bar.add(helpMenu);
        setJMenuBar(bar);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        // ----- Top: search + category -----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        top.add(searchField);
        top.add(new JLabel("Category:"));
        categoryBox = new JComboBox<>(new String[]{"All", "Electronics", "Clothing", "Books", "Stationery"});
        top.add(categoryBox);
        root.add(top, BorderLayout.NORTH);

        // ----- Left: catalog -----
        catalogModel = new DefaultTableModel(new Object[]{"ID", "Product", "Category", "Price", "In Stock"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        catalogTable = new JTable(catalogModel);
        catalogTable.setRowHeight(24);
        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogTable.getColumnModel().getColumn(0).setMaxWidth(50);
        catalogTable.getColumnModel().getColumn(1).setPreferredWidth(200);

        JPanel catalogPanel = new JPanel(new BorderLayout(5, 5));
        catalogPanel.setBorder(new TitledBorder("Products"));
        catalogPanel.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        addBar.add(new JLabel("Quantity:"));
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        addBar.add(qtySpinner);
        addButton = new JButton("Add to Cart");
        addButton.setEnabled(false);
        addBar.add(addButton);
        catalogPanel.add(addBar, BorderLayout.SOUTH);

        // ----- Right: cart -----
        cartModel = new DefaultTableModel(new Object[]{"ID", "Product", "Price", "Qty", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(24);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getColumnModel().getColumn(0).setMaxWidth(50);
        cartTable.getColumnModel().getColumn(3).setMaxWidth(50);

        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
        cartPanel.setBorder(new TitledBorder("Shopping Cart (double-click a row to edit quantity)"));
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        editQtyButton = new JButton("Edit Qty");
        removeButton = new JButton("Remove");
        clearButton = new JButton("Clear Cart");
        editQtyButton.setEnabled(false);
        removeButton.setEnabled(false);
        cartButtons.add(editQtyButton);
        cartButtons.add(removeButton);
        cartButtons.add(clearButton);

        JPanel couponBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        couponBar.add(new JLabel("Coupon:"));
        couponField = new JTextField(10);
        applyCouponButton = new JButton("Apply");
        couponBar.add(couponField);
        couponBar.add(applyCouponButton);

        JPanel summary = new JPanel(new GridLayout(4, 2, 5, 3));
        subtotalLabel = new JLabel();
        discountLabel = new JLabel();
        gstLabel = new JLabel();
        totalLabel = new JLabel();
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        summary.add(new JLabel("Subtotal:"));
        summary.add(subtotalLabel);
        summary.add(new JLabel("Discount:"));
        summary.add(discountLabel);
        summary.add(new JLabel("GST (" + (int) GST_RATE + "%):"));
        summary.add(gstLabel);
        JLabel grand = new JLabel("Grand Total:");
        grand.setFont(grand.getFont().deriveFont(Font.BOLD, 16f));
        summary.add(grand);
        summary.add(totalLabel);

        checkoutButton = new JButton("Proceed to Checkout");
        checkoutButton.setFont(checkoutButton.getFont().deriveFont(Font.BOLD, 14f));

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(cartButtons);
        bottom.add(couponBar);
        bottom.add(summary);
        bottom.add(Box.createVerticalStrut(8));
        JPanel checkoutRow = new JPanel(new BorderLayout());
        checkoutRow.add(checkoutButton, BorderLayout.CENTER);
        bottom.add(checkoutRow);
        cartPanel.add(bottom, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, catalogPanel, cartPanel);
        split.setResizeWeight(0.55);
        root.add(split, BorderLayout.CENTER);

        // ----- Status bar -----
        statusLabel = new JLabel("Welcome! Select a product and click 'Add to Cart'.");
        statusLabel.setBorder(new EmptyBorder(4, 4, 0, 4));
        root.add(statusLabel, BorderLayout.SOUTH);
    }

    // ---------- Event handlers ----------
    private void registerEventHandlers() {

        // DocumentListener: live search as user types
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshCatalog(); }
            public void removeUpdate(DocumentEvent e) { refreshCatalog(); }
            public void changedUpdate(DocumentEvent e) { refreshCatalog(); }
        });

        // ItemListener: category filter
        categoryBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                refreshCatalog();
                setStatus("Showing category: " + categoryBox.getSelectedItem());
            }
        });

        // ListSelectionListener: enable Add button when a product is selected
        catalogTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                addButton.setEnabled(catalogTable.getSelectedRow() >= 0);
            }
        });

        // ListSelectionListener: enable Remove/Edit when a cart row is selected
        cartTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean sel = cartTable.getSelectedRow() >= 0;
                removeButton.setEnabled(sel);
                editQtyButton.setEnabled(sel);
            }
        });

        // ChangeListener: spinner shows live status
        qtySpinner.addChangeListener(e -> setStatus("Quantity set to " + qtySpinner.getValue()));

        // ActionListeners: buttons
        addButton.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeSelectedItem());
        editQtyButton.addActionListener(e -> editSelectedQuantity());
        clearButton.addActionListener(e -> clearCart());
        checkoutButton.addActionListener(e -> openCheckout());
        applyCouponButton.addActionListener(e -> applyCoupon());
        couponField.addActionListener(e -> applyCoupon()); // Enter key in the coupon field

        // MouseListener: double-click on cart row edits quantity
        cartTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && cartTable.getSelectedRow() >= 0) {
                    editSelectedQuantity();
                }
            }
        });

        // MouseListener: double-click on catalog row adds to cart
        catalogTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && catalogTable.getSelectedRow() >= 0) {
                    addToCart();
                }
            }
        });

        // KeyListener: DELETE key removes selected cart item
        cartTable.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    removeSelectedItem();
                }
            }
        });

        // WindowListener: confirm before closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    // ---------- Business logic ----------
    private Product findProduct(int id) {
        for (Product p : products) {
            if (p.id == id) return p;
        }
        return null;
    }

    private int inCart(Product p) {
        CartItem ci = cart.get(p.id);
        return ci == null ? 0 : ci.qty;
    }

    private void addToCart() {
        int row = catalogTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (Integer) catalogModel.getValueAt(row, 0);
        Product p = findProduct(id);
        int qty = (Integer) qtySpinner.getValue();
        int available = p.stock - inCart(p);

        if (qty > available) {
            JOptionPane.showMessageDialog(this,
                    "Only " + available + " unit(s) of \"" + p.name + "\" available.",
                    "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        CartItem existing = cart.get(id);
        if (existing == null) {
            cart.put(id, new CartItem(p, qty));
        } else {
            existing.qty += qty;
        }
        qtySpinner.setValue(1);
        refreshCatalog();
        refreshCart();
        setStatus(qty + " x " + p.name + " added to cart.");
    }

    private void removeSelectedItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) return;
        int id = (Integer) cartModel.getValueAt(row, 0);
        CartItem removed = cart.remove(id);
        refreshCatalog();
        refreshCart();
        setStatus(removed.product.name + " removed from cart.");
    }

    private void editSelectedQuantity() {
        int row = cartTable.getSelectedRow();
        if (row < 0) return;
        int id = (Integer) cartModel.getValueAt(row, 0);
        CartItem ci = cart.get(id);

        String input = JOptionPane.showInputDialog(this,
                "Enter new quantity for \"" + ci.product.name + "\" (0 to remove):", ci.qty);
        if (input == null) return; // cancelled
        try {
            int newQty = Integer.parseInt(input.trim());
            if (newQty < 0) throw new NumberFormatException();
            if (newQty > ci.product.stock) {
                JOptionPane.showMessageDialog(this,
                        "Only " + ci.product.stock + " unit(s) in stock.",
                        "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newQty == 0) {
                cart.remove(id);
            } else {
                ci.qty = newQty;
            }
            refreshCatalog();
            refreshCart();
            setStatus("Cart updated.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid whole number.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearCart() {
        if (cart.isEmpty()) {
            setStatus("Cart is already empty.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Remove all items from the cart?",
                "Clear Cart", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            cart.clear();
            discountPercent = 0;
            appliedCoupon = "";
            couponField.setText("");
            refreshCatalog();
            refreshCart();
            setStatus("Cart cleared.");
        }
    }

    private void applyCoupon() {
        String code = couponField.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a coupon code.", "Coupon", JOptionPane.WARNING_MESSAGE);
            return;
        }
        switch (code) {
            case "SAVE10":
                discountPercent = 10;
                break;
            case "WELCOME5":
                discountPercent = 5;
                break;
            case "FESTIVE20":
                discountPercent = 20;
                break;
            default:
                discountPercent = 0;
                appliedCoupon = "";
                refreshCart();
                JOptionPane.showMessageDialog(this, "Invalid coupon code.", "Coupon", JOptionPane.ERROR_MESSAGE);
                return;
        }
        appliedCoupon = code;
        refreshCart();
        setStatus("Coupon " + code + " applied: " + (int) discountPercent + "% off.");
    }

    private double subtotal() {
        double s = 0;
        for (CartItem ci : cart.values()) s += ci.total();
        return s;
    }

    private double discountAmount() {
        return subtotal() * discountPercent / 100.0;
    }

    private double gstAmount() {
        return (subtotal() - discountAmount()) * GST_RATE / 100.0;
    }

    private double grandTotal() {
        return subtotal() - discountAmount() + gstAmount();
    }

    private String money(double v) {
        return RS + String.format("%.2f", v);
    }

    // ---------- Refresh views ----------
    private void refreshCatalog() {
        catalogModel.setRowCount(0);
        String cat = (String) categoryBox.getSelectedItem();
        String q = searchField.getText().trim().toLowerCase();
        for (Product p : products) {
            boolean catOk = cat == null || cat.equals("All") || p.category.equals(cat);
            boolean qOk = q.isEmpty() || p.name.toLowerCase().contains(q);
            if (catOk && qOk) {
                catalogModel.addRow(new Object[]{p.id, p.name, p.category, money(p.price), p.stock - inCart(p)});
            }
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem ci : cart.values()) {
            cartModel.addRow(new Object[]{ci.product.id, ci.product.name, money(ci.product.price),
                    ci.qty, money(ci.total())});
        }
        subtotalLabel.setText(money(subtotal()));
        discountLabel.setText(discountPercent > 0
                ? "- " + money(discountAmount()) + " (" + appliedCoupon + ")" : money(0));
        gstLabel.setText(money(gstAmount()));
        totalLabel.setText(money(grandTotal()));
        checkoutButton.setEnabled(!cart.isEmpty());
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    // ---------- Checkout ----------
    private void openCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.", "Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog(this, "Checkout", true);
        dlg.setLayout(new BorderLayout(10, 10));
        ((JComponent) dlg.getContentPane()).setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameF = new JTextField(22);
        JTextField phoneF = new JTextField(22);
        JTextArea addrF = new JTextArea(3, 22);
        addrF.setLineWrap(true);
        JTextField cardF = new JTextField(22);
        cardF.setEnabled(false);

        JRadioButton cod = new JRadioButton("Cash on Delivery", true);
        JRadioButton upi = new JRadioButton("UPI");
        JRadioButton card = new JRadioButton("Credit / Debit Card");
        ButtonGroup bg = new ButtonGroup();
        bg.add(cod);
        bg.add(upi);
        bg.add(card);
        JPanel payPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        payPanel.add(cod);
        payPanel.add(upi);
        payPanel.add(card);

        // ItemListener: card number field only enabled for card payment
        card.addItemListener(e -> cardF.setEnabled(e.getStateChange() == ItemEvent.SELECTED));

        int r = 0;
        addRow(form, g, r++, "Full Name:", nameF);
        addRow(form, g, r++, "Phone (10 digits):", phoneF);
        addRow(form, g, r++, "Delivery Address:", new JScrollPane(addrF));
        addRow(form, g, r++, "Payment Method:", payPanel);
        addRow(form, g, r++, "Card Number (16 digits):", cardF);

        JLabel amount = new JLabel("Amount payable: " + money(grandTotal()));
        amount.setFont(amount.getFont().deriveFont(Font.BOLD, 15f));

        JButton place = new JButton("Place Order");
        JButton cancel = new JButton("Cancel");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(place);

        JPanel south = new JPanel(new BorderLayout());
        south.add(amount, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(south, BorderLayout.SOUTH);

        cancel.addActionListener(e -> dlg.dispose());
        place.addActionListener(e -> {
            String name = nameF.getText().trim();
            String phone = phoneF.getText().trim();
            String addr = addrF.getText().trim();
            String payment = cod.isSelected() ? "Cash on Delivery" : upi.isSelected() ? "UPI" : "Card";

            if (name.isEmpty() || addr.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Name and address are required.",
                        "Validation", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(dlg, "Enter a valid 10-digit phone number.",
                        "Validation", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (card.isSelected() && !cardF.getText().trim().matches("\\d{16}")) {
                JOptionPane.showMessageDialog(dlg, "Enter a valid 16-digit card number.",
                        "Validation", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String receipt = buildReceipt(name, phone, addr, payment);
            // reduce stock
            for (CartItem ci : cart.values()) ci.product.stock -= ci.qty;
            cart.clear();
            discountPercent = 0;
            appliedCoupon = "";
            couponField.setText("");
            dlg.dispose();
            refreshCatalog();
            refreshCart();
            showReceipt(receipt);
            setStatus("Order placed successfully. Thank you for shopping!");
        });

        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridy = row;
        g.gridx = 0;
        g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        p.add(field, g);
    }

    private String buildReceipt(String name, String phone, String addr, String payment) {
        int orderNo = 100000 + new Random().nextInt(900000);
        StringBuilder sb = new StringBuilder();
        sb.append("========== ORDER RECEIPT ==========\n");
        sb.append("Order No : ").append(orderNo).append("\n");
        sb.append("Customer : ").append(name).append("\n");
        sb.append("Phone    : ").append(phone).append("\n");
        sb.append("Address  : ").append(addr.replace("\n", ", ")).append("\n");
        sb.append("Payment  : ").append(payment).append("\n");
        sb.append("-----------------------------------\n");
        for (CartItem ci : cart.values()) {
            sb.append(String.format("%-26s x%-3d %s%n", ci.product.name, ci.qty, money(ci.total())));
        }
        sb.append("-----------------------------------\n");
        sb.append(String.format("%-30s %s%n", "Subtotal:", money(subtotal())));
        sb.append(String.format("%-30s %s%n", "Discount:", "- " + money(discountAmount())));
        sb.append(String.format("%-30s %s%n", "GST (" + (int) GST_RATE + "%):", money(gstAmount())));
        sb.append(String.format("%-30s %s%n", "GRAND TOTAL:", money(grandTotal())));
        sb.append("===================================\n");
        sb.append("Thank you for shopping with us!\n");
        return sb.toString();
    }

    private void showReceipt(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(480, 360));
        JOptionPane.showMessageDialog(this, sp, "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new ShoppingCartApp().setVisible(true);
        });
    }
}