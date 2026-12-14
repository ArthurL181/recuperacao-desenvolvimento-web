CREATE TABLE equipamentos (
    id BIGSERIAL PRIMARY KEY,
    patrimonio VARCHAR(50) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'DISPONIVEL',
    categoria_id BIGINT NOT NULL,
    CONSTRAINT uk_equipamentos_patrimonio UNIQUE (patrimonio),
    CONSTRAINT ck_equipamentos_nome_tamanho CHECK (char_length(nome) BETWEEN 3 AND 100),
    CONSTRAINT ck_equipamentos_status CHECK (status IN ('DISPONIVEL', 'EM_USO', 'MANUTENCAO')),
    CONSTRAINT fk_equipamentos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id)
);

CREATE INDEX idx_equipamentos_categoria ON equipamentos (categoria_id);
CREATE INDEX idx_equipamentos_status ON equipamentos (status);
