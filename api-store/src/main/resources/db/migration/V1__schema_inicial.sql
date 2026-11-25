-- Fundação: loja, acesso, clientes, catálogos, peças e leads.

create table loja (
    id uuid primary key,
    nome varchar(160) not null,
    cnpj varchar(14) not null,
    endereco varchar(255),
    telefone varchar(20),
    chave_pix varchar(120),
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_loja_cnpj unique (cnpj)
);

create table usuario (
    id uuid primary key,
    loja_id uuid,
    nome varchar(160) not null,
    email varchar(160) not null,
    senha_hash varchar(255) not null,
    papel varchar(20) not null,
    ativo boolean not null default true,
    troca_senha_obrigatoria boolean not null default false,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_usuario_email unique (email),
    constraint fk_usuario_loja foreign key (loja_id) references loja (id),
    constraint ck_usuario_papel check (papel in ('ADMIN', 'LOJISTA')),
    constraint ck_usuario_loja check (papel = 'ADMIN' or loja_id is not null)
);

create table refresh_token (
    id uuid primary key,
    usuario_id uuid not null,
    token_hash varchar(64) not null,
    expira_em timestamp with time zone not null,
    revogado_em timestamp with time zone,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_refresh_token_hash unique (token_hash),
    constraint fk_refresh_token_usuario foreign key (usuario_id) references usuario (id) on delete cascade
);

create index ix_refresh_token_usuario on refresh_token (usuario_id);

create table cliente (
    id uuid primary key,
    loja_id uuid not null,
    nome varchar(160) not null,
    telefone varchar(20) not null,
    codigo_acesso_hash varchar(255) not null,
    consentimento_em timestamp with time zone not null,
    consentimento_texto varchar(500) not null,
    ativo boolean not null default true,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_cliente_loja_telefone unique (loja_id, telefone),
    constraint fk_cliente_loja foreign key (loja_id) references loja (id)
);

create table endereco_cliente (
    id uuid primary key,
    cliente_id uuid not null,
    cep varchar(8) not null,
    logradouro varchar(160) not null,
    numero varchar(20) not null,
    complemento varchar(80),
    bairro varchar(80) not null,
    cidade varchar(80) not null,
    uf varchar(2) not null,
    padrao boolean not null default false,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint fk_endereco_cliente foreign key (cliente_id) references cliente (id) on delete cascade
);

create index ix_endereco_cliente on endereco_cliente (cliente_id);

create table fabricante (
    id uuid primary key,
    loja_id uuid not null,
    nome varchar(160) not null,
    contato varchar(160),
    minimo_padrao integer not null default 12,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_fabricante_loja_nome unique (loja_id, nome),
    constraint fk_fabricante_loja foreign key (loja_id) references loja (id),
    constraint ck_fabricante_minimo check (minimo_padrao >= 1)
);

create table representante (
    id uuid primary key,
    loja_id uuid not null,
    fabricante_id uuid not null,
    nome varchar(160) not null,
    telefone varchar(20),
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint fk_representante_loja foreign key (loja_id) references loja (id),
    constraint fk_representante_fabricante foreign key (fabricante_id) references fabricante (id)
);

create index ix_representante_fabricante on representante (fabricante_id);

create table catalogo (
    id uuid primary key,
    loja_id uuid not null,
    fabricante_id uuid not null,
    nome varchar(160) not null,
    validade_inicio date not null,
    validade_fim date not null,
    comissao numeric(5, 2) not null,
    minimo_pecas integer not null default 12,
    prazo_confirmacao_horas integer not null default 48,
    prazo_estoque_horas integer not null default 48,
    prazo_pagamento_horas integer not null default 48,
    status varchar(20) not null default 'RASCUNHO',
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint fk_catalogo_loja foreign key (loja_id) references loja (id),
    constraint fk_catalogo_fabricante foreign key (fabricante_id) references fabricante (id),
    constraint ck_catalogo_comissao check (comissao >= 0 and comissao <= 100),
    constraint ck_catalogo_minimo check (minimo_pecas >= 1),
    constraint ck_catalogo_prazos check (
        prazo_confirmacao_horas >= 1
        and prazo_estoque_horas >= 1
        and prazo_pagamento_horas >= 1
    ),
    constraint ck_catalogo_validade check (validade_fim >= validade_inicio),
    constraint ck_catalogo_status check (status in ('RASCUNHO', 'ABERTO', 'EM_FECHAMENTO', 'FECHADO', 'CANCELADO'))
);

