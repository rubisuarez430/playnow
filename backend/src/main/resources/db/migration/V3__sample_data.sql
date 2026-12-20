-- =============================================================
-- V3 - Sample data (only on an empty database)
-- Password for every sample user: 123456 (BCrypt hash)
-- Dates are relative to the moment the data is loaded.
-- =============================================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM users) THEN
        RETURN;
    END IF;
    -- The sample bids are historical: skip the live bid validation
    PERFORM set_config('playnow.skip_bid_check', 'on', true);
    PERFORM set_config('playnow.source', 'seed', true);

    INSERT INTO users (first_name, last_name, email, password_hash, birth_date, role, blocked) VALUES
    ('Laura', 'Mendoza', 'laura.mendoza@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1998-04-12', 'admin', FALSE),
    ('Andrés', 'Rojas', 'andres.rojas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2000-09-03', 'client', FALSE),
    ('Camila', 'Vargas', 'camila.vargas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2002-01-25', 'client', FALSE),
    ('Diego', 'Castro', 'diego.castro@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1995-11-30', 'client', FALSE),
    ('Valentina', 'Ortiz', 'valentina.ortiz@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1999-06-18', 'client', TRUE);

    INSERT INTO products (name, description, starting_price, image_url, category, seller_id, published_at) VALUES
    ('Bicicleta de montaña', 'Rin 29, marco de aluminio, cambios Shimano de 21 velocidades. Poco uso, siempre guardada bajo techo.', 850000.00, 'https://playnow.local/img/bicicleta.jpg', 'sports', 2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 days'),
    ('Consola de videojuegos', 'Incluye dos controles inalámbricos y tres juegos físicos. Funciona perfectamente.', 1200000.00, 'https://playnow.local/img/consola.jpg', 'technology', 3, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '10 days'),
    ('Reloj de bolsillo antiguo', 'Reloj de colección de los años 50, mecanismo de cuerda revisado y funcionando.', 300000.00, 'https://playnow.local/img/reloj.jpg', 'collectibles', 2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day'),
    ('Lámpara de pie nórdica', 'Base de madera natural y pantalla de lino. Ideal para sala o estudio.', 180000.00, 'https://playnow.local/img/lampara.jpg', 'home', 4, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days'),
    ('Chaqueta de cuero', 'Talla M, cuero genuino color café, forro interior acolchado.', 250000.00, 'https://playnow.local/img/chaqueta.jpg', 'fashion', 3, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day'),
    ('Cuadro al óleo', 'Paisaje de los Andes pintado a mano, 60 x 80 cm, con marco de madera.', 420000.00, 'https://playnow.local/img/cuadro.jpg', 'art', 4, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day'),
    ('Audífonos inalámbricos', 'Cancelación de ruido, 30 horas de batería, con estuche de carga.', 320000.00, 'https://playnow.local/img/audifonos.jpg', 'technology', 2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '6 hours');

    INSERT INTO auctions (product_id, start_date, end_date, min_increment, current_price, status, winner_id) VALUES
    (1, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day',   (now() AT TIME ZONE 'America/Bogota') + INTERVAL '2 days 5 hours', 20000.00,  890000.00, 'active', NULL),
    (2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '8 days',  (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days',         50000.00, 1300000.00, 'finished', 4),
    (3, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 hours', (now() AT TIME ZONE 'America/Bogota') + INTERVAL '4 days',         10000.00,  300000.00, 'active', NULL),
    (4, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day',   (now() AT TIME ZONE 'America/Bogota') + INTERVAL '50 minutes',     10000.00,  210000.00, 'active', NULL),
    (5, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours', (now() AT TIME ZONE 'America/Bogota') + INTERVAL '1 day 3 hours',  15000.00,  265000.00, 'active', NULL),
    (6, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '5 hours', (now() AT TIME ZONE 'America/Bogota') + INTERVAL '6 days',         25000.00,  420000.00, 'active', NULL);

    INSERT INTO bids (auction_id, user_id, amount, created_at) VALUES
    (1, 3,  870000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '20 hours'),
    (1, 4,  890000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours'),
    (2, 2, 1250000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '5 days'),
    (2, 4, 1300000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 days'),
    (4, 2,  200000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '10 hours'),
    (4, 3,  210000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 hours'),
    (5, 4,  265000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 hour');

    INSERT INTO notifications (user_id, type, message, created_at, is_read) VALUES
    (2, 'outbid', 'Tu puja en "Lámpara de pie nórdica" fue superada.', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 hours', FALSE),
    (2, 'auction_finished', 'La subasta de "Consola de videojuegos" finalizó. No fuiste el ganador.', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days', TRUE),
    (2, 'new_bid', 'Recibiste una puja de $890.000 en "Bicicleta de montaña".', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours', FALSE),
    (3, 'outbid', 'Tu puja en "Bicicleta de montaña" fue superada.', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours', FALSE),
    (4, 'auction_won', '¡Ganaste la subasta de "Consola de videojuegos"!', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days', TRUE);

    INSERT INTO ai_suggestions (user_id, product_id, reason) VALUES
    (2, 6, 'Te gustan los artículos de colección y arte.'),
    (2, 5, 'Popular entre usuarios con tus intereses.'),
    (3, 3, 'Has participado en subastas de artículos de colección.'),
    (4, 1, 'Productos similares a tus últimas pujas.');

    PERFORM set_config('playnow.skip_bid_check', 'off', true);
END
$$;
