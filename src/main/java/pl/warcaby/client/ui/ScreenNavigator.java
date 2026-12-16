package pl.warcaby.client.ui;

import pl.warcaby.client.ui.console.ConsoleScreen;

public interface ScreenNavigator {
    void switchTo(ConsoleScreen screen);
    void switchToDefault();
    void showMessage(String message);
}
