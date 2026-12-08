CREATE TABLE daily_levels(

    play_date   DATE    NOT NULL,
    player_id   UUID    NOT NULL,
    level_id    UUID    NOT NULL,
    counter     INTEGER NOT NULL DEFAULT 1,

    PRIMARY KEY (play_date, player_id, level_id)
);
