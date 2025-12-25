create table if not exists users (
                                     id bigserial primary key,
                                     login text not null unique,
                                     password_hash text not null,
                                     created_at timestamptz not null default now()
    );

create table if not exists results (
                                       id bigserial primary key,
                                       user_id bigint not null references users(id) on delete cascade,
    x double precision not null,
    y double precision not null,
    r double precision not null,
    hit boolean not null,
    execution_time_ms bigint not null,
    ts timestamptz not null default now()
    );

create index if not exists idx_results_user_ts on results(user_id, ts desc);
