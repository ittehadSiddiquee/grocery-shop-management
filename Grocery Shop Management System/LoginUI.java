import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class LoginUI extends JFrame {

    private RoundedJTextField usernameField;
    private JPasswordField passwordField;
    private JLabel welcomeLabel;

    public LoginUI() {
        setTitle("Grocery Shop Management System");
        setSize(1000, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel container = new JPanel(new GridLayout(1, 2));

        // Sign In Panel
        JPanel signInPanel = createSignInPanel();
        
        // Welcome Panel
        JPanel welcomePanel = createWelcomePanel();

        container.add(signInPanel);
        container.add(welcomePanel);
        add(container);
    }

    private JPanel createSignInPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        panel.add(createLabel("Sign In", 150, 10, 20));
        panel.add(createLabel("USERNAME", 50, 50, 12));
        usernameField = new RoundedJTextField(15);
        usernameField.setBounds(150, 50, 150, 30);
        panel.add(usernameField);

        panel.add(createLabel("PASSWORD", 50, 100, 12));
        passwordField = new JPasswordField();
        passwordField.setBounds(150, 100, 150, 30);
        panel.add(passwordField);

        JButton signInButton = new RoundedJButton("Sign In");
        signInButton.setBounds(150, 150, 150, 30);
        signInButton.setBackground(new Color(102, 255, 102)); // Light Green
        panel.add(signInButton);

        return panel;
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        welcomeLabel = createLabel("Welcome to Grocery Shop Management System", JLabel.CENTER, 20);
        panel.add(welcomeLabel, BorderLayout.NORTH);

        loadImage(panel);
        return panel;
    }

    private JLabel createLabel(String text, int x, int y, int fontSize) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 100, 30);
        label.setFont(new Font("Arial", Font.BOLD, fontSize));
        return label;
    }

    private JLabel createLabel(String text, int alignment, int fontSize) {
        JLabel label = new JLabel(text, alignment);
        label.setFont(new Font("Arial", Font.BOLD, fontSize));
        return label;
    }

    private void loadImage(JPanel panel) {
        try {
            BufferedImage image = ImageIO.read(new File("Login.jpg")); // Replace with your image path
            JLabel imageLabel = new JLabel(new ImageIcon(image));
            panel.add(imageLabel, BorderLayout.CENTER);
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

    // Custom JTextField with rounded corners
    static class RoundedJTextField extends JTextField {
        private Shape shape;

        public RoundedJTextField(int size) {
            super(size);
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
            super.paintComponent(g); //delete
        }

        protected void paintBorder(Graphics g) {
            g.setColor(getForeground());
            g.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
        }

        public boolean contains(int x, int y) {
            if (shape == null || !shape.getBounds().equals(getBounds())) {
                shape = new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 15, 15);
            }
            return shape.contains(x, y);
        }
    }

    // Custom JButton with rounded corners
    static class RoundedJButton extends JButton {
        private Shape shape;

        public RoundedJButton(String label) {
            super(label);
            setContentAreaFilled(false);
        }

        protected void paintComponent(Graphics g) {
            g.setColor(getModel().isArmed() ? Color.LIGHT_GRAY : getBackground());
            g.fillRoundRect(0, 0, getSize().width - 1, getSize().height - 1, 20, 20);
            super.paintComponent(g);
        }

        protected void paintBorder(Graphics g) {
            g.setColor(getForeground());
            g.drawRoundRect(0, 0, getSize().width - 1, getSize().height - 1, 20, 20);
        }

        public boolean contains(int x, int y) {
            if (shape == null || !shape.getBounds().equals(getBounds())) {
                shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            }
            return shape.contains(x, y);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginUI login = new LoginUI();
            login.setVisible(true);
        });
    }
}
