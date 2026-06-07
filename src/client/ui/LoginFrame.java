package client;

import client.ui.RegisterDialog;
import client.ui.component.BackgroundPanel;

import javax.swing.*;
import java.awt.*;
import java.sql.*;


//登入界面
public class LoginFrame extends JFrame{
    private static final String URL =
            "jdbc:mysql://localhost:3306/stocksim?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei&characterEncoding=utf8";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "123456";

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    public LoginFrame() {
        setTitle("Stock 股票虚拟投资模拟系统");
        setSize(1920, 1080);
        setLocationRelativeTo(null);//居中
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//点“X"关闭
        setResizable(false);//禁止调节大小

        initComponents();//用于初始化界面ui
        bindEvents();

    }
    private void initComponents() {
        //JPanel root = new JPanel();//背景板
        BackgroundPanel root = new BackgroundPanel("src/resources/images/login_bg.jpg");
        root.setLayout(null);
        //root.setBackground(new Color(254, 253, 250));//颜色

        JLabel titleLabel = new JLabel("StockSim 股票虚拟投资模拟系统", SwingConstants.CENTER);//中文标题
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 42));
        titleLabel.setBounds(610, 180, 700, 60);
        root.add(titleLabel);

        JLabel subTitleLabel = new JLabel("Virtual Stock Trading Simulation", SwingConstants.CENTER);//英文标题
        subTitleLabel.setFont(new Font("Arial", Font.PLAIN, 22));
        subTitleLabel.setForeground(new Color(90, 90, 90));
        subTitleLabel.setBounds(735, 245, 450, 40);
        root.add(subTitleLabel);

        JPanel loginPanel = new JPanel();//登录界面子背景版
        loginPanel.setLayout(null);
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBounds(690, 340, 540, 360);
        loginPanel.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(220, 225, 230)));//子背景颜色
        root.add(loginPanel);

        JLabel loginTitleLabel = new JLabel("用户登录", SwingConstants.CENTER);//登入文字
        loginTitleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 26));
        loginTitleLabel.setBounds(200, 35, 140, 40);
        loginPanel.add(loginTitleLabel);

        JLabel usernameLabel = new JLabel("用户名：");//用户名文字
        usernameLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        usernameLabel.setBounds(80, 110, 100, 35);
        loginPanel.add(usernameLabel);

        usernameField = new JTextField();//账号框
        usernameField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        usernameField.setBounds(170, 110, 280, 38);
        loginPanel.add(usernameField);

        JLabel passwordLabel = new JLabel("密码：");//密码文字
        passwordLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        passwordLabel.setBounds(80, 170, 100, 35);
        loginPanel.add(passwordLabel);

        passwordField = new JPasswordField();//密码框
        passwordField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        passwordField.setBounds(170, 170, 280, 38);
        loginPanel.add(passwordField);

        loginButton = new JButton("登录");
        loginButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        loginButton.setBounds(120, 250, 130, 45);
        loginPanel.add(loginButton);

        registerButton = new JButton("注册");
        registerButton.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        registerButton.setBounds(290, 250, 130, 45);
        loginPanel.add(registerButton);

        JLabel tipLabel = new JLabel("测试账号：admin    密码：123456");
        tipLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        tipLabel.setForeground(new Color(120, 120, 120));
        tipLabel.setBounds(170, 310, 260, 25);
        loginPanel.add(tipLabel);//mysql 建立以后删去

        setContentPane(root);//替换旧内容板
    }
    private void bindEvents(){
        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e -> {
            RegisterDialog registerDialog = new RegisterDialog(LoginFrame.this);
            registerDialog.setVisible(true);
        });
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名");
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入密码");
            return;
        }

        // 这里开始连接 MySQL，不再使用假登录
        // users 表里必须 username/password 匹配，并且 status 是 active，才允许登录
        String sql = "SELECT role FROM users WHERE username = ? AND password = ? AND status = 'active'";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    JOptionPane.showMessageDialog(this, "登录成功，角色：" + role);

                    MainFrame mainFrame = new MainFrame(username);
                    mainFrame.setVisible(true);

                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "用户名或密码错误，或账号已被禁用");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "数据库连接失败：" + e.getMessage());
        }
    }
}

