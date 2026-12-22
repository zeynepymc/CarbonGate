-- Reference data for the v0.1 demo scope (EAF steel + aluminium; cement and fertiliser
-- products exist so the data model covers all four categories).
--
-- !!! DEFAULT VALUES BELOW ARE ILLUSTRATIVE DEMO FIGURES (table_version 'DEMO-2026.1') !!!
-- Replace them with the official figures from the European Commission's CBAM default-value
-- tables for Türkiye before using the results for anything other than the course demo.

INSERT INTO product (cn_code, description, product_category) VALUES
  ('72071111', 'Semi-finished products of iron or non-alloy steel, <0.25% C, square/rectangular section (billets)', 'IRON_AND_STEEL'),
  ('72131000', 'Bars and rods, hot-rolled, in irregularly wound coils, with indentations or ribs (wire rod)', 'IRON_AND_STEEL'),
  ('72142000', 'Bars and rods of iron or non-alloy steel, with indentations or ribs (rebar)', 'IRON_AND_STEEL'),
  ('76011000', 'Unwrought aluminium, not alloyed', 'ALUMINIUM'),
  ('76012020', 'Unwrought aluminium alloys, slabs and billets', 'ALUMINIUM'),
  ('25232900', 'Portland cement (excl. white)', 'CEMENT'),
  ('31021010', 'Urea containing more than 45% by weight of nitrogen', 'FERTILISERS');

INSERT INTO default_value (cn_code, country_code, direct_see, indirect_see, valid_from_year, valid_to_year, table_version, source) VALUES
  ('72071111', 'TR', 1.4500, 0.3000, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value'),
  ('72131000', 'TR', 1.5200, 0.3100, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value'),
  ('72142000', 'TR', 1.5000, 0.3100, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value'),
  ('76011000', 'TR', 2.1000, 6.5000, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value'),
  ('76012020', 'TR', 2.0500, 6.4000, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value'),
  ('25232900', 'TR', 0.7500, 0.0600, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value'),
  ('31021010', 'TR', 0.9000, 0.1500, 2026, NULL, 'DEMO-2026.1', 'Illustrative demo value');

-- Mark-up on default values: 10% (2026), 20% (2027), 30% from 2028.
INSERT INTO markup_rate (applies_from_year, rate, table_version) VALUES
  (2026, 0.1000, 'CBAM-2026'),
  (2027, 0.2000, 'CBAM-2026'),
  (2028, 0.3000, 'CBAM-2026');
