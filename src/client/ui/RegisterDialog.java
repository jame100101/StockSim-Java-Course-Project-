package client.ui;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.sql.*;

public class RegisterDialog extends JDialog {//注册界面使用对话框
    // 数据库连接信息，和 LoginFrame / MainFrame 保持一致
    private static final String URL =
            "jdbc:mysql://localhost:3306/stocksim?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei&characterEncoding=utf8";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "123456";

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;//确认密码
    private JButton registerButton;
    private JButton cancelButton;
    public RegisterDialog(JFrame owner) {//绑定原窗口，层级锁定，必在主窗口之上
        super(owner, "注册账号", true);//强行开启

        setSize(520, 420);
        setLocationRelativeTo(owner);//依旧居中
        setResizable(false);

        initComponents();
        bindEvents();
    }
    private void initComponents() {
        JPanel root = new JPanel();
        root.setLayout(null);
        root.setBackground(new Color(254, 253, 250));

        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 28));
        titleLabel.setBounds(200, 35, 140, 40);
        root.add(titleLabel);

        JLabel usernameLabel = new JLabel("用户名：");
        usernameLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        usernameLabel.setBounds(80, 105, 100, 35);
        root.add(usernameLabel);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        usernameField.setBounds(180, 105, 250, 38);
        root.add(usernameField);

        JLabel passwordLabel = new JLabel("密码：");
        passwordLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        passwordLabel.setBounds(80, 165, 100, 35);
        root.add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        passwordField.setBounds(180, 165, 250, 38);
        root.add(passwordField);

        JLabel confirmPasswordLabel = new JLabel("确认密码：");
        confirmPasswordLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        confirmPasswordLabel.setBounds(80, 225, 100, 35);
        root.add(confirmPasswordLabel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        confirmPasswordField.setBounds(180, 225, 250, 38);
        root.add(confirmPasswordField);

        registerButton = new JButton("注册");
        registerButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        registerButton.setBounds(115, 310, 120, 45);
        root.add(registerButton);

        cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        cancelButton.setBounds(285, 310, 120, 45);
        root.add(cancelButton);

        setContentPane(root);
    }

    private void bindEvents() {
        registerButton.addActionListener(e -> register());//点击注册
        cancelButton.addActionListener(e -> dispose());//点取消关闭窗口
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }

    private void register() {
        String username = usernameField.getText().trim();//避免前后空格
        String password = new String(passwordField.getPassword());//防止密码在内存中泄露
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if(username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入全部信息");
            return;
        }
        if (username.length() < 3 || username.length() > 20) {
            JOptionPane.showMessageDialog(this, "用户名长度必须在 3 到 20 个字符之间");
            return;
        }

        if (password.length() < 6 || password.length() > 20) {
            JOptionPane.showMessageDialog(this, "密码长度必须在 6 到 20 个字符之间");
            return;
        }
        if(!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致");
            return;
        }

        String checkSql = "SELECT id FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users(username, password, role, cash, initial_cash, status) VALUES (?, ?, 'user', 100000.00, 100000.00, 'active')";

        try (Connection conn = getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setString(1, username);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "用户名已存在，请换一个用户名");
                    return;
                }
            }

            try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                insertPs.setString(1, username);
                insertPs.setString(2, password);
                insertPs.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "注册成功，可以返回登录");
            dispose();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "注册失败，数据库错误：" + e.getMessage());
        }
    }
}

