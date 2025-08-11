ALTER TABLE master_requests
    DROP CONSTRAINT fk_master_requests_admin;

ALTER TABLE master_requests
    ADD CONSTRAINT fk_master_requests_admin
        FOREIGN KEY (reviewed_by_admin_id) REFERENCES admin_profiles (id)
            ON DELETE SET NULL;
