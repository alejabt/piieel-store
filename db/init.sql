-- Se ejecuta solo la primera vez que arranca el contenedor de MySQL.
-- Una base de datos por microservicio (patrón Database per Service).
CREATE DATABASE IF NOT EXISTS db_usuarios;
CREATE DATABASE IF NOT EXISTS db_catalogo;
CREATE DATABASE IF NOT EXISTS db_ventas;

GRANT ALL PRIVILEGES ON db_usuarios.* TO 'piieel'@'%';
GRANT ALL PRIVILEGES ON db_catalogo.* TO 'piieel'@'%';
GRANT ALL PRIVILEGES ON db_ventas.* TO 'piieel'@'%';
FLUSH PRIVILEGES;
