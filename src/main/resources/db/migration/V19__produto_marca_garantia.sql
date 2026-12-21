-- Marca (fabricante) e garantia/assistência do produto, mostradas na página do produto
alter table produto add column if not exists marca varchar(40);
alter table produto add column if not exists garantia varchar(80);
