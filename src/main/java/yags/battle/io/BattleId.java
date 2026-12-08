package yags.battle.io;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;

import java.util.UUID;

public record BattleId(UUID value) {

    public BattleId(String value) {
        this(UUID.fromString(value));
    }

    public static BattleId random() {
        return new BattleId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }

    public static class Serializer extends ValueSerializer<BattleId> {

        @Override
        public void serialize(BattleId value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
            gen.writeString(value.toString());
        }
    }

    public static class Deserializer extends ValueDeserializer<BattleId> {

        @Override
        public BattleId deserialize(JsonParser parser, DeserializationContext ctxt) throws JacksonException {
            return new BattleId(parser.getValueAsString());
        }
    }
}
