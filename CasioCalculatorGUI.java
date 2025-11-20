import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Map;
import java.util.HashMap;

public class CasioCalculatorGUI extends JFrame implements ActionListener {

    private JTextField topDisplay;
    private JTextField display;
    private boolean degreeMode = true;
    private String lastAns = "0";
    private boolean inverseMode = false; // New flag for inverse

    private static final Map<Double, String> specialValues = new HashMap<>();
    private static final double EPSILON = 1E-6;

    static {
        specialValues.put(Math.PI, "π");
        specialValues.put(2 * Math.PI, "2π");
        specialValues.put(Math.PI / 2, "π/2");
        specialValues.put(Math.PI / 3, "π/3");
        specialValues.put(Math.PI / 4, "π/4");
        specialValues.put(Math.sqrt(2), "√2");
        specialValues.put(Math.sqrt(3), "√3");
        specialValues.put(Math.sqrt(5), "√5");
        specialValues.put(Math.sqrt(2) / 2, "√2/2");
        specialValues.put(Math.sqrt(3) / 2, "√3/2");
        specialValues.put(1 / Math.sqrt(2), "√2/2");
        specialValues.put(1 / Math.sqrt(3), "√3/3");
    }

    public CasioCalculatorGUI() {
        setTitle("RBHS Calculator");
        setSize(480, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(6, 6));

        JPanel displayPanel = new JPanel(new GridLayout(2, 1));
        topDisplay = new JTextField(" ");
        topDisplay.setEditable(false);
        topDisplay.setFont(new Font("Monospaced", Font.PLAIN, 18));
        topDisplay.setHorizontalAlignment(SwingConstants.RIGHT);
        topDisplay.setBackground(new Color(230, 230, 240));

        try {
            ImageIcon image = new ImageIcon("cal_image.png");
            setIconImage(image.getImage());
        } catch (Exception e) { }

        display = new JTextField();
        display.setEditable(false);
        display.setFont(new Font("Monospaced", Font.BOLD, 32));
        display.setHorizontalAlignment(SwingConstants.RIGHT);

        displayPanel.add(topDisplay);
        displayPanel.add(display);
        add(displayPanel, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(200, 200, 200));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.BOTH;

        String[][] layout = {
            {"x^2", "(", ")", "%", "DEL"},
            {"7", "8", "9", "÷", "AC"},
            {"4", "5", "6", "×", "CLR"},
            {"1", "2", "3", "-", "π"},
            {"0", ".", "S↔D", "+", "="},
            {"sin", "cos", "tan", "DEG", "RAD"},
            {"log", "ln", "√", "^", "INV"}
        };

        for (int row = 0; row < layout.length; row++) {
            for (int col = 0; col < layout[row].length; col++) {
                String label = layout[row][col];
                JButton btn = new JButton(label);
                btn.setPreferredSize(new Dimension(80, 65));
                btn.setFont(new Font("SansSerif", Font.BOLD, 20));
                btn.addActionListener(this);
                styleButton(btn, label);

                c.gridx = col;
                c.gridy = row;
                c.weightx = 1;
                c.weighty = 1;
                panel.add(btn, c);
            }
        }

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

    private void styleButton(JButton btn, String label) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);

        switch (label) {
            case "AC":
                btn.setBackground(new Color(220, 20, 60));
                btn.setForeground(Color.WHITE);
                break;
            case "DEL":
            case "CLR":
                btn.setBackground(new Color(211, 211, 211));
                break;
            case "=":
                btn.setBackground(new Color(70, 130, 180));
                btn.setForeground(Color.WHITE);
                break;
            case "DEG":
            case "RAD":
                btn.setBackground(new Color(245, 245, 220));
                break;
            case "INV":
                btn.setBackground(new Color(255, 215, 0));
                break;
            default:
                btn.setBackground(new Color(240, 240, 240));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        switch (cmd) {
            case "AC":
                topDisplay.setText(" ");
                display.setText("");
                break;
            case "CLR":
                display.setText("");
                break;
            case "DEL":
                String t = display.getText();
                if (!t.isEmpty()) display.setText(t.substring(0, t.length() - 1));
                break;
            case "DEG":
                degreeMode = true;
                topDisplay.setText("Mode: DEG");
                break;
            case "RAD":
                degreeMode = false;
                topDisplay.setText("Mode: RAD");
                break;
            case "x^2":
                display.setText(display.getText() + "²");
                break;
            case "S↔D":
                handleS2D();
                break;
            case "=":
                try {
                    String expression = display.getText();
                    if (expression.isEmpty()) return;
                    String internalExpression = expression
                        .replace("sin⁻¹(", "asin(")
                        .replace("cos⁻¹(", "acos(")
                        .replace("tan⁻¹(", "atan(");
                    double result = eval(internalExpression, degreeMode, lastAns);

                    String out;
                    String symbolicMatch = findSymbolicMatch(result, expression);
                    if (symbolicMatch != null) {
                        out = symbolicMatch;
                    } else if (result == (long) result) {
                        out = String.valueOf((long) result);
                    } else {
                        out = String.format("%.3f", result);
                    }
                    lastAns = out;
                    topDisplay.setText(expression + " =");
                    display.setText(out);
                } catch (Exception ex) {
                    topDisplay.setText(" ");
                    display.setText("Error");
                }
                break;
            case "INV":
                inverseMode = true;
                topDisplay.setText("Inv mode");
                break;
            case "sin":
            case "cos":
            case "tan":
                String funcToAdd;
                if (inverseMode) {
                    // Display as tan⁻¹( etc. but internally will be mapped to atan( etc.
                    if (cmd.equals("sin")) funcToAdd = "sin⁻¹(";
                    else if (cmd.equals("cos")) funcToAdd = "cos⁻¹(";
                    else funcToAdd = "tan⁻¹(";
                    inverseMode = false;
                    topDisplay.setText("Inverse trig: " + cmd);
                } else {
                    funcToAdd = cmd + "(";
                }
                display.setText(display.getText() + funcToAdd);
                break;
            default:
                String toAdd = cmd;
                if (cmd.equals("×")) toAdd = "*";
                if (cmd.equals("÷")) toAdd = "/";
                if (cmd.equals("^")) toAdd = "^";
                if (cmd.equals("√")) toAdd = "sqrt(";
                if (cmd.equals("EXP")) toAdd = "exp";
                display.setText(display.getText() + toAdd);
        }
    }

