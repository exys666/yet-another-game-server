package yags.external.config.io;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;

import java.util.UUID;

public record LevelId(UUID value) {

    public LevelId(String value) {
        this(UUID.fromString(value));
    }

    public static LevelId random() {
        return new LevelId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }

    public static class Serializer extends ValueSerializer<LevelId> {

        @Override
        public void serialize(LevelId value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
            gen.writeString(value.toString());
        }
    }

    public static class Deserializer extends ValueDeserializer<LevelId> {

        @Override
        public LevelId deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            return new LevelId(parser.getValueAsString());
        }
    }
}
