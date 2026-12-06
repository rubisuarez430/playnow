-- Asigna la contrasena 123456 (cifrada con BCrypt) a los usuarios de prueba,
-- para poder probar el inicio de sesion de la API.
UPDATE usuario
SET contrasena_hash = '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm'
WHERE correo IN ('laura.mendoza@correo.com', 'andres.rojas@correo.com',
                 'camila.vargas@correo.com', 'diego.castro@correo.com');
