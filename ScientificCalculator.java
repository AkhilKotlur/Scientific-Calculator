import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ScientificCalculator extends JFrame implements ActionListener {

    private JTextField display;
    private double num1 = 0;
    private String operator = "";
    private boolean startNewInput = true; 

    public ScientificCalculator() {
        setTitle("Scientific Calculator");
        setSize(400, 500); 
        setLocationRelativeTo(null); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5)); 

        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 32));
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH); 

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(6, 5, 5, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        String[] buttons = {
            "C", "←", "±", "√x", "x²",
            "sin", "7", "8", "9", "/",
            "cos", "4", "5", "6", "×",
            "tan", "1", "2", "3", "−",
            "log", "ln", "0", ".", "+",
            "xʸ", "π", "e", "1/x", "="
        };

        for (String text : buttons) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.PLAIN, 18));
            button.addActionListener(this); 
            button.setFocusable(false); 
            
            if ("C←±√x x²sin cos tan log ln xʸπe 1/x = /×−+".contains(text)) {
                 button.setBackground(new Color(220, 220, 220));
            }
            if ("=".equals(text)) {
                button.setBackground(new Color(150, 200, 255)); 
            }
            
            buttonPanel.add(button);
        }

        add(buttonPanel, BorderLayout.CENTER); 

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        String currentText = display.getText();

        try {
            switch (command) {
                case "0": case "1": case "2": case "3": case "4":
                case "5": case "6": case "7": case "8": case "9":
                    if (startNewInput || currentText.equals("0")) {
                        display.setText(command);
                    } else {
                        display.setText(currentText + command);
                    }
                    startNewInput = false;
                    break;

                case ".":
                    if (startNewInput) {
                        display.setText("0.");
                        startNewInput = false;
                    } else if (!currentText.contains(".")) {
                        display.setText(currentText + ".");
                    }
                    break;

                case "C":
                    display.setText("0");
                    num1 = 0;
                    operator = "";
                    startNewInput = true;
                    break;

                case "←":
                    if (currentText.length() > 1) {
                        display.setText(currentText.substring(0, currentText.length() - 1));
                    } else {
                        display.setText("0");
                        startNewInput = true;
                    }
                    break;

                case "+": case "−": case "×": case "/": case "xʸ":
                    handleBinaryOperator(command);
                    break;

                case "=":
                    if (!operator.isEmpty()) {
                        calculate();
                        operator = ""; 
                    }
                    startNewInput = true;
                    break;

                case "√x":
                    performUnaryOperation(Math::sqrt);
                    break;
                case "x²":
                    performUnaryOperation(val -> val * val);
                    break;
                case "1/x":
                    performUnaryOperation(val -> {
                        if (val == 0) throw new ArithmeticException("Div by zero");
                        return 1 / val;
                    });
                    break;
                case "±":
                    performUnaryOperation(val -> -val);
                    startNewInput = false; 
                    break;
                case "sin":
                    performUnaryOperation(val -> Math.sin(Math.toRadians(val)));
                    break;
                case "cos":
                    performUnaryOperation(val -> Math.cos(Math.toRadians(val)));
                    break;
                case "tan":
                    performUnaryOperation(val -> Math.tan(Math.toRadians(val)));
                    break;
                case "log": 
                    performUnaryOperation(val -> {
                        if (val <= 0) throw new ArithmeticException("Log of non-positive");
                        return Math.log10(val);
                    });
                    break;
                case "ln": 
                    performUnaryOperation(val -> {
                        if (val <= 0) throw new ArithmeticException("Log of non-positive");
                        return Math.log(val);
                    });
                    break;

                case "π":
                    display.setText(String.valueOf(Math.PI));
                    startNewInput = true;
                    break;
                case "e":
                    display.setText(String.valueOf(Math.E));
                    startNewInput = true;
                    break;
            }
        } catch (Exception ex) {
            display.setText("Error");
            operator = "";
            num1 = 0;
            startNewInput = true;
        }
    }

    private void handleBinaryOperator(String newOperator) {
        if (!startNewInput && !operator.isEmpty()) {
            calculate();
        }
        num1 = Double.parseDouble(display.getText());
        operator = newOperator;
        startNewInput = true;
    }

    private void calculate() {
        if (operator.isEmpty()) return;

        double num2 = Double.parseDouble(display.getText());
        double result = 0;

        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "−":
                result = num1 - num2;
                break;
            case "×":
                result = num1 * num2;
                break;
            case "/":
                if (num2 == 0) throw new ArithmeticException("Div by zero");
                result = num1 / num2;
                break;
            case "xʸ":
                result = Math.pow(num1, num2);
                break;
        }

        display.setText(formatResult(result));
        num1 = result; 
    }

    private void performUnaryOperation(java.util.function.DoubleUnaryOperator operation) {
        double value = Double.parseDouble(display.getText());
        double result = operation.applyAsDouble(value);
        display.setText(formatResult(result));
        startNewInput = true;
    }
    
    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new ArithmeticException("Invalid result");
        }
        if (result == (long) result) {
            return String.format("%d", (long) result);
        } else {
            return String.valueOf(result);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ScientificCalculator::new);
    }
}