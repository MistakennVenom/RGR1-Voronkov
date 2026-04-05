import javax.swing.*;
import java.awt.*;
import edu.hws.jcm.data.*;

public class Main extends JFrame {
    // Refactored math logic
    // Added Simpson and Gauss methods
    public Main() {
        setTitle("РГР №1 - Advanced Math");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    public static void main(String[] args) {
        new Main().setVisible(true);
    }
}
