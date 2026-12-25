create schema fx;

-- Ринкові курси; рядки лише додаються, тож таблиця — і кеш останнього курсу, і історія.
create table fx.rate (
    id            uuid           primary key,
    from_currency char(3)        not null,
    to_currency   char(3)        not null,
    rate          numeric(19, 6) not null check (rate > 0),
    fetched_at    timestamptz    not null,
    check (from_currency <> to_currency)
);

create index rate_latest_idx on fx.rate (from_currency, to_currency, fetched_at desc);
