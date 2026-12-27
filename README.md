Serwer może zostać uruchomiony przez
    "mvn exec:java"
Klient przez
    mvn exec:java -Dexec.mainClass="pl.warcaby.client.ClientMain"

Aby rozegrać partię, należy najpierw dołączyć do pokoju (lub stworzyć nowy pokój), a następnie wszyscy gracze muszą zgłosić gotowość, co automatycznie ropocznie grę.

Komendy używane w CLI:
W menu:
- create - tworzy nowy pokój i dołącza gracza do niego
- join <roomId> - dołącza gracza do pokoju o wskazanym ID, jeśli taki pokój istnieje (np. join a12bc3d4)

W pokoju:
- ready - ustawia gotowość do gry
- unready - ustawia brak gotowości do gry
- leave - pozwala opuścić pokój i wrócić do menu

W grze:
- move <move> - pozwala wykonać posunięcie (np. move A3-B4). Zamiast znaku "-" można użyć dowolnego innego znaku. Reszta formatu powinna zostać zachowana
- resign - pozwala poddać partię (obecnie nieobsługiwane)

W dowolnym miejscu:
- exit - zamyka aplikację i rozłącza klienta z serwerem

Inne informacje:
Aby móc zgłosić gotowość, w pokoju musi znajdować się minimalna liczba graczy (dla warcabów 2).
