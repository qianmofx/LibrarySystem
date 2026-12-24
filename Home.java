import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Home extends JPanel {
    private final Library library;
    private final User user;
    private final JButton[] tabs = new JButton[3];
    private final JPanel body = UI.panel(new BorderLayout(0, 18), UI.WHITE);
    private final String[] titles = {"馆藏图书", "借阅记录", "借阅统计"};

    public Home(Main window, Library library, User user) {
        this.library = library;
        this.user = user;
        setLayout(new BorderLayout());
        if (!user.isAdmin()) {
            titles[1] = "我的借阅";
        }
        JPanel side = UI.panel(new BorderLayout(), UI.NAVY);
        side.setPreferredSize(new Dimension(180, 0));
        side.setBorder(new EmptyBorder(26, 14, 22, 14));
        JPanel menu = UI.panel(new GridLayout(0, 1, 0, 9), UI.NAVY);
        menu.add(UI.label("  图书管理系统", 19, UI.WHITE));
        menu.add(UI.label("  第 14 组  /  班级书架", 13, new Color(169, 203, 204)));
        menu.add(new JLabel());
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i] = UI.button(titles[i], UI.NAVY, UI.WHITE);
            tabs[i].setHorizontalAlignment(SwingConstants.LEFT);
            tabs[i].addActionListener(e -> showPage(index));
            menu.add(tabs[i]);
        }
        side.add(menu, BorderLayout.NORTH);
        JPanel profile = UI.panel(new GridLayout(2, 1, 0, 8), UI.NAVY);
        String role = user.isAdmin() ? "管理员" : "读者";
        profile.add(UI.label("  " + role + "   " + user.getName(), 14, UI.WHITE));
        JButton logout = UI.button("退出登录", new Color(43, 69, 82), UI.WHITE);
        logout.addActionListener(e -> window.logout());
        profile.add(logout);
        side.add(profile, BorderLayout.SOUTH);
        add(side, BorderLayout.WEST);
        body.setBorder(new EmptyBorder(28, 26, 24, 26));
        add(body, BorderLayout.CENTER);
        showPage(0);
    }

    // 切换页面时重新读取集合，避免显示修改前的统计数字。
    public void showPage(int index) {
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setBackground(i == index ? UI.TEAL : UI.NAVY);
        }
        body.removeAll();
        body.add(UI.label(titles[index], 25, UI.NAVY), BorderLayout.NORTH);
        if (index == 0) {
            body.add(new CatalogPanel(library, user));
        } else if (index == 1) {
            body.add(new HistoryPanel(library, user));
        } else {
            body.add(new StatsPanel(library, user));
        }
        body.revalidate();
        body.repaint();
    }
}
