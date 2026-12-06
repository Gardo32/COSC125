import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Entry point for the AUBH Movie Night Management System (COSC 125).
 * Run directly from Main.java with UTF-8 enabled for Arabic and English support.
 */
public class Main {
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        CinemaSystem system = new CinemaSystem();
        FileManager fileManager = new FileManager();

        try {
            boolean loaded = fileManager.loadOrSeed(system);
            if (loaded) {
                out.println("[Startup] Loaded existing UTF-8 data from data/.");
            } else {
                out.println("[Startup] First run: created default bilingual seed data in data/.");
            }
        } catch (IOException e) {
            out.println("[Warning] Could not read data files: " + e.getMessage());
            out.println("[Startup] Loading default seed data instead...");
            fileManager.loadSeedData(system);
        }

        MenuUI menu = new MenuUI(system, fileManager, scanner, out);
        menu.start();
    }
}
