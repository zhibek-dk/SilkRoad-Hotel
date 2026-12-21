INSERT INTO silkroad.extras(name,price)
VALUES ('Airport pickup',45),('Late checkout',30),('Welcome basket',18)
ON CONFLICT (name) DO NOTHING;
