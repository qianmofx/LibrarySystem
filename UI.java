import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;

// 界面共用的颜色、字体、按钮和表格。
public class UI {
    public static final Color NAVY = new Color(22, 45, 59);
    public static final Color TEAL = new Color(0, 111, 99);
    public static final Color MUTED = new Color(82, 103, 115);
    public static final Color PALE = new Color(241, 246, 247);
    public static final Color LINE = new Color(220, 229, 231);
    public static final Color RED = new Color(171, 54, 48);
    public static final Color WHITE = Color.WHITE;

    public static Font font(int size, boolean bold) {
        return new Font("Microsoft YaHei", bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static void setup() {
        String[] keys = {"Label", "Button", "TextField", "PasswordField", "ComboBox",
                "OptionPane", "MenuItem", "CheckBox", "ToolTip"};
        for (String key : keys) {
            UIManager.put(key + ".font", font(14, false));
        }
        UIManager.put("OptionPane.okButtonText", "确定");
        UIManager.put("OptionPane.cancelButtonText", "取消");
        UIManager.put("OptionPane.yesButtonText", "确认");
        UIManager.put("OptionPane.noButtonText", "取消");
        UIManager.put("Button.select", new Color(126, 179, 172));
    }

    public static JPanel panel(LayoutManager layout, Color color) {
        JPanel p = new JPanel(layout);
        p.setBackground(color);
        return p;
    }

    public static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, size >= 18));
        label.setForeground(color);
        return label;
    }

    public static JButton button(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton primary(String text) {
        return button(text, TEAL, WHITE);
    }

    public static JButton secondary(String text) {
        return button(text, PALE, NAVY);
    }

    public static void field(JComponent c, int width) {
        c.setPreferredSize(new Dimension(width, 39));
        c.setBackground(WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), new EmptyBorder(4, 8, 4, 8)));
    }

    public static DefaultTableModel model(String... names) {
        return new DefaultTableModel(names, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model, int... widths) {
        JTable t = new JTable(model);
        t.setRowHeight(41);
        t.setFont(font(14, false));
        t.setForeground(NAVY);
        t.setShowVerticalLines(false);
        t.setGridColor(LINE);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(new Color(209, 239, 232));
        t.setSelectionForeground(TEAL);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 40));
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(PALE);
        header.setForeground(MUTED);
        header.setFont(font(13, true));
        header.setBorder(new EmptyBorder(0, 10, 0, 0));
        t.getTableHeader().setDefaultRenderer(header);
        for (int i = 0; i < widths.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 6));
                String text = value.toString();
                setToolTipText(text);
                if (!selected) {
                    setForeground(NAVY);
                    if ("在架".equals(text) || "已归还".equals(text)) {
                        setForeground(TEAL);
                    }
                    if ("借出".equals(text) || "未归还".equals(text)) {
                        setForeground(new Color(162, 87, 16));
                    }
                }
                return this;
            }
        });
        return t;
    }

    public static JScrollPane scroll(JTable t) {
        JScrollPane pane = new JScrollPane(t);
        pane.setColumnHeaderView(t.getTableHeader());
        pane.setBorder(BorderFactory.createLineBorder(LINE));
        pane.getViewport().setBackground(WHITE);
        return pane;
    }

    public static void error(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "操作提示",
                JOptionPane.WARNING_MESSAGE);
    }
}
