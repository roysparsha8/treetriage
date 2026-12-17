create table if not exists system_telemetry (
    id bigserial primary key,
    created_at timestamptz default current_timestamp,
    timestamp timestamptz not null,
    service_id varchar(100) not null,
    environment varchar(50) not null,
    cpu_utilization numeric(5,2),
    memory_usage_bytes bigint,
    http_server_error_rate numeric(5,2),
    average_response_time_ms numeric(8,2),
    db_active_connections bigint,
    db_connection_timeouts bigint,
    thread_count bigint
);
create index if not exists index_system_telemetry_created_at on system_telemetry(created_at);

create table if not exists incident_result (
    id bigserial primary key,
    created_at timestamptz default current_timestamp,
    timestamp timestamptz not null,
    system_telemetry_id bigint not null,
    decision_tree_id bigint not null,
    classification_result varchar(100),

    constraint fk_incident_result__system_telemetry foreign key (system_telemetry_id) references system_telemetry(id)
);

create table if not exists treetriage_models (
    id bigserial primary key,
    created_at timestamptz default current_timestamp,
    model_name varchar(80),
    model_url text
);

create table if not exists users (
    id bigserial primary key,
    email varchar(320) unique not null,
    password_hash varchar(255) not null,
    active boolean default false
);

create table if not exists roles (
    id bigserial primary key,
    role_name varchar(200) unique not null
);

create table if not exists users_roles (
    id bigserial primary key,
    user_id bigint not null,
    role_id bigint not null,

    constraint fk_users_roles__users foreign key (user_id) references users(id),
    constraint fk_users_roles__roles foreign key (role_id) references roles(id),
    constraint unique_user_id__role_id unique (user_id, role_id)
);

create table if not exists security_key (
    id bigserial primary key,
    kid varchar(2048) unique not null,
    created_at timestamptz default current_timestamp,
    status varchar(64)
);

create table if not exists resource_ownership (
    id bigserial primary key,
    created_at timestamptz default current_timestamp,
    resource_type varchar(200),
    user_id bigint,
    resource_id bigint
);


