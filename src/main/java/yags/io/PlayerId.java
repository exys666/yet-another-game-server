package yags.io;

import java.util.UUID;

public record PlayerId(UUID value) {

    public static PlayerId random() {
        return new PlayerId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
