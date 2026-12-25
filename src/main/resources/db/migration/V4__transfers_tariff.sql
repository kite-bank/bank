create schema transfers;

-- Глобальні налаштування переказів: рівно один рядок (check id = 1).
create table transfers.tariff (
    id                   smallint       primary key check (id = 1),
    daily_limit_amount   numeric(19, 2) not null check (daily_limit_amount >= 0),
    daily_limit_currency char(3)        not null check (daily_limit_currency = 'UAH'),
    fee_rate             numeric(7, 4)  not null check (fee_rate between 0 and 1),
    fee_minimum          numeric(19, 2) not null check (fee_minimum >= 0),
    updated_at           timestamptz    not null,
    updated_by           uuid,
    version              bigint         not null
);

-- Рішення 4 і 5 зі stories/transfers-ledger.md: 50 000 UAH на добу, 0.5 %, мінімум 5.00.
insert into transfers.tariff values (1, 50000.00, 'UAH', 0.0050, 5.00, now(), null, 0);
