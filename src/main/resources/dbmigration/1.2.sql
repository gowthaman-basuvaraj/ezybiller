-- apply alter tables
alter table invoice add column cash_or_credit varchar(6) default 'CASH' not null;
-- apply post alter
alter table invoice add constraint ck_invoice_cash_or_credit check ( cash_or_credit in ('CASH','CREDIT'));
