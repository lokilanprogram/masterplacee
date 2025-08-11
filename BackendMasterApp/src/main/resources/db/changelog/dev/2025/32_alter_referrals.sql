ALTER TABLE referrals
    ALTER COLUMN referrer_id DROP NOT NULL,
    ALTER COLUMN referred_id DROP NOT NULL;

ALTER TABLE referrals
    DROP CONSTRAINT referrals_referrer_id_fkey,
    ADD CONSTRAINT referrals_referrer_id_fkey
        FOREIGN KEY (referrer_id) REFERENCES client_profiles (id) ON DELETE SET NULL;

ALTER TABLE referrals
    DROP CONSTRAINT referrals_referred_id_fkey,
    ADD CONSTRAINT referrals_referred_id_fkey
        FOREIGN KEY (referred_id) REFERENCES client_profiles (id) ON DELETE SET NULL;