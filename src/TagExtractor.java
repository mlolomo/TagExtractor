import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class TagExtractor extends JFrame {

    private JLabel textFileLabel;
    private JLabel stopFileLabel;
    private JTextArea resultArea;
    private TreeMap<String, Integer> tagMap;

    private HashSet<String> stopWords;

    public TagExtractor() {
        setTitle("Tag / Keyword Extractor");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pickTextBtn = new JButton("Choose Text File");
        textFileLabel = new JLabel("No file selected");
        row1.add(pickTextBtn);
        row1.add(textFileLabel);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pickStopBtn = new JButton("Choose Stop Words File");
        stopFileLabel = new JLabel("No file selected");
        row2.add(pickStopBtn);
        row2.add(stopFileLabel);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton extractBtn = new JButton("Extract Tags");
        JButton saveBtn    = new JButton("Save Results");
        row3.add(extractBtn);
        row3.add(saveBtn);

        topPanel.add(row1);
        topPanel.add(row2);
        topPanel.add(row3);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Tags & Frequencies"));

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        tagMap    = new TreeMap<>();
        stopWords = new HashSet<>();

        final File[] textFile = {null};
        final File[] stopFile = {null};


        pickTextBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                textFile[0] = fc.getSelectedFile();
                textFileLabel.setText(textFile[0].getName());
            }
        });

        pickStopBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                stopFile[0] = fc.getSelectedFile();
                stopFileLabel.setText(stopFile[0].getName());
            }
        });

        extractBtn.addActionListener(e -> {
            if (textFile[0] == null) {
                JOptionPane.showMessageDialog(this, "Please choose a text file first.");
                return;
            }
            if (stopFile[0] == null) {
                JOptionPane.showMessageDialog(this, "Please choose a stop words file first.");
                return;
            }
            loadStopWords(stopFile[0]);
            extractTags(textFile[0]);
            displayResults(textFile[0].getName());
        });

        saveBtn.addActionListener(e -> {
            if (tagMap.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tags to save. Run extraction first.");
                return;
            }
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("tags_output.txt"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                saveResults(fc.getSelectedFile());
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadStopWords(File file) {
        stopWords.clear();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String word = sc.nextLine().trim().toLowerCase();
                if (!word.isEmpty()) {
                    stopWords.add(word);
                }
            }
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Could not read stop words file:\n" + ex.getMessage());
        }
    }

    private void extractTags(File file) {
        tagMap.clear();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNext()) {
                String word = sc.next().replaceAll("[^a-zA-Z]", "").toLowerCase();

                if (word.isEmpty()) continue;
                if (stopWords.contains(word)) continue;

                tagMap.put(word, tagMap.getOrDefault(word, 0) + 1);
            }
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Could not read text file:\n" + ex.getMessage());
        }
    }

    private void displayResults(String fileName) {
        StringBuilder sb = new StringBuilder();
        sb.append("File: ").append(fileName).append("\n");
        sb.append("Total unique tags: ").append(tagMap.size()).append("\n");
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-30s %s%n", "TAG", "FREQUENCY"));
        sb.append("─".repeat(40)).append("\n");

        for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
            sb.append(String.format("%-30s %d%n", entry.getKey(), entry.getValue()));
        }

        resultArea.setText(sb.toString());
        resultArea.setCaretPosition(0);
    }

    private void saveResults(File file) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("Tags extracted:");
            pw.printf("%-30s %s%n", "TAG", "FREQUENCY");
            pw.println("─".repeat(40));
            for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
                pw.printf("%-30s %d%n", entry.getKey(), entry.getValue());
            }
            JOptionPane.showMessageDialog(this, "Results saved to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving file:\n" + ex.getMessage());
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TagExtractor::new);
    }
}