DELETE FROM note_tags;
DELETE FROM notes;
DELETE FROM tags;

ALTER SEQUENCE notes_id_seq RESTART WITH 1;
ALTER SEQUENCE tags_id_seq RESTART WITH 1;

-- Tags
INSERT INTO tags (name) VALUES ('работа') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('личное') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('идеи') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('важное') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('проекты') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('учёба') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('здоровье') ON CONFLICT (name) DO NOTHING;
INSERT INTO tags (name) VALUES ('путешествия') ON CONFLICT (name) DO NOTHING;

-- Notes
INSERT INTO notes (title, content, is_deleted, created_at, updated_at) VALUES
('Список покупок', 'Молоко, хлеб, яйца, масло, сыр, помидоры, огурцы, зелень', false, NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),
('Идеи для проекта', 'Создать мобильное приложение для заметок с тегами и поиском. Использовать React Native и Spring Boot.', false, NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
('Рецепт пасты', 'Спагетти, чеснок, оливковое масло, пармезан, перец чили. Варить 8 минут.', false, NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'),
('Книги к прочтению', '1. Чистый код (Роберт Мартин) 2. Программист-прагматик 3. Архитектура корпоративных приложений', false, NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'),
('План тренировок', 'Понедельник: грудь + трицепс, Среда: спина + бицепс, Пятница: ноги + плечи', false, NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days'),
('Заметки по TypeScript', 'Generics, Utility Types, Type Guards, Discriminated Unions', false, NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days'),
('Маршрут путешествия', 'Москва -> Казань -> Екатеринбург -> Новосибирск -> Иркутск -> Владивосток', false, NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days'),
('Ремонт в квартире', 'Покрасить стены в гостиной, заменить розетки, повесить карниз, собрать шкаф', false, NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days'),
('Фильмы на выходные', 'Интерстеллар, Начало, Остров проклятых, Бойцовский клуб', false, NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days'),
('Spring Boot шпаргалка', '@RestController, @Service, @Repository, @Entity, @Transactional', false, NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days'),
('Подарки коллегам', 'Маше - книгу, Пете - кружку, Ире - сертификат, Вове - настольную игру', false, NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'),
('Пост в блог', 'Написать статью про переход с JavaScript на TypeScript в крупном проекте', false, NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'),
('Docker команды', 'docker ps, docker-compose up -d, docker logs -f, docker exec -it container sh', false, NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'),
('Контакты врачей', 'Терапевт: +7-999-123-45-67, Стоматолог: +7-999-765-43-21', false, NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'),
('Идеи для стартапа', 'Приложение для поиска партнёров по тренировкам рядом с домом', false, NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days'),
('React Native notes', 'FlatList, VirtualizedList, ключи, оптимизация с getItemLayout', false, NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days'),
('Цитаты', 'Будь изменением, которое хочешь видеть в мире', false, NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days'),
('Пароли для локальной разработки', 'admin/test1234', false, NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days'),
('Расписание встреч', 'Пн 10:00 стендап, Ср 15:00 ретро, Пт 12:00 демо', false, NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days'),
('Git шпаргалка', 'git rebase -i HEAD~3, git cherry-pick, git stash pop, git reflog', false, NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days');

-- Note-Tag links
INSERT INTO note_tags (note_id, tag_id) VALUES
(1, 1), (1, 2),
(2, 1), (2, 5), (2, 3),
(3, 2),
(4, 2), (4, 6),
(5, 7), (5, 2),
(6, 1), (6, 6),
(7, 8), (7, 2),
(8, 2),
(9, 2),
(10, 1), (10, 6),
(11, 2), (11, 1),
(12, 1), (12, 3),
(13, 1), (13, 5),
(14, 2), (14, 7),
(15, 3), (15, 5), (15, 7),
(16, 1), (16, 5), (16, 6),
(17, 2), (17, 4),
(18, 2), (18, 4),
(19, 1), (19, 4),
(20, 1), (20, 6);