import javax.swing.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Scanner;

class FileListMaker {
    private static ArrayList<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static Path currentFile = null;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        boolean done = false;

        while (!done) {
            displayMenu();
            String command = in.nextLine().toUpperCase();

            try {
                switch (command) {
                    case "A" -> addItem(in);
                    case "D" -> deleteItem(in);
                    case "I" -> insertItem(in);
                    case "M" -> moveItem(in);
                    case "V" -> viewList();
                    case "C" -> clearList(in);
                    case "O" -> openWithFileChooser();
                    case "S" -> saveWithFileChooser();
                    case "Q" -> done = quitProgram(in);
                    default -> System.out.println("Invalid command.");
                }
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number input.");
            }
        }

        System.out.println("Goodbye!");
    }

    private static void displayMenu() {
        System.out.println("""
            === List Menu ===
            A - Add item
            D - Delete item
            I - Insert item
            M - Move item
            V - View list
            C - Clear list
            O - Open list file (with file browser)
            S - Save list file (with file browser)
            Q - Quit
            """);
    }

    private static void addItem(Scanner in) {
        System.out.print("Enter item to add: ");
        list.add(in.nextLine());
        needsToBeSaved = true;
    }

    private static void deleteItem(Scanner in) {
        viewList();
        System.out.print("Enter item number to delete: ");
        int index = Integer.parseInt(in.nextLine()) - 1;
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            needsToBeSaved = true;
        } else {
            System.out.println("Invalid index.");
        }
    }

    private static void insertItem(Scanner in) {
        viewList();
        System.out.print("Enter index to insert at: ");
        int index = Integer.parseInt(in.nextLine()) - 1;
        System.out.print("Enter item to insert: ");
        String item = in.nextLine();

        if (index >= 0 && index <= list.size()) {
            list.add(index, item);
            needsToBeSaved = true;
        } else {
            System.out.println("Invalid index.");
        }
    }

    private static void moveItem(Scanner in) {
        viewList();
        System.out.print("Move which item (number)? ");
        int from = Integer.parseInt(in.nextLine()) - 1;
        System.out.print("To what position (number)? ");
        int to = Integer.parseInt(in.nextLine()) - 1;

        if (from >= 0 && from < list.size() && to >= 0 && to <= list.size()) {
            String item = list.remove(from);
            list.add(to, item);
            needsToBeSaved = true;
        } else {
            System.out.println("Invalid move.");
        }
    }

    private static void viewList() {
        if (list.isEmpty()) {
            System.out.println("[List is empty]");
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, list.get(i));
            }
        }
    }

    private static void clearList(Scanner in) {
        System.out.print("Are you sure you want to clear the list? (Y/N): ");
        if (in.nextLine().equalsIgnoreCase("Y")) {
            list.clear();
            needsToBeSaved = true;
        }
    }

    private static void openWithFileChooser() throws IOException {
        if (needsToBeSaved) {
            int choice = JOptionPane.showConfirmDialog(null, "You have unsaved changes. Save first?", "Unsaved Changes", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                saveWithFileChooser();
            }
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Open List File");
        int result = chooser.showOpenDialog(null);

        if (result == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile().toPath();
            if (Files.exists(currentFile)) {
                list = new ArrayList<>(Files.readAllLines(currentFile));
                needsToBeSaved = false;
                System.out.println("Loaded file: " + currentFile.getFileName());
            } else {
                System.out.println("Selected file does not exist.");
            }
        }
    }

    private static void saveWithFileChooser() throws IOException {
        if (currentFile == null) {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save List File");
            int result = chooser.showSaveDialog(null);

            if (result == JFileChooser.APPROVE_OPTION) {
                currentFile = chooser.getSelectedFile().toPath();
                if (!currentFile.toString().endsWith(".txt")) {
                    currentFile = Paths.get(currentFile + ".txt");
                }
            } else {
                System.out.println("Save canceled.");
                return;
            }
        }

        Files.write(currentFile, list);
        needsToBeSaved = false;
        System.out.println("Saved file: " + currentFile.getFileName());
    }

    private static boolean quitProgram(Scanner in) throws IOException {
        if (needsToBeSaved) {
            System.out.print("You have unsaved changes. Save before quitting? (Y/N): ");
            if (in.nextLine().equalsIgnoreCase("Y")) {
                saveWithFileChooser();
            }
        }
        return true;
    }
}
