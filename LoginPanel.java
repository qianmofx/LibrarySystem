import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final JTextField account = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JLabel hint = UI.label(" ", 13, UI.RED);
    final JButton loginButton = UI.primary("登  录");

    public LoginPanel(Main window) {
        setLayout(new GridLayout(1, 2));
        JPanel left = UI.panel(new GridBagLayout(), UI.NAVY);
        JPanel right = UI.panel(new GridBagLayout(), UI.WHITE);
        add(left);
        add(right);
        JPanel brand = UI.panel(null, UI.NAVY);
        brand.setPreferredSize(new Dimension(360, 410));
        left.add(brand);
        place(brand, UI.label("杭州师范大学     /     第 14 组", 15, UI.WHITE), 0, 10, 350, 30);
        place(brand, UI.label("图书管理系统", 42, UI.WHITE), 0, 75, 360, 75);
        place(brand, UI.label("班级图书角   ·   馆藏与借阅登记", 16,
                new Color(163, 212, 203)), 0, 156, 360, 30);
        // 用不同高度的色块画一排书脊。
        int[] heights = {110, 144, 122, 90, 140, 158, 132, 104, 124};
        Color[] colors = {new Color(79, 174, 158), new Color(239, 182, 104),
                new Color(215, 232, 225), new Color(68, 114, 132)};
        for (int i = 0; i < heights.length; i++) {
            JPanel spine = UI.panel(new BorderLayout(), colors[i % 4]);
            place(brand, spine, i * 40, 386 - heights[i], 33, heights[i]);
        }

        JPanel form = UI.panel(null, UI.WHITE);
        form.setPreferredSize(new Dimension(350, 416));
        right.add(form);
        place(form, UI.label("登录账户", 26, UI.NAVY), 0, 0, 350, 45);
        place(form, UI.label("账号", 14, UI.MUTED), 0, 62, 350, 25);
        place(form, UI.label("密码", 14, UI.MUTED), 0, 150, 350, 25);
        UI.field(account, 350);
        UI.field(password, 350);
        place(form, account, 0, 92, 350, 43);
        place(form, password, 0, 180, 350, 43);
        place(form, hint, 0, 225, 350, 30);
        place(form, loginButton, 0, 260, 350, 45);
        place(form, UI.label("演示账户", 14, UI.TEAL), 0, 330, 350, 24);
        place(form, UI.label("管理员    admin  /  admin123", 14, UI.MUTED), 0, 358, 350, 24);
        place(form, UI.label("读者        reader 或 reader2  /  123456", 14, UI.MUTED), 0, 384, 350, 24);
        loginButton.addActionListener(e -> login(window));
    }

    private void place(JPanel panel, JComponent item, int x, int y, int w, int h) {
        item.setBounds(x, y, w, h);
        panel.add(item);
    }

    private void login(Main window) {
        try {
            User user = User.login(account.getText().strip(), new String(password.getPassword()));
            window.enter(user);
        } catch (IllegalArgumentException e) {
            hint.setText(e.getMessage());
            password.setText("");
            password.requestFocusInWindow();
        }
    }
}
