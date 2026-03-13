import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class ShoppingDAO {

    // ==================== HELPER ====================

    private DefaultTableModel executeQuery(String sql) throws SQLException {
        DefaultTableModel model = new DefaultTableModel();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            for (int i = 1; i <= colCount; i++) model.addColumn(meta.getColumnLabel(i));
            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 1; i <= colCount; i++) row[i - 1] = rs.getObject(i);
                model.addRow(row);
            }
        }
        return model;
    }

    // ==================== 5 REPORT QUERIES ====================

    public DefaultTableModel getUniqueCities() throws SQLException {
        return executeQuery("SELECT DISTINCT c.city AS 'City' FROM Customers c "
                + "JOIN Orders o ON c.customer_id = o.customer_id ORDER BY c.city");
    }

    public DefaultTableModel getTotalQuantityPerProduct() throws SQLException {
        return executeQuery("SELECT p.product_name AS 'Product Name', SUM(o.quantity) AS 'Total Quantity' "
                + "FROM Products p JOIN Orders o ON p.product_id = o.product_id "
                + "GROUP BY p.product_name ORDER BY SUM(o.quantity) DESC");
    }

    public DefaultTableModel getCustomersAbove5000() throws SQLException {
        return executeQuery("SELECT DISTINCT c.customer_name AS 'Customer Name' FROM Customers c "
                + "JOIN Orders o ON c.customer_id = o.customer_id "
                + "JOIN Products p ON o.product_id = p.product_id WHERE p.price > 5000 ORDER BY c.customer_name");
    }

    public DefaultTableModel getOrderDetails() throws SQLException {
        return executeQuery("SELECT c.customer_name AS 'Customer Name', p.product_name AS 'Product Name', "
                + "p.category AS 'Category', o.quantity AS 'Quantity', o.order_date AS 'Order Date' "
                + "FROM Orders o JOIN Customers c ON o.customer_id = c.customer_id "
                + "JOIN Products p ON o.product_id = p.product_id ORDER BY o.order_date");
    }

    public DefaultTableModel getHighestPricedProduct() throws SQLException {
        return executeQuery("SELECT product_name AS 'Product Name', category AS 'Category', "
                + "price AS 'Price (Rs.)' FROM Products WHERE price = (SELECT MAX(price) FROM Products)");
    }

    // ==================== CRUD – PRODUCTS ====================

    public DefaultTableModel getAllProducts() throws SQLException {
        return executeQuery("SELECT product_id AS 'ID', product_name AS 'Product Name', "
                + "category AS 'Category', price AS 'Price (Rs.)' FROM Products ORDER BY product_id");
    }

    public void addProduct(String name, String category, double price) throws SQLException {
        String sql = "INSERT INTO Products (product_name, category, price) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.executeUpdate();
        }
    }

    public void updateProduct(int id, String name, String category, double price) throws SQLException {
        String sql = "UPDATE Products SET product_name=?, category=?, price=? WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM Products WHERE product_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ==================== CRUD – CUSTOMERS ====================

    public DefaultTableModel getAllCustomers() throws SQLException {
        return executeQuery("SELECT customer_id AS 'ID', customer_name AS 'Customer Name', "
                + "city AS 'City' FROM Customers ORDER BY customer_id");
    }

    public void addCustomer(String name, String city) throws SQLException {
        String sql = "INSERT INTO Customers (customer_name, city) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, city);
            ps.executeUpdate();
        }
    }

    public void updateCustomer(int id, String name, String city) throws SQLException {
        String sql = "UPDATE Customers SET customer_name=?, city=? WHERE customer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, city);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void deleteCustomer(int id) throws SQLException {
        String sql = "DELETE FROM Customers WHERE customer_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ==================== CRUD – ORDERS ====================

    public DefaultTableModel getAllOrders() throws SQLException {
        return executeQuery("SELECT o.order_id AS 'ID', c.customer_name AS 'Customer', "
                + "p.product_name AS 'Product', o.quantity AS 'Quantity', o.order_date AS 'Order Date' "
                + "FROM Orders o JOIN Customers c ON o.customer_id = c.customer_id "
                + "JOIN Products p ON o.product_id = p.product_id ORDER BY o.order_id");
    }

    public void addOrder(int customerId, int productId, int qty, String orderDate) throws SQLException {
        String sql = "INSERT INTO Orders (customer_id, product_id, quantity, order_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.setString(4, orderDate);
            ps.executeUpdate();
        }
    }

    public void updateOrder(int id, int customerId, int productId, int qty, String orderDate) throws SQLException {
        String sql = "UPDATE Orders SET customer_id=?, product_id=?, quantity=?, order_date=? WHERE order_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.setString(4, orderDate);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void deleteOrder(int id) throws SQLException {
        String sql = "DELETE FROM Orders WHERE order_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
