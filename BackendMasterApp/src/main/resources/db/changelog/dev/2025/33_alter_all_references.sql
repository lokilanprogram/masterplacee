ALTER TABLE master_profiles DROP CONSTRAINT master_profiles_user_id_fkey;
ALTER TABLE master_profiles
    ADD CONSTRAINT master_profiles_user_id_fkey
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE client_profiles DROP CONSTRAINT client_profiles_city_id_fkey;
ALTER TABLE client_profiles
    ADD CONSTRAINT client_profiles_city_id_fkey
        FOREIGN KEY (city_id) REFERENCES cities(id);

ALTER TABLE master_requests
    DROP CONSTRAINT fk_master_requests_admin;
ALTER TABLE master_requests
    ADD CONSTRAINT fk_master_requests_admin
        FOREIGN KEY (reviewed_by_admin_id) REFERENCES admin_profiles(id);

ALTER TABLE orders
    DROP CONSTRAINT orders_city_id_fkey,
    ADD CONSTRAINT orders_city_id_fkey
        FOREIGN KEY (city_id) REFERENCES cities(id),
    DROP CONSTRAINT orders_client_profile_id_fkey,
    ADD CONSTRAINT orders_client_profile_id_fkey
        FOREIGN KEY (client_profile_id) REFERENCES client_profiles(id) ON DELETE SET NULL,
    DROP CONSTRAINT orders_master_profile_id_fkey,
    ADD CONSTRAINT orders_master_profile_id_fkey
        FOREIGN KEY (master_profile_id) REFERENCES master_profiles(id) ON DELETE SET NULL,
    DROP CONSTRAINT orders_subservice_id_fkey,
    ADD CONSTRAINT orders_subservice_id_fkey
        FOREIGN KEY (subservice_id) REFERENCES subservices(id);

ALTER TABLE master_feedbacks
    DROP CONSTRAINT master_feedbacks_master_id_fkey;
ALTER TABLE master_feedbacks
    ADD CONSTRAINT master_feedbacks_master_id_fkey
        FOREIGN KEY (master_id) REFERENCES master_profiles(id) ON DELETE CASCADE;

ALTER TABLE order_postponement
    DROP CONSTRAINT order_postponement_master_id_fkey;
ALTER TABLE order_postponement
    ADD CONSTRAINT order_postponement_master_id_fkey
        FOREIGN KEY (master_id) REFERENCES master_profiles(id) ON DELETE CASCADE;

ALTER TABLE client_points
    DROP CONSTRAINT IF EXISTS client_points_client_profile_id_fkey;
ALTER TABLE client_points
    ADD CONSTRAINT client_points_client_profile_id_fkey
        FOREIGN KEY (client_profile_id) REFERENCES client_profiles(id) ON DELETE CASCADE;

ALTER TABLE referrals DROP CONSTRAINT IF EXISTS referrals_referrer_id_fkey;
ALTER TABLE referrals DROP CONSTRAINT IF EXISTS referrals_referred_id_fkey;

ALTER TABLE referrals
    ADD CONSTRAINT referrals_referrer_id_fkey
        FOREIGN KEY (referrer_id) REFERENCES client_profiles(id) ON DELETE CASCADE;
ALTER TABLE referrals
    ADD CONSTRAINT referrals_referred_id_fkey
        FOREIGN KEY (referred_id) REFERENCES client_profiles(id) ON DELETE CASCADE;

ALTER TABLE certificates DROP CONSTRAINT IF EXISTS certificates_client_profile_id_fkey;
ALTER TABLE certificates
    ADD CONSTRAINT certificates_client_profile_id_fkey
        FOREIGN KEY (client_profile_id) REFERENCES client_profiles(id) ON DELETE CASCADE;

ALTER TABLE payments
    DROP CONSTRAINT fk_payments_order;
ALTER TABLE payments
    ADD CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders(id);

ALTER TABLE master_payment_history
    DROP CONSTRAINT IF EXISTS master_payment_history_master_id_fkey;
ALTER TABLE master_payment_history
    ADD CONSTRAINT master_payment_history_master_id_fkey
        FOREIGN KEY (master_id) REFERENCES master_profiles(id) ON DELETE CASCADE;

ALTER TABLE payments DROP CONSTRAINT fk_payments_order;
ALTER TABLE payments
    ADD CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders (id);
ALTER TABLE payments DROP CONSTRAINT IF EXISTS fk_payments_master;
ALTER TABLE payments
    ADD CONSTRAINT fk_payments_master
        FOREIGN KEY (master_id) REFERENCES master_profiles(id) ON DELETE CASCADE;