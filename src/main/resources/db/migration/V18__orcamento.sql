-- Pedidos de orçamento da página /orcamento (ideia descrita e/ou arquivo 3D enviado)
create table if not exists orcamento (
    id bigserial primary key,
    nome varchar(80) not null,
    contato varchar(120) not null,
    descricao varchar(2000),
    arquivo_nome varchar(120),
    arquivo_bytes bigint,
    arquivo bytea,
    criado_em timestamp,
    respondido boolean
);
