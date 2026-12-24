import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

// 图书和借阅记录放在同一个文件里，避免只保存了一半。
public class Storage {
    private final Path file = Path.of("library.txt");
    private final Path oldFile = Path.of("books.txt");

    public void load(ArrayList<Book> books, ArrayList<Loan> loans) throws IOException {
        try {
            if (Files.notExists(file)) {
                if (Files.exists(oldFile)) {
                    importOld(books, loans);
                } else {
                    examples(books);
                }
            } else {
                readData(books, loans);
            }
            verify(books, loans);
        } catch (IllegalArgumentException e) {
            throw new IOException("请检查数据文件：" + e.getMessage(), e);
        }
    }

    private void readData(ArrayList<Book> books, ArrayList<Loan> loans) throws IOException {
        int line = 0;
        for (String text : Files.readAllLines(file)) {
            line++;
            // 保留末尾空字段，空归还时间代表这本书还没有还。
            String[] f = text.split("\t", -1);
            if (line == 1 && text.equals("LIBRARY-1")) {
                continue;
            }
            if (line == 1) {
                throw new IOException("library.txt 缺少文件头。");
            }
            if (f.length == 5 && f[0].equals("B")) {
                books.add(new Book(Integer.parseInt(f[1]), f[2], f[3], f[4]));
            } else if (f.length == 6 && f[0].equals("L")) {
                loans.add(new Loan(Integer.parseInt(f[1]), f[2], f[3], f[4], f[5]));
            } else {
                throw new IOException("library.txt 第 " + line + " 行格式有误。");
            }
        }
        if (line == 0) {
            throw new IOException("library.txt 是空文件，请检查备份。");
        }
    }

    // 旧版只有编号、书名、借阅人。保留旧名，由管理员办理归还。
    private void importOld(ArrayList<Book> books, ArrayList<Loan> loans) throws IOException {
        for (String text : Files.readAllLines(oldFile)) {
            String[] f = text.split("\t", -1);
            if (f.length != 3) {
                throw new IOException("旧版 books.txt 应为三列。");
            }
            int id = Integer.parseInt(f[0]);
            books.add(new Book(id, f[1], "未登记", "未分类"));
            if (!f[2].isBlank()) {
                loans.add(new Loan(id, f[1], "原登记：" + f[2], "旧版导入", ""));
            }
        }
    }

    private void verify(ArrayList<Book> books, ArrayList<Loan> loans) throws IOException {
        ArrayList<Integer> ids = new ArrayList<>();
        for (Book book : books) {
            if (ids.contains(book.getId())) {
                throw new IOException("图书编号重复：" + book.getId());
            }
            ids.add(book.getId());
        }
        ArrayList<Integer> borrowed = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.isActive()) {
                int id = loan.getBookId();
                if (!ids.contains(id) || borrowed.contains(id)) {
                    throw new IOException("未归还记录异常，编号：" + id);
                }
                borrowed.add(id);
            }
        }
    }

    public void save(ArrayList<Book> books, ArrayList<Loan> loans) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        lines.add("LIBRARY-1");
        for (Book book : books) {
            lines.add(book.toLine());
        }
        for (Loan loan : loans) {
            lines.add(loan.toLine());
        }
        Path temp = Path.of("library.tmp");
        Files.write(temp, lines);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private void examples(ArrayList<Book> books) {
        books.add(new Book(1, "西游记", "吴承恩", "文学"));
        books.add(new Book(2, "红楼梦", "曹雪芹", "文学"));
        books.add(new Book(3, "三国演义", "罗贯中", "文学"));
        books.add(new Book(4, "Java 核心技术", "凯·霍斯特曼", "计算机"));
        books.add(new Book(5, "数据结构", "严蔚敏、吴伟民", "计算机"));
        books.add(new Book(6, "乡土中国", "费孝通", "社会科学"));
        books.add(new Book(7, "时间简史", "史蒂芬·霍金", "科普"));
        books.add(new Book(8, "活着", "余华", "文学"));
        books.add(new Book(9, "昆虫记", "法布尔", "科普"));
        books.add(new Book(10, "算法图解", "阿迪蒂亚·巴加瓦", "计算机"));
    }
}
