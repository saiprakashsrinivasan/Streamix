# STREAMIX — Music Streaming Application

Streamix is a Java 21 / Spring Boot 3.5 application with MySQL, JWT authentication and a browser-based music library/player.

## Features
- Registration and login with BCrypt password hashing and JWT.
- Roles: USER, PREMIUM and ADMIN. Public registration always creates USER.
- Music discovery and search by song title or artist.
- HTML5 audio player: play, pause, previous, next, seek and volume.
- User favourites, playlists and listening history.
- ADMIN song upload (audio and optional cover image), metadata edit/delete endpoints and user listing.
- Uploaded media is stored in the local `uploads/` directory and served from `/uploads/**`.

## Requirements
- JDK 21
- MySQL 8+
- Maven 3.9+
- VS Code (optional)

## Setup
1. Extract the ZIP and open the `Streamix` folder (the folder containing `pom.xml`).
2. Create the database by running `database/streamix.sql` in MySQL Workbench.
3. Set the database password in `src/main/resources/application.properties`, or provide environment variables:
   - `DB_USERNAME` (default `root`)
   - `DB_PASSWORD`
   - Optional `DB_URL`
4. Run `mvn clean spring-boot:run`.
5. Open `http://localhost:8080/`, register, and sign in.
6. The music dashboard is at `http://localhost:8080/home.html`.

## Create an administrator
Register a normal account through the UI. Then, in MySQL Workbench, run:
```sql
USE streamix_db;
UPDATE users SET role='ADMIN' WHERE email='your-admin-email@example.com';
```
Log out and log in again so a new JWT contains the ADMIN role. The Admin Studio then appears on the dashboard.

## API overview
All `/api/**` endpoints except `/api/auth/**` require `Authorization: Bearer <token>`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register USER |
| POST | `/api/auth/login` | Public | Login |
| GET | `/api/users/me` | Signed in | Current profile |
| GET | `/api/songs?search=` | Signed in | Browse/search |
| GET | `/api/songs/{id}` | Signed in | Song detail |
| GET/POST/DELETE | `/api/favorites[/{songId}]` | Signed in | Favourites |
| GET/POST | `/api/playlists` | Signed in | List/create playlists |
| POST/DELETE | `/api/playlists/{playlistId}/songs/{songId}` | Owner | Add/remove playlist song |
| DELETE | `/api/playlists/{playlistId}` | Owner | Delete playlist |
| GET | `/api/history` | Signed in | Listening history |
| POST | `/api/history/{songId}` | Signed in | Record playback |
| POST | `/api/admin/songs` | ADMIN | Multipart song upload |
| PUT/DELETE | `/api/admin/songs/{id}` | ADMIN | Update/delete song |
| GET | `/api/admin/users` | ADMIN | List users |

### Admin upload form fields
`title` (required), `artist` (required), `album`, `genre`, `durationSeconds`, `audio` (required file), `cover` (optional image).

## Configuration
- Upload directory defaults to `./uploads`; override with `UPLOAD_DIR`.
- Multipart max file size is 30 MB (request max 32 MB).
- JWT development secret is intentionally a local placeholder. Set a private random Base64 `JWT_SECRET` (at least 32 random bytes) before deployment.
- Use HTTPS, secure HttpOnly cookies, rate limiting, malware/content validation for uploads, and proper backups before production use.

## Run
Windows: `run-windows.bat` or `mvn spring-boot:run`
macOS/Linux: `chmod +x run-mac-linux.sh && ./run-mac-linux.sh`
