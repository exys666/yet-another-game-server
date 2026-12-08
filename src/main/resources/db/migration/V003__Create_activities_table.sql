CREATE TABLE activities (

    player_id UUID          NOT NULL,
    timestamp TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    PRIMARY KEY (player_id)
);