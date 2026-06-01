import javax.swing.*;
import java.awt.*;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Formatter;

public class MainForm extends JFrame {
    public void createGUI() {

        Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(screenBounds.width, screenBounds.height));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setTitle("Compiler Construction");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel label1 = new JLabel("INPUT CODE");
        label1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JTextArea inputTextArea = new JTextArea();
        inputTextArea.setLineWrap(true);
        inputTextArea.setWrapStyleWord(true);
        inputTextArea.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        JScrollPane inputScrollPane = new JScrollPane();
        inputScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        inputScrollPane.setViewportView(inputTextArea);
        
        inputScrollPane.setPreferredSize(new Dimension(800, 150)); 
        inputScrollPane.setMaximumSize(new Dimension(800, 150)); 
        inputScrollPane.setMinimumSize(new Dimension(800, 150));
        inputScrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label1);
        panel.add(inputScrollPane);

        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel label2 = new JLabel("OUTPUT RESULT");
        label2.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextArea outputTextArea = new JTextArea();
        outputTextArea.setFont(new Font("Monospaced", Font.PLAIN, 11)); 
        outputTextArea.setLineWrap(false); 
        outputTextArea.setWrapStyleWord(true);
        outputTextArea.setEditable(false);
        outputTextArea.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        
        JScrollPane outputScrollPane = new JScrollPane();
        outputScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        outputScrollPane.setViewportView(outputTextArea);
        outputScrollPane.setPreferredSize(new Dimension(800, 70)); 
        outputScrollPane.setMaximumSize(new Dimension(800, 70)); 
        outputScrollPane.setMinimumSize(new Dimension(800, 70));
        outputScrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JButton buttonLoad = new JButton("Load File");
        JButton button1 = new JButton("Lexical Analyzer");
        JButton button2 = new JButton("Syntax Analyzer");
        JButton button3 = new JButton("Semantic Analyzer");
        JButton button4 = new JButton("Generate ICG");
        JButton button5 = new JButton("Exit");
        
        buttonLoad.add(Box.createRigidArea(new Dimension(80, 20)));
        button1.add(Box.createRigidArea(new Dimension(120, 20)));
        button2.add(Box.createRigidArea(new Dimension(120, 20)));
        button3.add(Box.createRigidArea(new Dimension(120, 20)));
        button4.add(Box.createRigidArea(new Dimension(120, 20)));
        button5.add(Box.createRigidArea(new Dimension(50, 20)));
        
        buttonPanel.add(buttonLoad);
        buttonPanel.add(button1);
        buttonPanel.add(button2);
        buttonPanel.add(button3);
        buttonPanel.add(button4);
        buttonPanel.add(button5);

        panel.add(buttonPanel);

        panel.add(label2);
        panel.add(outputScrollPane);

        add(panel);

        setVisible(true);

        buttonLoad.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select a source code text file");
            int result = fileChooser.showOpenDialog(panel);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File selectedFile = fileChooser.getSelectedFile();
                try {
                    String content = new String(java.nio.file.Files.readAllBytes(selectedFile.toPath()));
                    inputTextArea.setText(content);
                    outputTextArea.setText("File Loaded Successfully: \n" + selectedFile.getName());
                } catch (Exception ex) {
                    outputTextArea.setText("Error loading file: " + ex.getMessage());
                }
            }
        });

        button1.addActionListener(e -> {
            outputTextArea.setText("");
            try {
                System.setErr(new PrintStream("error.log"));
            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
           
            String line = "------------------------------------------------------------------------------------------\n";
            String format1 = "%-15s %-18s %-20s %-20s\n";
            String format2 = "%-15s %-20s %-35s %-20s\n";
            
            String h1 = String.format("%50s", "TOKENS") + "\n" + line + String.format(format1, "Lexeme", "Token Name", "Attribute Value", "Line Number") + line;
            String h2 = String.format("%50s", "SYMBOL TABLE") + "\n" + line + String.format(format1, "Attribute Value", "Token Name", "Type", "Value") + line;
            String h3 = String.format("%50s", "ERRORS") + "\n" + line + String.format(format2, "Lexeme", "Error Type", "Error Description", "Line Number") + line;
            String s = inputTextArea.getText();
            if (s.isBlank() || s.isEmpty()){
                outputTextArea.setText("Please provide an input source code.");
            }
            else {
                LexicalAnalyzer lx = new LexicalAnalyzer(s);
                Formatter f1 = lx.printLexTable();
                String output = h1 + f1.toString() + line;
                Formatter f2 = lx.printTable();
                Formatter f3 = lx.errorTable();
                if (lx.errorsList.isEmpty()){
                    outputTextArea.setText(output + h2 + f2.toString() + line);
                }else {
                    outputTextArea.setText(output + h2 + f2.toString() + line + h3 + f3.toString() + line);
                }
            }
        });

        button2.addActionListener(e -> {
            outputTextArea.setText("");
            try {
                System.setErr(new PrintStream("error.log"));
            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
            
            String line = "------------------------------------------------------------------------------------------\n";
            String format1 = "%-15s %-18s %-20s %-20s\n";
            
            String h1 = line + String.format("%50s", "TOKENS") + "\n" + line + String.format(format1, "Lexeme", "Token Name", "Attribute Value", "Line Number") + line;
            String h2 = line + String.format("%50s", "SYMBOL TABLE") + "\n" + line + String.format(format1, "Attribute Value", "Token Name", "Type", "Value") + line;
            
            String s = inputTextArea.getText();
            if (s.isBlank() || s.isEmpty()){
                outputTextArea.setText("Please provide an input source code.");
            }
            else {
                SyntaxAnalyzer sa = new SyntaxAnalyzer(s);
                boolean f = sa.recognizeSyntax();
                sa.la.tokens.remove(sa.EOF_TOKEN);
                sa.la.symbolTable.remove(sa.EOF_TOKEN);
                
                Formatter f1 = sa.la.printLexTable();
                Formatter f2 = sa.la.printTable();
                
                String show = h1 + f1.toString() + line + h2 + f2.toString() + line;
                
                if (f) {
                    outputTextArea.setText(show + "\nSyntax Analysis Passed!");
                } else {
                    outputTextArea.setText(show + "\n" + sa.error + "\nSyntax Analysis Failed!");
                }
            }
        });

       button3.addActionListener(e -> {
            outputTextArea.setText("");
            String s = inputTextArea.getText();
            if (s.isBlank() || s.isEmpty()){
                outputTextArea.setText("Please provide an input source code.");
                return;
            }
            LexicalAnalyzer lx = new LexicalAnalyzer(s);
            if (!lx.errorsList.isEmpty()) {
                outputTextArea.setText("Please fix Lexical errors first.");
                return;
            }
            SemanticAnalyzer sem = new SemanticAnalyzer(lx.tokens);
            boolean isValid = sem.analyze();
            if (isValid) {
                outputTextArea.setText("Semantic Analysis Passed!\nNo undeclared variables or scope errors found.");
            } else {
                outputTextArea.setText(sem.getErrors());
            }
        });

        button4.addActionListener(e -> {
            outputTextArea.setText("");
            String s = inputTextArea.getText();
            if (s.isBlank() || s.isEmpty()){
                outputTextArea.setText("Please provide an input source code.");
                return;
            }
            LexicalAnalyzer lx = new LexicalAnalyzer(s);
            IntermediateCodeGen icg = new IntermediateCodeGen(lx.tokens);
            icg.generate();
            outputTextArea.setText(icg.getTAC());
        });

        button5.addActionListener(e -> System.exit(0));
    }
}