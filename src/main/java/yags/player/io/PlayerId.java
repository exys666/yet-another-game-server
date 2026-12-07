package yags.player.io;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;

import java.util.UUID;

public record PlayerId(UUID value) {

    public PlayerId(String value) {
        this(UUID.fromString(value));
    }

    public static PlayerId random() {
        return new PlayerId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }

    public static class Serializer extends ValueSerializer<PlayerId> {

        @Override
        public void serialize(PlayerId value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
            gen.writeString(value.toString());
        }
    }

    public static class Deserializer extends ValueDeserializer<PlayerId> {

        @Override
        public PlayerId deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            return new PlayerId(parser.getValueAsString());
        }
    }
}
