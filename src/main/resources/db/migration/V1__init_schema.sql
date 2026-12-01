-- V1__init_schema.sql
-- Habilita extensão PostGIS
CREATE EXTENSION IF NOT EXISTS postgis;

-- Enum types (using VARCHAR for Hibernate compatibility)
-- CREATE TYPE company_status AS ENUM ('PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'SUSPENDED');
-- CREATE TYPE license_status AS ENUM ('VALID', 'EXPIRED', 'REVOKED');
-- CREATE TYPE collection_status AS ENUM ('REQUESTED', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED');

-- Tabela de roles
CREATE TABLE role (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

INSERT INTO role (name, description) VALUES
('ROLE_CITIZEN', 'Cidadão comum - pode solicitar coletas'),
('ROLE_COMPANY', 'Empresa recicladora/coletora - gerencia coletas'),
('ROLE_ADMIN', 'Administrador - auditoria e relatórios');

-- Tabela de usuários
CREATE TABLE "user" (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Tabela de associação user-role
CREATE TABLE user_role (
    user_id BIGINT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES role(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Tabela de categorias de resíduos (REEE)
CREATE TABLE category (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    icon_url VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Inserir categorias base de REEE
INSERT INTO category (code, name, description) VALUES
('SMARTPHONE', 'Smartphones e Celulares', 'Aparelhos telefônicos móveis, smartphones, baterias e acessórios'),
('COMPUTER', 'Computadores e Notebooks', 'Desktops, notebooks, tablets, monitores e periféricos'),
('BATTERY', 'Baterias e Pilhas', 'Baterias de íon-lítio, chumbo-ácido, níquel-cádmio, pilhas comuns'),
('TV', 'Televisores e Monitores', 'TVs de tubo, LCD, LED, OLED, plasma e monitores profissionais'),
('WHITE_GOODS', 'Linha Branca', 'Geladeiras, fogões, máquinas de lavar, micro-ondas, ar condicionado'),
('AUDIO_VIDEO', 'Equipamentos de Áudio e Vídeo', 'Home theater, soundbars, players, câmeras, filmadoras'),
('NETWORK', 'Equipamentos de Rede e Telecom', 'Roteadores, switches, modems, cabos, antenas'),
('OTHER', 'Outros Eletroeletrônicos', 'Demais equipamentos eletroeletrônicos não categorizados acima');

-- Tabela de empresas
CREATE TABLE company (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES "user"(id) ON DELETE CASCADE,
    corporate_name VARCHAR(255) NOT NULL,
    cnpj VARCHAR(18) NOT NULL UNIQUE,
    trade_name VARCHAR(255),
    address TEXT NOT NULL,
    location geometry(Point, 4326) NOT NULL,
    service_radius_km DECIMAL(6,2) NOT NULL DEFAULT 10.0,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_APPROVAL',
    rejection_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Índice espacial para buscas geoespaciais
CREATE INDEX idx_company_location ON company USING GIST (location);

-- Índice para busca por status (apenas aprovadas aparecem nas buscas públicas)
CREATE INDEX idx_company_status ON company (status);

-- Tabela de licenças ambientais
CREATE TABLE environmental_license (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL UNIQUE REFERENCES company(id) ON DELETE CASCADE,
    number VARCHAR(100) NOT NULL,
    issuing_body VARCHAR(255) NOT NULL,
    issue_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'VALID',
    document_url VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Tabela de associação empresa-categoria (N:M)
CREATE TABLE company_category (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES company(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES category(id) ON DELETE CASCADE,
    accepted BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (company_id, category_id)
);

-- Tabela de ordens de coleta
CREATE TABLE collection_order (
    id BIGSERIAL PRIMARY KEY,
    citizen_id BIGINT NOT NULL REFERENCES "user"(id) ON DELETE RESTRICT,
    company_id BIGINT REFERENCES company(id) ON DELETE SET NULL,
    category_id BIGINT NOT NULL REFERENCES category(id) ON DELETE RESTRICT,
    pickup_location geometry(Point, 4326) NOT NULL,
    pickup_address TEXT NOT NULL,
    preferred_date TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
    weight_kg DECIMAL(10,3),
    quantity INTEGER,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Índices para ordens
CREATE INDEX idx_collection_order_citizen ON collection_order (citizen_id);
CREATE INDEX idx_collection_order_company ON collection_order (company_id);
CREATE INDEX idx_collection_order_status ON collection_order (status);
CREATE INDEX idx_collection_order_pickup_location ON collection_order USING GIST (pickup_location);

-- Tabela de histórico de status da ordem
CREATE TABLE collection_status_history (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES collection_order(id) ON DELETE CASCADE,
    from_status VARCHAR(20),
    to_status VARCHAR(20) NOT NULL,
    changed_by BIGINT NOT NULL REFERENCES "user"(id) ON DELETE RESTRICT,
    note TEXT,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_collection_status_history_order ON collection_status_history (order_id);

-- Tabela de avaliações
CREATE TABLE rating (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE REFERENCES collection_order(id) ON DELETE CASCADE,
    citizen_id BIGINT NOT NULL REFERENCES "user"(id) ON DELETE RESTRICT,
    score SMALLINT NOT NULL CHECK (score BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Trigger para atualizar updated_at automaticamente
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_user_updated_at BEFORE UPDATE ON "user" FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_company_updated_at BEFORE UPDATE ON company FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_environmental_license_updated_at BEFORE UPDATE ON environmental_license FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_collection_order_updated_at BEFORE UPDATE ON collection_order FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();