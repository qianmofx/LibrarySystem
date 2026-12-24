import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

// 业务规则集中在这里，界面只负责收集输入、显示结果。
public class Library {
    private final Storage storage = new Storage();
    private ArrayList<Book> books = new ArrayList<>();
    private ArrayList<Loan> loans = new ArrayList<>();

    public Library() throws IOException {
        storage.load(books, loans);
    }

    public Book find(int id) {
        for (Book book : books) {
            if (book.getId() == id) {
                return book;
            }
        }
        throw new IllegalArgumentException("找不到编号为 " + id + " 的图书。");
    }

    // 一册图书最多有一条未归还的记录。
    public Loan active(int id) {
        for (Loan loan : loans) {
            if (loan.getBookId() == id && loan.isActive()) {
                return loan;
            }
        }
        return null;
    }

    public ArrayList<Book> search(String keyword, String category, String status) {
        ArrayList<Book> result = new ArrayList<>();
        String key = keyword.strip().toLowerCase(Locale.ROOT);
        for (Book book : books) {
            boolean matches = book.getTitle().toLowerCase(Locale.ROOT).contains(key)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(key)
                    || String.valueOf(book.getId()).equals(key);
            if (!matches) {
                continue;
            }
            if (!category.isEmpty() && !category.equals(book.getCategory())) {
                continue;
            }
            String state = active(book.getId()) == null ? "在架" : "借出";
            if (status.isEmpty() || status.equals(state)) {
                result.add(book);
            }
        }
        return result;
    }

    public ArrayList<String> categories() {
        ArrayList<String> names = new ArrayList<>();
        for (Book book : books) {
            if (!names.contains(book.getCategory())) {
                names.add(book.getCategory());
            }
        }
        return names;
    }

    public int nextId() {
        int max = 0;
        for (Book book : books) {
            max = Math.max(max, book.getId());
        }
        for (Loan loan : loans) {
            max = Math.max(max, loan.getBookId());
        }
        return max + 1;
    }

    private void requireAdmin(User user) {
        if (!user.isAdmin()) {
            throw new IllegalArgumentException("只有管理员能够维护书目。");
        }
    }

    // 先保存新列表，写入成功再替换内存中的旧列表。
    public void add(User user, Book book) throws IOException {
        requireAdmin(user);
        for (Book old : books) {
            if (old.getId() == book.getId()) {
                throw new IllegalArgumentException("编号已存在，请换一个编号。");
            }
        }
        for (Loan loan : loans) {
            if (loan.getBookId() == book.getId()) {
                throw new IllegalArgumentException("此编号已有借阅历史，请使用新编号。");
            }
        }
        ArrayList<Book> copy = new ArrayList<>(books);
        copy.add(book);
        storage.save(copy, loans);
        books = copy;
    }

    public void edit(User user, Book book) throws IOException {
        requireAdmin(user);
        Book old = find(book.getId());
        ArrayList<Book> copy = new ArrayList<>(books);
        copy.set(copy.indexOf(old), book);
        storage.save(copy, loans);
        books = copy;
    }

    public void delete(User user, int id) throws IOException {
        requireAdmin(user);
        Book book = find(id);
        if (active(id) != null) {
            throw new IllegalArgumentException("请先归还这本书，再删除。");
        }
        ArrayList<Book> copy = new ArrayList<>(books);
        copy.remove(book);
        storage.save(copy, loans);
        books = copy;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public void borrow(User user, int id, String reader) throws IOException {
        Book book = find(id);
        if (!User.isReader(reader)) {
            throw new IllegalArgumentException("请选择已有的读者账号。");
        }
        if (!user.isAdmin() && !user.getName().equals(reader)) {
            throw new IllegalArgumentException("读者只能为自己借书。");
        }
        if (active(id) != null) {
            throw new IllegalArgumentException("该书已借出，不能重复借阅。");
        }
        ArrayList<Loan> copy = new ArrayList<>(loans);
        copy.add(new Loan(id, book.getTitle(), reader, now(), ""));
        storage.save(books, copy);
        loans = copy;
    }

    public void giveBack(User user, int id) throws IOException {
        Loan old = active(id);
        if (old == null) {
            throw new IllegalArgumentException("这本书已在架，无需归还。");
        }
        if (!user.isAdmin() && !old.getReader().equals(user.getName())) {
            throw new IllegalArgumentException("只能归还自己借的书。");
        }
        Loan returned = new Loan(id, old.getTitle(), old.getReader(), old.getStart(), now());
        ArrayList<Loan> copy = new ArrayList<>(loans);
        copy.set(copy.indexOf(old), returned);
        storage.save(books, copy);
        loans = copy;
    }

    // 新记录排在前面。读者仅能查看本人的借阅历史。
    public ArrayList<Loan> history(User user) {
        ArrayList<Loan> result = new ArrayList<>();
        for (int i = loans.size() - 1; i >= 0; i--) {
            Loan loan = loans.get(i);
            if (user.isAdmin() || loan.getReader().equals(user.getName())) {
                result.add(loan);
            }
        }
        return result;
    }

    public int countBorrowed() {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.isActive()) {
                count++;
            }
        }
        return count;
    }

    public int size() {
        return books.size();
    }
}
