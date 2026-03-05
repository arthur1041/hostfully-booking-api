INSERT INTO owners (
    id,
    first_name,
    last_name,
    email,
    phone,
    house_number,
    additional_info,
    street,
    city,
    state,
    postal_code,
    country
) VALUES
(1,'John','Doe','john.doe@email.com','111111111',
 '10',NULL,'Main Street','San Diego','CA','92101','USA'),

(2,'Jane','Smith','jane.smith@email.com','222222222',
 '25','Apartment 4B','Sunset Boulevard','Los Angeles','CA','90001','USA');

INSERT INTO guests (
    id,
    first_name,
    last_name,
    gender,
    phone,
    email,
    house_number,
    additional_info,
    street,
    city,
    state,
    postal_code,
    country
) VALUES
(1,'Michael','Brown','MALE','333333333',
 'michael.brown@email.com',
 '50',NULL,'Ocean Drive','Miami','FL','33101','USA'),

(2,'Emily','Clark','FEMALE','444444444',
 'emily.clark@email.com',
 '77',NULL,'Lake Shore Drive','Chicago','IL','60601','USA');

INSERT INTO properties (
    id,
    width,
    length,
    unit,
    property_type,
    description,
    house_number,
    additional_info,
    street,
    city,
    state,
    postal_code,
    country,
    owner_id
) VALUES
(1,10,20,'SQUARE_METERS','HOUSE',
 'Beach house with ocean view',
 '12',NULL,'Palm Street','San Diego','CA','92101','USA',
 1),

(2,8,15,'SQUARE_METERS','APARTMENT',
 'Modern downtown apartment',
 '200','Unit 12A','Market Street','San Francisco','CA','94103','USA',
 2);

INSERT INTO blocks (
    property_id,
    start_date,
    end_date,
    reason,
    status
) VALUES
(1,'2025-12-24','2025-12-26','Christmas maintenance','ACTIVE');

INSERT INTO bookings (
    property_id,
    guest_id,
    start_date,
    end_date,
    status
) VALUES
(1,1,'2025-12-10','2025-12-15','CONFIRMED');