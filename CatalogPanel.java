import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class CatalogPanel extends JPanel {
    private final Library library;
    private final User user;
    private final JTextField keyword = new JTextField();
    private final JComboBox<String> category = new JComboBox<>();
    private final JComboBox<String> status = new JComboBox<>(new String[]{"全部状态", "在架", "借出"});
    private final DefaultTableModel model = UI.model("编号", "书名", "作者", "分类", "状态");
    private final JTable table = UI.table(model, 70, 265, 190, 115, 85);
    private final JLabel message = UI.label("", 13, UI.MUTED);
    private boolean updating;

    public CatalogPanel(Library library, User user) {
        this.library = library;
        this.user = user;
        setBackground(UI.WHITE);
        setLayout(new BorderLayout(0, 14));
        add(filters(), BorderLayout.NORTH);
        add(UI.scroll(table), BorderLayout.CENTER);
        add(actions(), BorderLayout.SOUTH);
        loadCategories();
        refresh();
    }

    private JPanel filters() {
        JPanel row = UI.panel(new FlowLayout(FlowLayout.LEFT, 5, 0), UI.WHITE);
        UI.field(keyword, 185);
        keyword.setToolTipText("输入编号、书名或作者");
        category.setPreferredSize(new Dimension(126, 39));
        status.setPreferredSize(new Dimension(103, 39));
        row.add(UI.label("检索", 14, UI.MUTED));
        row.add(keyword);
        row.add(category);
        row.add(status);
        JButton search = UI.primary("查询");
        JButton clear = UI.secondary("重置");
        row.add(search);
        row.add(clear);
        keyword.addActionListener(e -> refresh());
        search.addActionListener(e -> refresh());
        clear.addActionListener(e -> reset());
        category.addActionListener(e -> refresh());
        status.addActionListener(e -> refresh());
        return row;
    }

    private JPanel actions() {
        JPanel bottom = UI.panel(new BorderLayout(0, 12), UI.WHITE);
        bottom.add(message, BorderLayout.NORTH);
        JPanel buttons = UI.panel(new FlowLayout(FlowLayout.LEFT, 6, 0), UI.WHITE);
        JButton borrow = UI.primary("借书");
        JButton giveBack = UI.secondary("还书");
        borrow.addActionListener(e -> operate("借书"));
        giveBack.addActionListener(e -> operate("还书"));
        buttons.add(borrow);
        buttons.add(giveBack);
        if (user.isAdmin()) {
            JButton add = UI.secondary("添加图书");
            JButton edit = UI.secondary("修改");
            JButton delete = UI.button("删除", new Color(255, 239, 237), UI.RED);
            add.addActionListener(e -> operate("添加"));
            edit.addActionListener(e -> operate("修改"));
            delete.addActionListener(e -> operate("删除"));
            buttons.add(add);
            buttons.add(edit);
            buttons.add(delete);
        }
        bottom.add(buttons, BorderLayout.CENTER);
        return bottom;
    }

    private void loadCategories() {
        updating = true;
        category.removeAllItems();
        category.addItem("全部分类");
        for (String name : library.categories()) {
            category.addItem(name);
        }
        updating = false;
    }

    private void reset() {
        keyword.setText("");
        loadCategories();
        status.setSelectedIndex(0);
        refresh();
    }

    private void refresh() {
        if (updating) {
            return;
        }
        model.setRowCount(0);
        String type = category.getSelectedIndex() > 0 ? category.getSelectedItem().toString() : "";
        String state = status.getSelectedIndex() > 0 ? status.getSelectedItem().toString() : "";
        for (Book book : library.search(keyword.getText(), type, state)) {
            String text = library.active(book.getId()) == null ? "在架" : "借出";
            model.addRow(new Object[]{book.getId(), book.getTitle(), book.getAuthor(),
                    book.getCategory(), text});
        }
        if (model.getRowCount() == 0) {
            message.setText("没有符合条件的图书。请尝试重置筛选。");
        } else {
            message.setText("显示 " + model.getRowCount() + " / " + library.size()
                    + " 册     ·     支持编号、书名、作者检索。请选中一行再操作。");
        }
    }

    private Book selected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            throw new IllegalArgumentException("请先选中一本图书。");
        }
        int id = (int) model.getValueAt(row, 0);
        return library.find(id);
    }

    private void operate(String action) {
        try {
            boolean changed = false;
            switch (action) {
                case "添加":
                    changed = editBook(null);
                    break;
                case "修改":
                    changed = editBook(selected());
                    break;
                case "删除":
                    changed = deleteBook(selected());
                    break;
                case "借书":
                    changed = borrowBook(selected());
                    break;
                case "还书":
                    changed = returnBook(selected());
                    break;
            }
            if (changed) {
                if (action.equals("添加") || action.equals("修改") || action.equals("删除")) {
                    reset();
                } else {
                    refresh();
                }
                message.setText(action + "成功，已保存。    " + message.getText());
            }
        } catch (IOException e) {
            UI.error(this, new IOException("保存失败，本次操作未生效。请检查文件权限。"));
        } catch (IllegalArgumentException e) {
            UI.error(this, e);
        }
    }

    // 新增和修改使用同一个表单。修改时不允许更换编号。
    private boolean editBook(Book old) throws IOException {
        boolean adding = old == null;
        JTextField id = new JTextField(String.valueOf(adding ? library.nextId() : old.getId()));
        id.setEditable(adding);
        JTextField title = new JTextField(adding ? "" : old.getTitle(), 22);
        JTextField author = new JTextField(adding ? "" : old.getAuthor());
        JTextField type = new JTextField(adding ? "" : old.getCategory());
        Object[] form = {"图书编号", id, "书名", title, "作者", author, "分类（可填写新分类）", type};
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form,
                    adding ? "添加图书" : "修改图书", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return false;
            }
            try {
                int number = Integer.parseInt(id.getText().strip());
                Book book = new Book(number, title.getText(), author.getText(), type.getText());
                if (adding) {
                    library.add(user, book);
                } else {
                    library.edit(user, book);
                }
                return true;
            } catch (NumberFormatException e) {
                UI.error(this, new IllegalArgumentException("编号请输入有效的正整数。"));
            } catch (IllegalArgumentException e) {
                UI.error(this, e);
            }
        }
    }

    private boolean deleteBook(Book book) throws IOException {
        int answer = JOptionPane.showConfirmDialog(this,
                "确定删除《" + book.getTitle() + "》吗？借阅历史将保留。",
                "删除图书", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return false;
        }
        library.delete(user, book.getId());
        return true;
    }

    private boolean borrowBook(Book book) throws IOException {
        if (library.active(book.getId()) != null) {
            throw new IllegalArgumentException("这本书已借出。");
        }
        String reader = user.getName();
        if (user.isAdmin()) {
            String[] names = {"reader", "reader2"};
            reader = (String) JOptionPane.showInputDialog(this,
                    "为哪位读者借阅《" + book.getTitle() + "》？", "借书登记",
                    JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
            if (reader == null) {
                return false;
            }
        }
        library.borrow(user, book.getId(), reader);
        return true;
    }

    private boolean returnBook(Book book) throws IOException {
        library.giveBack(user, book.getId());
        return true;
    }
}
