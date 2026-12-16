package pl.warcaby.client.ui.console;

import java.util.Scanner;

import pl.warcaby.client.ui.ScreenNavigator;

public class ConsoleApp implements ScreenNavigator {
    private volatile ConsoleScreen defaultScreen;
    private volatile ConsoleScreen currentScreen;
    private volatile boolean running = true;

    public void run(ConsoleScreen initialScreen) {
        this.defaultScreen = initialScreen;
        switchTo(initialScreen);

        try (Scanner scanner = new Scanner(System.in)) {
            while (running && scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    try {
                        if ("exit".equalsIgnoreCase(line)) {
                            running = false;
                        } else {
                            currentScreen.handleCommand(line);
                        }
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        synchronized (this) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    }
                }
                synchronized (this) {
                    if (running) {
                        printPrompt();
                    }
                }
            }
        }
    }

    @Override
    public synchronized void switchTo(ConsoleScreen screen) {
        if (screen == null) {
            throw new IllegalStateException("Screen cannot be null");
        }
        this.currentScreen = screen;
        System.out.print("\r\033[2K");
        currentScreen.render();
        if (running) {
            printPrompt();
        }
    }

    @Override
    public synchronized void switchToDefault() {
        switchTo(defaultScreen);
    }

    @Override
    public synchronized void showMessage(String message) {
        System.out.println("\r\033[2K" + message);
        if (running) {
            printPrompt();
        }
    }

    public synchronized void shutdown(String reason) {
        System.out.println("\r\033[2KDisconnected: " + reason);
        running = false;
    }

    private void printPrompt() {
        System.out.print("> ");
    }
}
