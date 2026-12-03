CREATE TABLE collection_point (
 id BIGSERIAL PRIMARY KEY,
 company_id BIGINT NOT NULL REFERENCES company(id) ON DELETE CASCADE,
 name VARCHAR(150) NOT NULL,
 address TEXT NOT NULL,
 neighborhood VARCHAR(120) NOT NULL,
 city VARCHAR(100) NOT NULL,
 phone VARCHAR(30),
 opening_hours VARCHAR(255) NOT NULL,
 service_mode VARCHAR(30) NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE INDEX idx_collection_point_company ON collection_point(company_id);
CREATE TABLE point_category (
 point_id BIGINT NOT NULL REFERENCES collection_point(id) ON DELETE CASCADE,
 category_id BIGINT NOT NULL REFERENCES category(id),
 PRIMARY KEY(point_id,category_id)
);
