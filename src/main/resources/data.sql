INSERT INTO silkroad.extras ("name", price)
VALUES
    ('Airport pickup', 45),
    ('Late checkout', 30),
    ('Welcome basket', 18)

INSERT INTO silkroad.rooms
(room_id, room_number, floor, room_type, price, capacity, availability)
VALUES
    ('S-101', 101, 1, 'STANDARD', 120, 2, TRUE),
    ('S-102', 102, 1, 'STANDARD', 110, 1, TRUE),
    ('S-103', 103, 1, 'STANDARD', 135, 2, TRUE),
    ('D-201', 201, 2, 'DELUXE', 190, 2, TRUE),
    ('D-202', 202, 2, 'DELUXE', 210, 3, TRUE),
    ('SU-301', 301, 3, 'SUITE', 320, 4, TRUE)
;

INSERT INTO silkroad.extras ("name", price)
VALUES
    ('Airport pickup', 45),
    ('Late checkout', 30),
    ('Welcome basket', 18)
;
