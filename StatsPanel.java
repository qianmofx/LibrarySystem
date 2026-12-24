import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StatsPanel extends JPanel {
    public StatsPanel(Library library, User user) {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.WHITE);
        ArrayList<Loan> records = library.history(user);
        int borrowed = library.countBorrowed();
        JPanel cards = UI.panel(new GridLayout(1, 4, 12, 0), UI.WHITE);
        cards.add(number("馆藏总数", library.size()));
        cards.add(number("目前在架", library.size() - borrowed));
        cards.add(number("目前借出", borrowed));
        cards.add(number(user.isAdmin() ? "累计借阅次数" : "我的借阅次数", records.size()));
        add(cards, BorderLayout.NORTH);

        DefaultTableModel model = UI.model("图书分类", "馆藏册数", "在架册数", "借出册数");
        for (String type : library.categories()) {
            int total = library.search("", type, "").size();
            int out = library.search("", type, "借出").size();
            model.addRow(new Object[]{type, total, total - out, out});
        }
        JTable table = UI.table(model, 260, 150, 150, 150);
        add(UI.scroll(table), BorderLayout.CENTER);
        int returned = 0;
        for (Loan loan : records) {
            if (!loan.isActive()) {
                returned++;
            }
        }
        String scope = user.isAdmin() ? "全部读者" : "我的记录";
        String summary = scope + "    /    已归还 " + returned + " 次    ·    未归还 "
                + (records.size() - returned) + " 册";
        add(UI.label(summary, 15, UI.TEAL), BorderLayout.SOUTH);
    }

    private JPanel number(String label, int value) {
        JPanel block = UI.panel(new GridLayout(2, 1), UI.PALE);
        block.setBorder(BorderFactory.createEmptyBorder(12, 16, 14, 10));
        block.add(UI.label(label, 14, UI.MUTED));
        block.add(UI.label(String.valueOf(value), 28, UI.TEAL));
        return block;
    }
}
