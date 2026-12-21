-- Especificações técnicas do produto (impressora/filamento), uma por linha "Rótulo: valor"
alter table produto add column if not exists especificacoes varchar(1000);
