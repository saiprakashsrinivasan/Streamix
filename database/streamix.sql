CREATE DATABASE IF NOT EXISTS streamix_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE streamix_db;
-- Spring Data JPA creates users, songs, favorites, playlists, playlist_songs and play_history.
-- To grant an existing account administrator access, first register normally, then run:
-- UPDATE users SET role='ADMIN' WHERE email='your-admin-email@example.com';
