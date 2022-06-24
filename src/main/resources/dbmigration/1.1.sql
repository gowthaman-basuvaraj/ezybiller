-- apply alter tables
alter table invoice add column invoice_type varchar(9) default 'QUOTATION' not null;
-- apply post alter
alter table invoice add constraint ck_invoice_invoice_type check ( invoice_type in ('QUOTATION','INVOICE'));
alter table invoice add constraint uniq_inv_no unique  (invoice_no,fy,tenant_id,store_id,invoice_type);
