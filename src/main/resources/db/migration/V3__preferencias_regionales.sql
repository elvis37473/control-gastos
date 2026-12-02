alter table usuarios
    add column language_code varchar(2) not null default 'es',
    add column country_code varchar(2) not null default 'CO',
    add constraint ck_usuarios_language_code check (language_code in ('es', 'en')),
    add constraint ck_usuarios_country_code check (country_code ~ '^[A-Z]{2}$');
