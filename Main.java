import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYAreaRenderer;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import edu.hws.jcm.data.Expression;
import edu.hws.jcm.data.Parser;
import edu.hws.jcm.data.Variable;

public class Main extends JFrame {

    private JTextField funcField, aField, bField, nField;
    private JTextArea resultArea;
    private JPanel chartPanelContainer;

    public Main() {
        setTitle("РГР №1 - Інтегрування");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Функція f(x):"));
        funcField = new JTextField("sin(x)+2", 10);
        inputPanel.add(funcField);
        inputPanel.add(new JLabel("a:"));
        aField = new JTextField("0", 4);
        inputPanel.add(aField);
        inputPanel.add(new JLabel("b:"));
        bField = new JTextField("3.14", 4);
        inputPanel.add(bField);
        inputPanel.add(new JLabel("n (інтервали):"));
        nField = new JTextField("10", 4);
        inputPanel.add(nField);

        JButton calcButton = new JButton("Розрахувати");
        inputPanel.add(calcButton);
        add(inputPanel, BorderLayout.NORTH);

        resultArea = new JTextArea(20, 30);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        resultArea.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(resultArea), BorderLayout.WEST);

        chartPanelContainer = new JPanel(new BorderLayout());
        add(chartPanelContainer, BorderLayout.CENTER);

        calcButton.addActionListener(e -> processMath());
        processMath();
    }

    private void processMath() {
        try {
            String funcStr = funcField.getText().trim();
            double a = Double.parseDouble(aField.getText().trim());
            double b = Double.parseDouble(bField.getText().trim());
            int n = Integer.parseInt(nField.getText().trim());

            if (n <= 0) throw new Exception("Кількість інтервалів має бути > 0");
            if (a >= b) throw new Exception("a повинно бути менше b");

            Parser parser = new Parser();
            Variable xVar = new Variable("x");
            parser.add(xVar);
            Expression funcExpr = parser.parse(funcStr);

            double resRect = calcRectangle(funcExpr, xVar, a, b, n);
            double resTrap = calcTrapezoid(funcExpr, xVar, a, b, n);
            double resSimp = calcSimpson(funcExpr, xVar, a, b, n);
            double resGauss4 = calcGauss(funcExpr, xVar, a, b, n, 4);
            double resGauss5 = calcGauss(funcExpr, xVar, a, b, n, 5);

            resultArea.setText("=== РЕЗУЛЬТАТИ ===\n");
            resultArea.append(String.format("Метод прямокутників: %.6f\n", resRect));
            resultArea.append(String.format("Метод трапецій:      %.6f\n", resTrap));
            resultArea.append(String.format("Метод Сімпсона:      %.6f\n", resSimp));
            resultArea.append(String.format("Метод Гауса (4 т.):  %.6f\n", resGauss4));
            resultArea.append(String.format("Метод Гауса (5 т.):  %.6f\n", resGauss5));

            drawChart(funcStr, funcExpr, xVar, a, b);

        } catch (Exception ex) {
            resultArea.setText("Помилка:\n" + ex.getMessage());
        }
    }

    private double f(Expression expr, Variable xVar, double x) {
        xVar.setVal(x);
        return expr.getVal();
    }

    private double calcRectangle(Expression expr, Variable xVar, double a, double b, int n) {
        double h = (b - a) / n;
        double sum = 0;
        for (int i = 0; i < n; i++) sum += f(expr, xVar, a + h * (i + 0.5));
        return sum * h;
    }

    private double calcTrapezoid(Expression expr, Variable xVar, double a, double b, int n) {
        double h = (b - a) / n;
        double sum = (f(expr, xVar, a) + f(expr, xVar, b)) / 2.0;
        for (int i = 1; i < n; i++) sum += f(expr, xVar, a + h * i);
        return sum * h;
    }

    private double calcSimpson(Expression expr, Variable xVar, double a, double b, int n) {
        if (n % 2 != 0) n++;
        double h = (b - a) / n;
        double sum = f(expr, xVar, a) + f(expr, xVar, b);
        for (int i = 1; i < n; i++) {
            double y = f(expr, xVar, a + h * i);
            sum += (i % 2 == 0) ? 2 * y : 4 * y;
        }
        return sum * h / 3.0;
    }

    private double calcGauss(Expression expr, Variable xVar, double a, double b, int n, int points) {
        double h = (b - a) / n;
        double sum = 0;
        double[] t, w;
        if (points == 4) {
            t = new double[]{-0.861136, -0.339981, 0.339981, 0.861136};
            w = new double[]{0.347854, 0.652145, 0.652145, 0.347854};
        } else {
            t = new double[]{-0.906179, -0.538469, 0.0, 0.538469, 0.906179};
            w = new double[]{0.236926, 0.478628, 0.568888, 0.478628, 0.236926};
        }
        for (int i = 0; i < n; i++) {
            double A = a + i * h;
            double B = A + h;
            for (int j = 0; j < points; j++) {
                double xMap = ((B - A) / 2.0) * t[j] + ((B + A) / 2.0);
                sum += w[j] * f(expr, xVar, xMap);
            }
        }
        return sum * ((b - a) / (2.0 * n));
    }

    private void drawChart(String funcStr, Expression expr, Variable xVar, double a, double b) {
        XYSeries funcSeries = new XYSeries("f(x)");
        double span = b - a;
        double plotStart = a - span * 0.5;
        double plotEnd = b + span * 0.5;
        for (double x = plotStart; x <= plotEnd; x += span / 200.0) {
            funcSeries.add(x, f(expr, xVar, x));
        }

        XYSeriesCollection lineDataset = new XYSeriesCollection(funcSeries);
        JFreeChart chart = ChartFactory.createXYLineChart("Інтеграл функції", "X", "Y", lineDataset, PlotOrientation.VERTICAL, true, true, false);
        XYPlot plot = chart.getXYPlot();

        XYSeries areaSeries = new XYSeries("Площа");
        areaSeries.add(a, 0);
        for (double x = a; x <= b; x += (b - a) / 100.0) areaSeries.add(x, f(expr, xVar, x));
        areaSeries.add(b, f(expr, xVar, b));
        areaSeries.add(b, 0);

        XYSeriesCollection areaDataset = new XYSeriesCollection(areaSeries);
        plot.setDataset(1, areaDataset);
        XYAreaRenderer areaRenderer = new XYAreaRenderer();
        areaRenderer.setSeriesPaint(0, new Color(255, 0, 0, 100));
        plot.setRenderer(1, areaRenderer);
        plot.setRenderer(0, new XYLineAndShapeRenderer(true, false));

        chartPanelContainer.removeAll();
        chartPanelContainer.add(new ChartPanel(chart), BorderLayout.CENTER);
        chartPanelContainer.validate();
        chartPanelContainer.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
