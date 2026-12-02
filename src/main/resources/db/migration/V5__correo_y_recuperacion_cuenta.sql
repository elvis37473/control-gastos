alter table usuarios
    add column email varchar(254),
    add column email_verificado boolean not null default false;

create unique index uq_usuarios_email_ci
    on usuarios (lower(email))
    where email is not null;

create table tokens_cuenta (
    token_hash varchar(64) primary key,
    usuario_id integer not null references usuarios (id) on delete cascade,
    email_destino varchar(254) not null,
    proposito varchar(20) not null,
    creado_en timestamptz not null default current_timestamp,
    expira_en timestamptz not null,
    constraint ck_tokens_cuenta_proposito
        check (proposito in ('VERIFICACION', 'RECUPERACION')),
    constraint uq_tokens_cuenta_usuario_proposito unique (usuario_id, proposito)
);
