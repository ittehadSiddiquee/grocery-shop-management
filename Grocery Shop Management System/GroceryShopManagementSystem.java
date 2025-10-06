import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class GroceryShopManagementSystem {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginUI()); 
    }

    // Item class to represent a grocery item
    static class Item {
        String name;
        int quantity;
        double buyingPrice;
        double sellingPrice;

        public Item(String name, int quantity, double buyingPrice, double sellingPrice) {
            this.name = name;
            this.quantity = quantity;
            this.buyingPrice = buyingPrice;
            this.sellingPrice = sellingPrice;
        }
    }

    // FileHandler class to manage file operations
    static class FileHandler {
        private static final String DATA_FILE = "grocery_data.txt";

        // Read items from the data file
        public static List<Item> readItems() {
            List<Item> items = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 4) {
                        String name = parts[0].trim();
                        int quantity = Integer.parseInt(parts[1].trim());
                        double buyingPrice = Double.parseDouble(parts[2].trim());
                        double sellingPrice = Double.parseDouble(parts[3].trim());
                        items.add(new Item(name, quantity, buyingPrice, sellingPrice));
                    }
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error reading data from file.");
            }
            return items;
        }

        // Write items to the data file
        public static void writeItems(List<Item> items) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
                for (Item item : items) {
                    writer.println(item.name + "," + item.quantity + "," + item.buyingPrice + "," + item.sellingPrice);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error writing data to file.");
            }
        }
    }

    static class UpdateDialog extends JDialog {
        private JTextField nameField, quantityField, buyingPriceField, sellingPriceField;
        private JButton updateButton, cancelButton;
        private int selectedRow; // To keep track of which row is being updated

        public UpdateDialog(JFrame parent, Item item, int selectedRow) {
            super(parent, "Update Item", true); // Modal dialog
            this.selectedRow = selectedRow;

            // Initialize components
            nameField = new JTextField(item.name);
            quantityField = new JTextField(String.valueOf(item.quantity));
            buyingPriceField = new JTextField(String.valueOf(item.buyingPrice));
            sellingPriceField = new JTextField(String.valueOf(item.sellingPrice));
            updateButton = new JButton("Update");
            cancelButton = new JButton("Cancel");

            // Layout
            setLayout(new GridLayout(5, 2, 10, 10));
            add(new JLabel("Name:"));
            add(nameField);
            add(new JLabel("Quantity:"));
            add(quantityField);
            add(new JLabel("Buying Price:"));
            add(buyingPriceField);
            add(new JLabel("Selling Price:"));
            add(sellingPriceField);
            add(updateButton);
            add(cancelButton);

            // Action listeners
            updateButton.addActionListener(e -> {
                try {
                    String name = nameField.getText();
                    int quantity = Integer.parseInt(quantityField.getText());
                    double buyingPrice = Double.parseDouble(buyingPriceField.getText());
                    double sellingPrice = Double.parseDouble(sellingPriceField.getText());

                    // Update the item in the main window's list
                    ((MainWindow) parent).updateItemInList(selectedRow, new Item(name, quantity, buyingPrice, sellingPrice));
                    dispose(); // Close the dialog
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input. Please enter numeric values for quantity, buying price, and selling price.");
                }
            });

            cancelButton.addActionListener(e -> dispose());

            pack();
            setLocationRelativeTo(parent);
        }
    }

    // MainWindow class for the main application interface
    static class MainWindow extends JFrame {
        private DefaultTableModel tableModel;
        private JTable table;
        private JTextField nameField, quantityField, buyingPriceField, sellingPriceField, searchField;
        private JButton addButton, updateButton, deleteButton, searchButton, contributorsButton, logoutButton;
        private List<Item> items;

        public MainWindow() {
            setTitle("Grocery Shop Management");
            setSize(800, 800);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            // Load items from file
            items = FileHandler.readItems();

            // Create the table model for the spreadsheet
            tableModel = new DefaultTableModel(new Object[]{"No.", "Name", "Quantity", "Buying Price", "Selling Price"}, 0);
            table = new JTable(tableModel);
            updateTableModel();

            // Create UI components
            nameField = new JTextField();
            quantityField = new JTextField();
            buyingPriceField = new JTextField();
            sellingPriceField = new JTextField();
            searchField = new JTextField(10); // Initialize search field
            searchButton = new JButton("Search");

            addButton = new JButton("Add");
            updateButton = new JButton("Update");
            deleteButton = new JButton("Delete");
			contributorsButton = new JButton("Contributors");
			logoutButton = new JButton("Log Out");

            // Layout components
            JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
            inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            inputPanel.add(new JLabel("Name:"));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("Quantity:"));
            inputPanel.add(quantityField);
            inputPanel.add(new JLabel("Buying Price:"));
            inputPanel.add(buyingPriceField);
            inputPanel.add(new JLabel("Selling Price:"));
            inputPanel.add(sellingPriceField);

            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(addButton);
            buttonPanel.add(updateButton);
            buttonPanel.add(deleteButton);
			buttonPanel.add(contributorsButton);
			buttonPanel.add(logoutButton);

            // Create search panel
            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            searchPanel.add(new JLabel("Search:"));
            searchPanel.add(searchField);
            searchPanel.add(searchButton);

            JScrollPane scrollPane = new JScrollPane(table);

            // Create a panel to hold the image and input panel
            JPanel topPanel = new JPanel(new BorderLayout());

            // Load the image
            BufferedImage image = null;
            try {
                image = ImageIO.read(new File("Dashboard.jpg")); // Replace with your image path
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading image.");
            }

            // Add the image to a JLabel
            if (image != null) {
                JLabel imageLabel = new JLabel(new ImageIcon(image));
                topPanel.add(imageLabel, BorderLayout.NORTH);
            }

            topPanel.add(inputPanel, BorderLayout.SOUTH);

            // Update the layout
            setLayout(new BorderLayout());
            add(topPanel, BorderLayout.NORTH); // Add the top panel with image and input
            add(scrollPane, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            topPanel.add(searchPanel, BorderLayout.CENTER);

            // Add action listeners
            addButton.addActionListener(e -> addItem());
            updateButton.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    Item selectedItem = items.get(selectedRow);
                    new UpdateDialog(MainWindow.this, selectedItem, selectedRow).setVisible(true); 
                } else {
                    JOptionPane.showMessageDialog(this, "Please select an item to update.");
                }
            });
            deleteButton.addActionListener(e -> deleteItem());
            searchButton.addActionListener(e -> searchItem());
			contributorsButton.addActionListener(e -> showContributors());
			
			logoutButton.addActionListener(e -> {
            dispose(); // Close the MainWindow
            SwingUtilities.invokeLater(() -> new LoginUI()); // Open the LoginUI
        });

            // Styling (Updated colors)
            getContentPane().setBackground(Color.LIGHT_GRAY);
            inputPanel.setOpaque(true);
            inputPanel.setBackground(Color.LIGHT_GRAY);
            scrollPane.setOpaque(true);
            scrollPane.setBackground(Color.LIGHT_GRAY);
            buttonPanel.setOpaque(true);
            buttonPanel.setBackground(Color.LIGHT_GRAY); 
            table.setOpaque(true);
            table.setBackground(Color.LIGHT_GRAY); 
            addButton.setBackground(Color.BLUE);
            addButton.setForeground(Color.WHITE);
            updateButton.setBackground(Color.BLUE);
            updateButton.setForeground(Color.WHITE);
            deleteButton.setBackground(Color.BLUE);
            deleteButton.setForeground(Color.WHITE);
            searchButton.setBackground(Color.BLUE); 
            searchButton.setForeground(Color.WHITE);
            contributorsButton.setBackground(Color.BLUE); 
            contributorsButton.setForeground(Color.WHITE);
            logoutButton.setBackground(Color.BLUE); 
            logoutButton.setForeground(Color.WHITE);			
			

            setVisible(true);
        }

        // Update the table model
        private void updateTableModel() {
            tableModel.setRowCount(0); // Clear existing rows
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                tableModel.addRow(new Object[]{i + 1, item.name, item.quantity, item.buyingPrice, item.sellingPrice});
            }
        }

        // Add a new item
        private void addItem() {
            try {
                String name = nameField.getText();
                int quantity = Integer.parseInt(quantityField.getText());
                double buyingPrice = Double.parseDouble(buyingPriceField.getText());
                double sellingPrice = Double.parseDouble(sellingPriceField.getText());

                Item newItem = new Item(name, quantity, buyingPrice, sellingPrice);
                items.add(newItem);
                FileHandler.writeItems(items);
                updateTableModel();
                clearInputFields();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid input. Please enter numeric values for quantity, buying price, and selling price.");
            }
        }

        // Delete the selected item
        private void deleteItem() {
     int selectedRow = table.getSelectedRow(); // Get the selected row
    
	if (selectedRow != -1) { // Check if a row is selected
        // Show a confirmation dialog
        int response = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this item?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (response == JOptionPane.YES_OPTION) { // If user clicks "Yes"
            items.remove(selectedRow); // Remove the item from the list
            updateTableModel(); // Update the table to reflect the changes
            FileHandler.writeItems(items); // Save the updated list to file
            JOptionPane.showMessageDialog(this, "Item deleted successfully.");
        }
    } else {
        JOptionPane.showMessageDialog(this, "Please select an item to delete.");
    }
}

        // Search for an item
        private void searchItem() {
            String query = searchField.getText().toLowerCase();
            tableModel.setRowCount(0); // Clear existing rows
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                if (item.name.toLowerCase().contains(query)) {
                    tableModel.addRow(new Object[]{i + 1, item.name, item.quantity, item.buyingPrice, item.sellingPrice});
                }
            }
        }

        // Clear input fields
        private void clearInputFields() {
            nameField.setText("");
            quantityField.setText("");
            buyingPriceField.setText("");
            sellingPriceField.setText("");
        }

        // Update item in list
        public void updateItemInList(int rowIndex, Item updatedItem) {
            items.set(rowIndex, updatedItem);
            FileHandler.writeItems(items);
            updateTableModel();
        }
		//Contributors
		private void showContributors(){
			String[] contributors = {
        "1.Ittehad Siddiquee (ID: 23-54806-3)",
        "2.MD. Hasibul Hasan Hasib (ID: 23-54586-3)",
        "3.Atik Rahman (ID: 23-55135-3)",
        "4.Radia Hassan Zarin (ID: 23-55065-3)"
        };

        JOptionPane.showMessageDialog(this, String.join("\n", contributors), "Project Contributors", JOptionPane.INFORMATION_MESSAGE);
    }
    }

    // Login UI class
   static class LoginUI extends JFrame {
        private RoundedJTextField usernameField;
        private JPasswordField passwordField;
        private JLabel welcomeLabel;

        public LoginUI() {
            setTitle("Grocery Shop Management System");
            setSize(1000, 400);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null); // Center the window

            JPanel container = new JPanel(new GridLayout(1, 2)); // Split into two panels

            // Left side: Sign In Panel
            JPanel signInPanel = createSignInPanel();
            
            // Right side: Welcome Panel with image
            JPanel welcomePanel = createWelcomePanel();

            container.add(signInPanel);
            container.add(welcomePanel);
            add(container); // Add both panels to the frame

            setVisible(true);
        }

        // Create the Sign In Panel
        private JPanel createSignInPanel() {
            JPanel panel = new JPanel(null); // Use absolute layout for precise positioning
            panel.setBackground(Color.WHITE);

            panel.add(createLabel("Sign In", 150, 10, 20)); // Title label
            panel.add(createLabel("USERNAME", 50, 50, 12));
            usernameField = new RoundedJTextField(15); // Custom text field with rounded corners
            usernameField.setBounds(150, 50, 150, 30); // Set bounds for the text field
            panel.add(usernameField);

            panel.add(createLabel("PASSWORD", 50, 100, 12));
            passwordField = new JPasswordField();
            passwordField.setBounds(150, 100, 150, 30); // Set bounds for the password field
            panel.add(passwordField);

            // Sign In button
            JButton signInButton = new RoundedJButton("Sign In");
            signInButton.setBounds(150, 150, 150, 30);
            signInButton.setBackground(new Color(102, 255, 102)); // Light Green
            signInButton.addActionListener(e -> validateLogin()); // Action listener for login validation
            panel.add(signInButton);

            return panel;
        }

        // Create the Welcome Panel with an image
        private JPanel createWelcomePanel() {
            JPanel panel = new JPanel(new BorderLayout());
            welcomeLabel = createLabel("Welcome to Grocery Shop Management System", JLabel.CENTER, 20); // Centered title
            panel.add(welcomeLabel, BorderLayout.NORTH);

            // Load and display the image
            loadImage(panel);

            return panel;
        }

        // Create label helper method
        private JLabel createLabel(String text, int x, int y, int fontSize) {
            JLabel label = new JLabel(text);
            label.setBounds(x, y, 100, 30); // Set position and size
            label.setFont(new Font("Arial", Font.BOLD, fontSize)); // Set font
            return label;
        }

        // Overloaded method for centered label
        private JLabel createLabel(String text, int alignment, int fontSize) {
            JLabel label = new JLabel(text, alignment);
            label.setFont(new Font("Arial", Font.BOLD, fontSize));
            return label;
        }

        // Load image method for Welcome Panel
        private void loadImage(JPanel panel) {
            try {
                BufferedImage image = ImageIO.read(new File("Login.jpg")); // Ensure the image file exists in the project folder
                JLabel imageLabel = new JLabel(new ImageIcon(image));
                panel.add(imageLabel, BorderLayout.CENTER);

                // Resize the image when the panel size changes
                panel.addComponentListener(new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        Image scaledImage = image.getScaledInstance(panel.getWidth(), panel.getHeight(), Image.SCALE_SMOOTH);
                        imageLabel.setIcon(new ImageIcon(scaledImage));
                    }
                });
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading image: " + e.getMessage());
            }
        }

        // Validate the login credentials
        private void validateLogin() {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            // Custom login logic (you can replace this with actual logic from a file/database)
            if (username.equals("admin") && password.equals("1234")) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose(); // Close the login window
                new MainWindow(); // Open the main window
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password");
            }
        }

        // Custom JTextField with rounded corners
        static class RoundedJTextField extends JTextField {
            private Shape shape;

            public RoundedJTextField(int size) {
                super(size);
                setOpaque(false); // Make it transparent
            }

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                g.setColor(getForeground());
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }

            @Override
            public boolean contains(int x, int y) {
                if (shape == null || !shape.getBounds().equals(getBounds())) {
                    shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                }
                return shape.contains(x, y);
            }
        }

        // Custom JButton with rounded corners
        static class RoundedJButton extends JButton {
            private Shape shape;

            public RoundedJButton(String label) {
                super(label);
                setContentAreaFilled(false); // Make it transparent
            }

            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getModel().isArmed() ? Color.LIGHT_GRAY : getBackground());
                g.fillRoundRect(0, 0, getSize().width - 1, getSize().height - 1, 20, 20);
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                g.setColor(getForeground());
                g.drawRoundRect(0, 0, getSize().width - 1, getSize().height - 1, 20, 20);
            }

            @Override
            public boolean contains(int x, int y) {
                if (shape == null || !shape.getBounds().equals(getBounds())) {
                    shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                }
                return shape.contains(x, y);
            }
        }
    }
}
