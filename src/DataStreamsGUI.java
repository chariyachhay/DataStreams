import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreamsGUI extends JFrame {
    private JTextArea originalText;
    private JTextArea filteredText;
    private JTextField searchField;
    private JButton loadButton;
    private JButton searchButton;
    private JButton quitButton;
    private Path filePath;

    public DataStreamsGUI() {
        setTitle("Data Streams Lab");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        searchField = new JTextField(20);
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);

        loadButton = new JButton("Load File");
        searchButton = new JButton("Search File");
        quitButton = new JButton("Quit");

        // Disable search until file is loaded
        searchButton.setEnabled(false);

        topPanel.add(loadButton);
        topPanel.add(searchButton);
        topPanel.add(quitButton);

        add(topPanel, BorderLayout.NORTH);

        originalText = new JTextArea();
        originalText.setEditable(false);
        filteredText = new JTextArea();
        filteredText.setEditable(false);

        JScrollPane scrollOriginal = new JScrollPane(originalText);
        JScrollPane scrollFiltered = new JScrollPane(filteredText);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollOriginal, scrollFiltered);
        splitPane.setDividerLocation(400);
        add(splitPane, BorderLayout.CENTER);

        loadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadFile();
            }
        });

        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchFile();
            }
        });

        quitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            filePath = chooser.getSelectedFile().toPath();

            originalText.setText("");
            filteredText.setText("");

            try (Stream<String> lines = Files.lines(filePath)) {
                List<String> allLines = lines.collect(Collectors.toList());

                for (String line : allLines) {
                    originalText.append(line + "\n");
                }

                // Enable search button after loading file
                searchButton.setEnabled(true);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading file");
            }
        }
    }

    private void searchFile() {
        if (filePath == null) {
            JOptionPane.showMessageDialog(this, "Load a file first!");
            return;
        }

        String search = searchField.getText().trim();

        if (search.equals("")) {
            JOptionPane.showMessageDialog(this, "Enter a search string!");
            return;
        }

        filteredText.setText("");

        try (Stream<String> lines = Files.lines(filePath)) {
            List<String> filtered = lines
                    .filter(line -> line.toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());

            for (String line : filtered) {
                filteredText.append(line + "\n");
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new DataStreamsGUI().setVisible(true);
            }
        });
    }
}