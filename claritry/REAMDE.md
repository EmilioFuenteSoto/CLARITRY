# Claritry · Piedra, Papel y Tijera

Juego de cartas con Spring Boot, Thymeleaf, Spring Data JPA y MySQL.

## 1. MySQL (Docker)

    docker run -d --name claritry-mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=claritry -p 3306:3306 -v claritry-data:/var/lib/mysql mysql:9.7

Los datos de conexión están en `src/main/resources/application.properties`
(usuario `root`, contraseña `root`, base de datos `claritry`).

## 2. Datos iniciales

Hibernate crea las tablas (`ddl-auto=update`) y después se ejecuta `src/main/resources/data.sql`
(`spring.sql.init.mode=always` + `spring.jpa.defer-datasource-initialization=true`).
Carga 18 cartas, 3 mazos del ordenador y sus 24 asociaciones con `INSERT IGNORE`.
Como `codigo` es único en cartas y mazos, y `(mazo_id, carta_id)` es único en `mazo_carta`,
al reiniciar no se duplica nada.

## 3. Arrancar

1. Arranca el contenedor de MySQL.
2. Ejecuta `ClaritryApplication` (o `./mvnw spring-boot:run`).
3. Abre http://localhost:8080

## 4. Imágenes

Las imágenes que subes se guardan en la carpeta `uploads/` de la raíz del proyecto
y se sirven en `/uploads/...`. Siguen disponibles tras reiniciar.

## 5. Reglas

Están en la página /reglas, enlazada desde el inicio.