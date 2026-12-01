CREATE TABLE cliente (
    id BINARY(16) NOT NULL,
    empresa_id BINARY(16) NOT NULL,
    tipo_pessoa VARCHAR(10) NOT NULL,
    nome VARCHAR(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    documento VARCHAR(14) NOT NULL,
    email VARCHAR(160) NULL,
    telefone VARCHAR(11) NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em DATETIME(6) NOT NULL,
    atualizado_em DATETIME(6) NOT NULL,
    versao BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT fk_cliente_empresa
        FOREIGN KEY (empresa_id) REFERENCES empresa (id) ON DELETE RESTRICT,
    CONSTRAINT uk_cliente_empresa_documento UNIQUE (empresa_id, documento),
    CONSTRAINT chk_cliente_documento CHECK (
        (tipo_pessoa = 'FISICA' AND CHAR_LENGTH(documento) = 11)
        OR (tipo_pessoa = 'JURIDICA' AND CHAR_LENGTH(documento) = 14)
    ),
    INDEX idx_cliente_empresa_nome (empresa_id, nome),
    INDEX idx_cliente_empresa_ativo (empresa_id, ativo)
);