create index ix_catalogo_loja_status on catalogo (loja_id, status);

create table catalogo_arquivo (
    id uuid primary key,
    catalogo_id uuid not null,
    chave_armazenamento varchar(255) not null,
    tipo varchar(20) not null,
    mime varchar(100) not null,
    tamanho bigint not null,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint fk_catalogo_arquivo_catalogo foreign key (catalogo_id) references catalogo (id) on delete cascade
);

create index ix_catalogo_arquivo_catalogo on catalogo_arquivo (catalogo_id);

create table catalogo_link (
    id uuid primary key,
    catalogo_id uuid not null,
    token_hash varchar(64) not null,
    ativo boolean not null default true,
    criado_em timestamp with time zone not null,
    revogado_em timestamp with time zone,
    atualizado_em timestamp with time zone not null,
    constraint uk_catalogo_link_token unique (token_hash),
    constraint fk_catalogo_link_catalogo foreign key (catalogo_id) references catalogo (id) on delete cascade
);

create index ix_catalogo_link_catalogo on catalogo_link (catalogo_id);

create table cliente_sessao (
    id uuid primary key,
    cliente_id uuid not null,
    token_hash varchar(64) not null,
    expira_em timestamp with time zone not null,
    criado_em timestamp with time zone not null,
    ultimo_uso_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_cliente_sessao_token unique (token_hash),
    constraint fk_cliente_sessao_cliente foreign key (cliente_id) references cliente (id) on delete cascade
);

create index ix_cliente_sessao_cliente on cliente_sessao (cliente_id);

create table categoria (
    id uuid primary key,
    loja_id uuid not null,
    nome varchar(80) not null,
    ativo boolean not null default true,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_categoria_loja_nome unique (loja_id, nome),
    constraint fk_categoria_loja foreign key (loja_id) references loja (id)
);

create table peca (
    id uuid primary key,
    catalogo_id uuid not null,
    categoria_id uuid not null,
    codigo varchar(60) not null,
    cor varchar(60) not null,
    tamanho varchar(20) not null,
    custo bigint,
    foto_chave varchar(255),
    criado_por uuid,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint uk_peca_catalogo_codigo_cor_tamanho unique (catalogo_id, codigo, cor, tamanho),
    constraint fk_peca_catalogo foreign key (catalogo_id) references catalogo (id),
    constraint fk_peca_categoria foreign key (categoria_id) references categoria (id),
    constraint fk_peca_criado_por foreign key (criado_por) references usuario (id),
    constraint ck_peca_custo check (custo is null or custo >= 0)
);

create index ix_peca_catalogo_codigo on peca (catalogo_id, codigo);
create index ix_peca_categoria on peca (categoria_id);

create table lead (
    id uuid primary key,
    loja_id uuid not null,
    nome varchar(160) not null,
    telefone varchar(20) not null,
    cidade varchar(80),
    consentimento_em timestamp with time zone not null,
    consentimento_texto varchar(500) not null,
    origem varchar(60) not null,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint fk_lead_loja foreign key (loja_id) references loja (id)
);

create index ix_lead_loja_telefone_criado on lead (loja_id, telefone, criado_em);

create table auditoria (
    id uuid primary key,
    loja_id uuid,
    usuario_id uuid,
    entidade varchar(80) not null,
    entidade_id uuid,
    acao varchar(40) not null,
    dados_antes text,
    dados_depois text,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint fk_auditoria_loja foreign key (loja_id) references loja (id),
    constraint fk_auditoria_usuario foreign key (usuario_id) references usuario (id)
);

create index ix_auditoria_entidade on auditoria (entidade, entidade_id);
create index ix_auditoria_criado on auditoria (criado_em);
