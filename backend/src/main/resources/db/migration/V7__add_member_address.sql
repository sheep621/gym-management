ALTER TABLE member_profile
    ADD COLUMN address VARCHAR(200) NULL AFTER phone;

CREATE UNIQUE INDEX uk_member_profile_phone ON member_profile (phone);
