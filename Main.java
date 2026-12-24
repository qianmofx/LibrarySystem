import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Main extends JFrame {
    private final Library library;
    // 关掉程序时系统自动释放文件锁，避免两份程序相互覆盖。
    private static FileChannel channel;
    private static java.nio.channels.FileLock lock;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UI.setup();
            try {
                channel = FileChannel.open(Path.of("library.lock"),
                        StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                lock = channel.tryLock();
                if (lock == null) {
                    throw new IOException("系统已打开，请切换到已有窗口。");
                }
                Main window = new Main(new Library());
                window.setVisible(true);
            } catch (IOException e) {
                UI.error(null, e);
                System.exit(1);
            }
        });
    }

    public Main(Library library) {
        super("图书管理系统  ·  第 14 组");
        this.library = library;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 630));
        setSize(1120, 730);
        setLocationRelativeTo(null);
        logout();
    }

    public void logout() {
        LoginPanel login = new LoginPanel(this);
        setContentPane(login);
        getRootPane().setDefaultButton(login.loginButton);
        revalidate();
        repaint();
    }

    public void enter(User user) {
        getRootPane().setDefaultButton(null);
        setContentPane(new Home(this, library, user));
        revalidate();
        repaint();
    }
}
