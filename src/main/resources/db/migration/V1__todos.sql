CREATE TABLE todos
(
    id         UUID PRIMARY KEY,
    task       TEXT                     NOT NULL,
    completed  BOOL                     NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
