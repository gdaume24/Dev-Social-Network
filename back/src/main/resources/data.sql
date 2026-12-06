-- Vérifie si les données existent déjà avant de les insérer
INSERT INTO theme (name, description)
SELECT 'Spring', "Description: lorem ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard..."
WHERE NOT EXISTS (SELECT 1 FROM theme WHERE name = 'Spring');

INSERT INTO theme (name, description)
SELECT 'MySQL', "Description: lorem ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard..."
WHERE NOT EXISTS (SELECT 1 FROM theme WHERE name = 'MySQL');

INSERT INTO theme (name, description)
SELECT 'Java', "Description: lorem ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard..."
WHERE NOT EXISTS (SELECT 1 FROM theme WHERE name = 'Java');

INSERT INTO theme (name, description)
SELECT 'Next.js', "Description: lorem ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard..."
WHERE NOT EXISTS (SELECT 1 FROM theme WHERE name = 'Next.js');

INSERT INTO theme (name, description)
SELECT 'Python', "Description: lorem ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard..."
WHERE NOT EXISTS (SELECT 1 FROM theme WHERE name = 'Python');

INSERT INTO theme (name, description)
SELECT 'React', "Description: lorem ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard..."
WHERE NOT EXISTS (SELECT 1 FROM theme WHERE name = 'React');
-- ==== Données de démonstration (idempotentes : rien n'est inséré deux fois) ====
UPDATE theme SET description = 'Le langage historique des systèmes d''entreprise : JVM, Spring, performances et bonnes pratiques.' WHERE name = 'Java' AND description LIKE 'Description: lorem%';
UPDATE theme SET description = 'Spring Boot, Spring Security, Spring Data : construire des API robustes rapidement.' WHERE name = 'Spring' AND description LIKE 'Description: lorem%';
UPDATE theme SET description = 'Modélisation, requêtes, index et optimisation des bases de données relationnelles.' WHERE name = 'MySQL' AND description LIKE 'Description: lorem%';
UPDATE theme SET description = 'Le framework React pour le rendu serveur et les sites rapides.' WHERE name = 'Next.js' AND description LIKE 'Description: lorem%';
UPDATE theme SET description = 'Scripts, data, IA : le couteau suisse des développeurs.' WHERE name = 'Python' AND description LIKE 'Description: lorem%';
UPDATE theme SET description = 'Composants, hooks et écosystème de la bibliothèque front-end de Meta.' WHERE name = 'React' AND description LIKE 'Description: lorem%';
INSERT INTO user (email, user_name, `password`) SELECT 'demo@devsocial.fr', 'demo', '$2a$10$a1bg0eWmT15HpFSPGDWPwOTBLu0qH8WmWahU0Z2BvUnR7OxJEBiY.' WHERE NOT EXISTS (SELECT 1 FROM user WHERE email = 'demo@devsocial.fr');
INSERT INTO user (email, user_name, `password`) SELECT 'lea.martin@devsocial.fr', 'lea_dev', '$2a$10$yXXzzVFpWhKfMHbXmeqghe9.QudTny1aYFSm0Md/B26kAHvHtnb9S' WHERE NOT EXISTS (SELECT 1 FROM user WHERE email = 'lea.martin@devsocial.fr');
INSERT INTO user (email, user_name, `password`) SELECT 'tom.bernard@devsocial.fr', 'tom_backend', '$2a$10$3WHgoPuGUDXR7VYAuDMfme4mWjTpg2uQt9WxhZlSwPNFG0A/fv7Y6' WHERE NOT EXISTS (SELECT 1 FROM user WHERE email = 'tom.bernard@devsocial.fr');
INSERT INTO user_themes (user_id, theme_id) SELECT u.id, t.id FROM user u, theme t WHERE u.email = 'demo@devsocial.fr' AND t.name = 'Java' AND NOT EXISTS (SELECT 1 FROM user_themes ut WHERE ut.user_id = u.id AND ut.theme_id = t.id);
INSERT INTO user_themes (user_id, theme_id) SELECT u.id, t.id FROM user u, theme t WHERE u.email = 'demo@devsocial.fr' AND t.name = 'Spring' AND NOT EXISTS (SELECT 1 FROM user_themes ut WHERE ut.user_id = u.id AND ut.theme_id = t.id);
INSERT INTO user_themes (user_id, theme_id) SELECT u.id, t.id FROM user u, theme t WHERE u.email = 'demo@devsocial.fr' AND t.name = 'Python' AND NOT EXISTS (SELECT 1 FROM user_themes ut WHERE ut.user_id = u.id AND ut.theme_id = t.id);
INSERT INTO article (title, author, content, date, user_id, theme_id) SELECT 'Sécuriser une API Spring Boot avec JWT en 5 étapes', 'lea_dev', 'Un filtre qui lit le jeton, un service qui le valide, une configuration qui protège les routes : voici comment j''ai mis en place l''authentification stateless de ce réseau social, et les pièges à éviter (clé trop courte, CORS derrière un proxy).', '2026-11-20 09:15:00', u.id, t.id FROM user u, theme t WHERE u.email = 'lea.martin@devsocial.fr' AND t.name = 'Spring' AND NOT EXISTS (SELECT 1 FROM article WHERE title = 'Sécuriser une API Spring Boot avec JWT en 5 étapes');
INSERT INTO article (title, author, content, date, user_id, theme_id) SELECT 'Records Java : adieu les DTO verbeux', 'tom_backend', 'Depuis Java 16, les records remplacent avantageusement les classes de données : immuables, concis, avec equals et hashCode générés. Retour d''expérience sur la migration de nos DTO.', '2026-11-24 14:30:00', u.id, t.id FROM user u, theme t WHERE u.email = 'tom.bernard@devsocial.fr' AND t.name = 'Java' AND NOT EXISTS (SELECT 1 FROM article WHERE title = 'Records Java : adieu les DTO verbeux');
INSERT INTO article (title, author, content, date, user_id, theme_id) SELECT 'Pourquoi je garde Python pour mes prototypes IA', 'demo', 'Pandas pour explorer, scikit-learn pour un premier modèle, FastAPI pour l''exposer : en une journée on a un prototype testable. Java reprend la main quand il faut industrialiser.', '2026-11-28 18:05:00', u.id, t.id FROM user u, theme t WHERE u.email = 'demo@devsocial.fr' AND t.name = 'Python' AND NOT EXISTS (SELECT 1 FROM article WHERE title = 'Pourquoi je garde Python pour mes prototypes IA');
INSERT INTO article (title, author, content, date, user_id, theme_id) SELECT 'Virtual threads : ce qui change pour nos serveurs', 'lea_dev', 'Java 21 rend les threads virtuels stables. Pour une API qui attend surtout la base de données, c''est des milliers de requêtes simultanées sans réécrire le code en réactif.', '2026-12-02 11:45:00', u.id, t.id FROM user u, theme t WHERE u.email = 'lea.martin@devsocial.fr' AND t.name = 'Java' AND NOT EXISTS (SELECT 1 FROM article WHERE title = 'Virtual threads : ce qui change pour nos serveurs');
INSERT INTO comment (content, date, author, article_id, user_id) SELECT 'Très clair, merci ! Le point sur le CORS derrière un proxy m''a sauvé la mise.', '2026-11-21 10:00:00', 'demo', ar.id, u.id FROM article ar, user u WHERE ar.title = 'Sécuriser une API Spring Boot avec JWT en 5 étapes' AND u.email = 'demo@devsocial.fr' AND NOT EXISTS (SELECT 1 FROM comment cm WHERE cm.content = 'Très clair, merci ! Le point sur le CORS derrière un proxy m''a sauvé la mise.');
INSERT INTO comment (content, date, author, article_id, user_id) SELECT 'Tu stockes le jeton où côté front ? localStorage ou cookie HttpOnly ?', '2026-11-21 12:20:00', 'tom_backend', ar.id, u.id FROM article ar, user u WHERE ar.title = 'Sécuriser une API Spring Boot avec JWT en 5 étapes' AND u.email = 'tom.bernard@devsocial.fr' AND NOT EXISTS (SELECT 1 FROM comment cm WHERE cm.content = 'Tu stockes le jeton où côté front ? localStorage ou cookie HttpOnly ?');
INSERT INTO comment (content, date, author, article_id, user_id) SELECT 'Même constat : prototype en Python, production en Java. Le meilleur des deux mondes.', '2026-11-29 08:40:00', 'lea_dev', ar.id, u.id FROM article ar, user u WHERE ar.title = 'Pourquoi je garde Python pour mes prototypes IA' AND u.email = 'lea.martin@devsocial.fr' AND NOT EXISTS (SELECT 1 FROM comment cm WHERE cm.content = 'Même constat : prototype en Python, production en Java. Le meilleur des deux mondes.');
