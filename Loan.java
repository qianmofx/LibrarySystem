// 保存借出时的书名，改名、下架都不会改变旧记录。
public class Loan {
    private final int bookId;
    private final String title;
    private final String reader;
    private final String start;
    private final String end;

    public Loan(int bookId, String title, String reader, String start, String end) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("借阅编号有误。");
        }
        this.bookId = bookId;
        this.title = Book.check(title, "书名");
        this.reader = Book.check(reader, "读者");
        this.start = Book.check(start, "借出时间");
        this.end = end;
    }

    public boolean isActive() {
        return end.isEmpty();
    }

    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getReader() {
        return reader;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }

    public String toLine() {
        return "L\t" + bookId + "\t" + title + "\t" + reader + "\t" + start + "\t" + end;
    }
}
