-- =====================================================================
-- I-2) Insertion d'un nouveau film dans stock.film
-- Exécution : mysql -u root -p < sql/03_insert_film.sql
-- =====================================================================

-- Avant l'insertion : le film n'existe nulle part
SELECT COUNT(*) AS avant_film      FROM stock.film      WHERE title = 'TERANGA EXPRESS';
SELECT COUNT(*) AS avant_film_text FROM stock.film_text WHERE title = 'TERANGA EXPRESS';

-- Insertion UNIQUEMENT dans stock.film
-- (film_id est AUTO_INCREMENT, last_update a une valeur par défaut)
INSERT INTO stock.film
    (title, description, release_year, language_id, original_language_id,
     rental_duration, rental_rate, length, replacement_cost, rating, special_features)
VALUES
    ('TERANGA EXPRESS',
     'A Thrilling Journey of a DVD Seller And a Student who must Restore a Crashed Database in Thies',
     2026, 5, NULL, 5, 2.99, 105, 19.99, 'PG-13', 'Trailers,Behind the Scenes');

SET @new_film_id = LAST_INSERT_ID();
SELECT @new_film_id AS nouveau_film_id;

-- Vérifications (question I-3)
SELECT film_id, title, release_year, language_id, rating
FROM stock.film WHERE film_id = @new_film_id;

SELECT film_id, title, description
FROM stock.film_text WHERE film_id = @new_film_id;      -- rempli par le trigger stock.ins_film

SELECT FID, title, category, price, length, rating, actors
FROM stock.film_list WHERE FID = @new_film_id;          -- vue calculée sur stock.film
