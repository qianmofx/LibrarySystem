// 一本实体书对应一个编号。是否在架由借阅记录判断。
public class Book {
    private final int id;
    private final String title;
    private final String author;
    private final String category;

    public Book(int id, String title, String author, String category) {
        if (id <= 0) {
            throw new IllegalArgumentException("编号必须是正整数。");
        }
        this.id = id;
        this.title = check(title, "书名");
        this.author = check(author, "作者");
        this.category = check(category, "分类");
    }

    // 文本文件使用制表符分列，一条记录只能占一行。
    public static String check(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(field + "不能为空。");
        }
        if (text.contains("\t") || text.contains("\n") || text.contains("\r")) {
            throw new IllegalArgumentException(field + "不能包含制表符或换行。");
        }
        return text.strip();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public String toLine() {
        return "B\t" + id + "\t" + title + "\t" + author + "\t" + category;
    }
}
