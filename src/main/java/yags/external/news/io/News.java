package yags.external.news.io;

import java.time.Instant;

public record News(
        Instant timestamp,
        Type type,
        String message
) {
}
