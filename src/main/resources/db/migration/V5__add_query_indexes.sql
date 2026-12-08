CREATE INDEX idx_properties_status_district ON properties (status, district_id);
CREATE INDEX idx_properties_owner_status ON properties (owner_id, status);
CREATE INDEX idx_rental_requests_customer_created ON rental_requests (customer_id, created_at);
CREATE INDEX idx_rental_requests_owner_status_created ON rental_requests (property_id, status, created_at);
CREATE INDEX idx_contracts_customer_status ON contracts (customer_id, status);
CREATE INDEX idx_contracts_property_dates ON contracts (property_id, start_date, end_date);
CREATE INDEX idx_invoices_contract_period ON invoices (contract_id, billing_period);
CREATE INDEX idx_notifications_user_created ON notifications (user_id, created_at);
CREATE INDEX idx_reviews_owner_created ON reviews (property_id, created_at);
