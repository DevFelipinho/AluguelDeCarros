CREATE SEQUENCE IF NOT EXISTS usuario_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS aluguel_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS carro_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE public.usuario (
    id bigserial NOT NULL,
    nome_usuario text NOT NULL UNIQUE,
    senha text NOT NULL,
    papel text NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE public.cliente (
    id bigint NOT NULL,
    nome text NOT NULL,
    cnh text NOT NULL UNIQUE,
    data_nascimento date,
    telefone text,
    status text NOT NULL DEFAULT 'ATIVO',
    PRIMARY KEY (id),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (id) REFERENCES public.usuario (id) ON DELETE CASCADE
);

CREATE TABLE public.aluguel (
    id bigserial NOT NULL,
    cliente_id bigint NOT NULL,
    carro_id bigint NOT NULL,
    valor_diaria numeric(10, 2) NOT NULL,
    data_aluguel date NOT NULL,
    data_retorno date,
    valor_total numeric(10, 2),
    pago boolean NOT NULL DEFAULT false,
    status text NOT NULL DEFAULT 'ATIVO',
    PRIMARY KEY (id),
    CONSTRAINT fk_aluguel_cliente FOREIGN KEY (cliente_id) REFERENCES public.cliente (id),
    CONSTRAINT fk_aluguel_carro FOREIGN KEY (carro_id) REFERENCES public.carro (id)
);
