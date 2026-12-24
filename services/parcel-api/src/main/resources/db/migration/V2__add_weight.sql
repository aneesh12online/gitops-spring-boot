-- Expand: nullable, so version 1.0.0 keeps working against this schema.
alter table parcel add column weight_grams integer;
