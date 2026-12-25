create schema customers;

create table customers.customer (
    id            uuid        primary key,
    -- застосунок зберігає email у нижньому регістрі; check не дасть обійти це
    email         varchar(254) not null unique check (email = lower(email)),
    first_name    varchar(100) not null,
    last_name     varchar(100) not null,
    phone         varchar(13)  not null unique check (phone ~ '^\+380[0-9]{9}$'),
    birth_date    date         not null,
    kyc_status    varchar(16)  not null check (kyc_status in ('PENDING', 'VERIFIED', 'REJECTED')),
    access_status varchar(16)  not null check (access_status in ('ACTIVE', 'BLOCKED')),
    registered_at timestamptz  not null,
    version       bigint       not null
);

create index customer_registered_at_idx on customers.customer (registered_at desc, id);
