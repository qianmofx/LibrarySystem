// 仅供单机课程演示，账号固定，不要用于存放真实用户资料。
public class User {
    private final String name;
    private final boolean admin;

    private User(String name, boolean admin) {
        this.name = name;
        this.admin = admin;
    }

    public String getName() {
        return name;
    }

    public boolean isAdmin() {
        return admin;
    }

    public static User login(String name, String password) {
        if ("admin".equals(name) && "admin123".equals(password)) {
            return new User(name, true);
        }
        if (isReader(name) && "123456".equals(password)) {
            return new User(name, false);
        }
        throw new IllegalArgumentException("账号或密码错误，请重新输入。");
    }

    public static boolean isReader(String name) {
        return "reader".equals(name) || "reader2".equals(name);
    }
}
