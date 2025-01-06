CREATE TABLE todos
(
    id         UUID PRIMARY KEY,
    task       TEXT                     NOT NULL,
    completed  BOOL                     NOT NULL DEFAULT false,
    owner_id   VARCHAR(128)             NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
