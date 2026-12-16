package pl.warcaby.client.room;

public interface RoomViewListener {
    default void onRoomChanged() {}
    default void onRoomLeft() {}
    default void onRoomMessage(String message) {}
}