    private void handleS2D() {
        String currentText = display.getText();
        if (currentText.isEmpty() || currentText.equals("Error")) return;

        try {
            if (currentText.contains("/") && !currentText.contains("E") && !currentText.contains("√") && !currentText.contains("π")) {
                String[] parts = currentText.split("/");
                if (parts.length != 2) throw new NumberFormatException("Malformed fraction");

                double num = Double.parseDouble(parts[0]);
                double den = Double.parseDouble(parts[1]);
                if (den == 0) throw new ArithmeticException("Division by zero");

                double result = num / den;
                String out;
                if (result == (long) result) {
                    out = String.valueOf((long) result);
                } else {
                    out = String.format("%.3f", result);
                }
                display.setText(out);
            }
            else if (currentText.contains("√") || currentText.contains("π")) {
                display.setText(lastAns);
            }
            else {
                double val = Double.parseDouble(currentText);

                String symbolicMatch = findSymbolicMatch(val, currentText);
                if (symbolicMatch != null) {
                    display.setText(symbolicMatch);
                    return;
                }

                if (val == (long) val) return;

                String s = String.valueOf(Math.abs(val));
                String[] parts = s.split("\\.");

                long integerPart = Long.parseLong(parts[0]);
                String decimalPartStr = parts[1];

                final int MAX_PRECISION = 9;
                if (decimalPartStr.length() > MAX_PRECISION) {
                    decimalPartStr = decimalPartStr.substring(0, MAX_PRECISION);
                }

                long numerator = Long.parseLong(decimalPartStr);
                long denominator = (long) Math.pow(10, decimalPartStr.length());

                long commonDivisor = gcd(numerator, denominator);
                long simplifiedNum = numerator / commonDivisor;
                long simplifiedDen = denominator / commonDivisor;

                long totalNumerator = (integerPart * simplifiedDen) + simplifiedNum;
                if (val < 0) totalNumerator = -totalNumerator;

                display.setText(totalNumerator + "/" + simplifiedDen);
            }
        } catch (Exception ex) {
            topDisplay.setText(" ");
            display.setText("Error");
        }
    }

    private String findSymbolicMatch(double value, String expression) {
        if (degreeMode && expression != null) {
            String expTrim = expression.replaceAll("\\s+", "");
            if (expTrim.equalsIgnoreCase("cos30")) return "√3/2";
            if (expTrim.equalsIgnoreCase("cos60")) return "1/2";
            if (expTrim.equalsIgnoreCase("cos45")) return "√2/2";
            if (expTrim.equalsIgnoreCase("sin30")) return "1/2";
            if (expTrim.equalsIgnoreCase("sin60")) return "√3/2";
            if (expTrim.equalsIgnoreCase("sin45")) return "√2/2";
            if (expTrim.equalsIgnoreCase("tan30")) return "1/√3";
            if (expTrim.equalsIgnoreCase("tan45")) return "1";
            if (expTrim.equalsIgnoreCase("tan60")) return "√3";
        }
        for (Map.Entry<Double, String> entry : specialValues.entrySet()) {
            if (Math.abs(entry.getKey() - value) < EPSILON)
                return entry.getValue();
            if (Math.abs(-entry.getKey() - value) < EPSILON)
                return "-" + entry.getValue();
        }
        return null;
    }

    private long gcd(long a, long b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    public static double eval(final String strInput, final boolean useDegrees, final String lastAns) {
        final String str = strInput.replaceAll("²", "^2");
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if (eat('π')) {
                    x = Math.PI;
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (Character.isLetter(ch)) {
                    while (Character.isLetter(ch) || ch == '⁻' || ch == '¹') nextChar(); // allow superscript for inverse GUI
                    String func = str.substring(startPos, this.pos);

                    if (eat('(')) {
                        x = parseExpression();
                        eat(')');
                    } else {
                        x = parseFactor();
                    }

                    // GUI never evaluates sin⁻¹, so user display is mapped above
                    switch (func) {
                        case "sqrt": x = Math.sqrt(x); break;
                        case "sin": x = useDegrees ? Math.sin(Math.toRadians(x)) : Math.sin(x); break;
                        case "cos": x = useDegrees ? Math.cos(Math.toRadians(x)) : Math.cos(x); break;
                        case "tan": x = useDegrees ? Math.tan(Math.toRadians(x)) : Math.tan(x); break;
                        case "asin": x = useDegrees ? Math.toDegrees(Math.asin(x)) : Math.asin(x); break;
                        case "acos": x = useDegrees ? Math.toDegrees(Math.acos(x)) : Math.acos(x); break;
                        case "atan": x = useDegrees ? Math.toDegrees(Math.atan(x)) : Math.atan(x); break;
                        case "ln": x = Math.log(x); break;
                        case "log": x = Math.log10(x); break;
                        case "exp": x = Math.exp(x); break;
                        default: throw new RuntimeException("Unknown function: " + func);
                    }
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());
                return x;
            }
        }.parse();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CasioCalculatorGUI::new);
    }
}
