-- Align the PostgreSQL schema with the coordinate fields used by current entities.
ALTER TABLE company ADD COLUMN latitude DOUBLE PRECISION, ADD COLUMN longitude DOUBLE PRECISION;
UPDATE company SET latitude=ST_Y(location), longitude=ST_X(location);
ALTER TABLE company ALTER COLUMN latitude SET NOT NULL, ALTER COLUMN longitude SET NOT NULL, ALTER COLUMN location DROP NOT NULL;
ALTER TABLE collection_order ADD COLUMN pickup_latitude DOUBLE PRECISION, ADD COLUMN pickup_longitude DOUBLE PRECISION;
UPDATE collection_order SET pickup_latitude=ST_Y(pickup_location), pickup_longitude=ST_X(pickup_location);
ALTER TABLE collection_order ALTER COLUMN pickup_latitude SET NOT NULL, ALTER COLUMN pickup_longitude SET NOT NULL, ALTER COLUMN pickup_location DROP NOT NULL;
