import javax.swing.*;
import java.awt.*;
import edu.hws.jcm.data.Expression;
import edu.hws.jcm.data.Parser;
import edu.hws.jcm.data.Variable;

public class Main extends JFrame {
    private JTextField funcField;
    
    public Main() {
        setTitle("РГР №1 - JCM Parser");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        JPanel panel = new JPanel();
        funcField = new JTextField("sin(x)+2", 10);
        panel.add(new JLabel("Function:"));
        panel.add(funcField);
        add(panel, BorderLayout.NORTH);
    }
    public static void main(String[] args) {
        new Main().setVisible(true);
    }
}
