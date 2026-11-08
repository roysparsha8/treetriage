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

    constraint fk_incident_result_telemetry foreign key (system_telemetry_id) references system_telemetry(id)
);
create index if not exists index_incident_result_created_at on incident_result(created_at);

create table if not exists treetriage_models (
    id bigserial primary key,
    created_at timestamptz default current_timestamp,
    model_name varchar(80),
    model_url text
);
create index if not exists index_treetriage_models_created_at on treetriage_models(created_at);


