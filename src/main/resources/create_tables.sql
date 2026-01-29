create table if not exists public.chat
(
    id         uuid      not null
        primary key,
    title      varchar   not null,
    created_at timestamp not null
);

alter table public.chat
    owner to postgres;

create table if not exists public.chat_entry
(
    id         uuid        not null
        primary key,
    content    varchar     not null,
    created_at timestamp   not null,
    role       varchar(20) not null
        constraint chat_entry_role_check
            check ((role)::text = ANY
                   (ARRAY [('USER'::character varying)::text, ('ASSISTANT'::character varying)::text])),
    chat_id    uuid        not null
        references public.chat
            on delete cascade
);

alter table public.chat_entry
    owner to postgres;

create table if not exists public.loaded_document
(
    id            uuid         not null
        primary key,
    filename      varchar(255) not null,
    content_hash  varchar(64)  not null,
    document_type varchar(10)  not null,
    chunk_count   integer,
    loaded_at     timestamp    not null,
    constraint unique_document
        unique (filename, content_hash)
);

alter table public.loaded_document
    owner to postgres;

create index if not exists idx_loaded_documents_filename
    on public.loaded_document (filename);

create table if not exists public.vector_store
(
    id        varchar(255) not null
        primary key,
    content   text,
    metadata  json,
    embedding vector(1024)
);

alter table public.vector_store
    owner to postgres;

CREATE INDEX vector_store_hnsw_index
    ON vector_store USING hnsw (embedding vector_cosine_ops);

