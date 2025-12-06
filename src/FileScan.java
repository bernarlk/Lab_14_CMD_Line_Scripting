import javax.swing.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileScan {

    public static void main(String[] args) {

        File fileToScan = null;

        // 1. Check if there is a command line argument
        if (args.length > 0) {
            String fileNameArg = args[0];

            // First try the current directory (works for scanApp CMD runs)
            fileToScan = new File(fileNameArg);

            if (!fileToScan.exists()) {
                // If not found, also try src folder (for IntelliJ project)
                Path currentRelativePath = Paths.get("");
                String basePath = currentRelativePath.toAbsolutePath().toString();
                File srcFile = new File(basePath + File.separator + "src" + File.separator + fileNameArg);

                if (srcFile.exists()) {
                    fileToScan = srcFile;
                } else {
                    System.out.println("File not found in current directory or src folder: " + fileNameArg);
                    return;
                }
            }

        } else {
            // 2. No argument → behave like Lab 12 and use JFileChooser
            JFileChooser chooser = new JFileChooser();

            // Start in the src folder of the project if it exists, otherwise current directory
            Path currentRelativePath = Paths.get("");
            String basePath = currentRelativePath.toAbsolutePath().toString();
            File srcDir = new File(basePath + File.separator + "src");

            if (srcDir.exists() && srcDir.isDirectory()) {
                chooser.setCurrentDirectory(srcDir);
            } else {
                chooser.setCurrentDirectory(new File(".")); // fallback
            }

            int result = chooser.showOpenDialog(null);

            if (result == JFileChooser.APPROVE_OPTION) {
                fileToScan = chooser.getSelectedFile();
            } else {
                System.out.println("File selection cancelled by the user.");
                return;
            }
        }

        // 3. Now scan whichever file we ended up with
        processFile(fileToScan);
    }

    private static void processFile(File file) {
        String fileName = file.getName();
        int lineCount = 0;
        int wordCount = 0;
        int charCount = 0;
        String line;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            System.out.println("Reading file: " + fileName);
            System.out.println("--- File Contents (Echoed) ---");

            while ((line = reader.readLine()) != null) {
                System.out.println(line); // Echo the line to the screen
                lineCount++;

                // Count words using split()
                String[] words = line.trim().split("\\s+");
                if (words.length > 0 && !words[0].isEmpty()) {
                    wordCount += words.length;
                }

                // Count characters
                charCount += line.length();
            }

            System.out.println("\n--- Summary Report ---");
            System.out.println("File Name:       " + fileName);
            System.out.println("Number of lines: " + lineCount);
            System.out.println("Number of words: " + wordCount);
            System.out.println("Number of characters: " + charCount);

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
