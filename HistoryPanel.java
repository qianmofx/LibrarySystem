import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class HistoryPanel extends JPanel {
    private final Library library;
    private final User user;
    private final JComboBox<String> filter = new JComboBox<>(
            new String[]{"全部记录", "未归还", "已归还"});
    private final DefaultTableModel model = UI.model("编号", "借出时书名", "读者", "借出时间", "归还时间");
    private final JTable table = UI.table(model, 58, 200, 120, 165, 165);
    private final JLabel count = UI.label("", 14, UI.MUTED);

    public HistoryPanel(Library library, User user) {
        this.library = library;
        this.user = user;
        setBackground(UI.WHITE);
        setLayout(new BorderLayout(0, 15));
        JPanel top = UI.panel(new BorderLayout(), UI.WHITE);
        filter.setPreferredSize(new Dimension(150, 39));
        filter.addActionListener(e -> refresh());
        top.add(filter, BorderLayout.WEST);
        top.add(count, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(UI.scroll(table), BorderLayout.CENTER);
        JPanel bottom = UI.panel(new BorderLayout(), UI.WHITE);
        JButton back = UI.primary("归还选中图书");
        back.addActionListener(e -> giveBack());
        bottom.add(back, BorderLayout.WEST);
        String tip = user.isAdmin() ? "全部读者的借阅记录" : "仅显示自己的借阅记录";
        bottom.add(UI.label(tip + "，最近借出的排在前面。", 13, UI.MUTED), BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (Loan loan : library.history(user)) {
            if (filter.getSelectedIndex() == 1 && !loan.isActive()) {
                continue;
            }
            if (filter.getSelectedIndex() == 2 && loan.isActive()) {
                continue;
            }
            String end = loan.isActive() ? "未归还" : loan.getEnd();
            model.addRow(new Object[]{loan.getBookId(), loan.getTitle(),
                    loan.getReader(), loan.getStart(), end});
        }
        count.setText("共 " + model.getRowCount() + " 条记录");
    }

    private void giveBack() {
        int row = table.getSelectedRow();
        if (row < 0 || !"未归还".equals(model.getValueAt(row, 4))) {
            UI.error(this, new IllegalArgumentException("请选中一条未归还的记录。"));
            return;
        }
        try {
            library.giveBack(user, (int) model.getValueAt(row, 0));
            refresh();
            count.setText("还书成功，已保存。    " + count.getText());
        } catch (IOException | IllegalArgumentException e) {
            UI.error(this, e);
        }
    }
}
