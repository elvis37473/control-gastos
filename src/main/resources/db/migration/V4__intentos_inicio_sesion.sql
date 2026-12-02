create table intentos_inicio_sesion (
    usuario_hash varchar(64) not null,
    direccion_ip varchar(45) not null,
    intentos integer not null default 0,
    inicio_ventana timestamptz not null,
    bloqueado_hasta timestamptz,
    constraint pk_intentos_inicio_sesion primary key (usuario_hash, direccion_ip),
    constraint ck_intentos_inicio_sesion_intentos check (intentos >= 0)
);

create index ix_intentos_inicio_sesion_inicio_ventana
    on intentos_inicio_sesion (inicio_ventana);
