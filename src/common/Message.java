package common;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Message implements Serializable {
    public enum Type {
        REGISTER, PLAYER_LIST, START_GAME,
        NEW_ROUND, SEND_WORD, TIME_LEFT,
        ROUND_WIN, UPDATE_SCORE, GAME_OVER,
        ERROR
    }

    public Type type;
    public Map<String, Object> data;

    public Message(Type type) {
        this.type = type;
        this.data = new HashMap<>();
    }

    public Message addData(String key, Object value) {
        data.put(key, value);
        return this;
    }

    @Override
    public String toString() {
        return "Message{type=" + type + ", data=" + data + "}";
    }
}