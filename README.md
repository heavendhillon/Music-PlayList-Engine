# 🎵 Music Playlist Engine

A Java-based console application for managing songs, organizing playlists, simulating music playback, and analyzing listening activity.

Built using **Java 17, JDBC, and MySQL**, this project demonstrates practical applications of Object-Oriented Programming, Collections Framework, Stream API, SQL operations, and Multithreading.

## 🚀 Features

### 1. Song Management
- Add new songs to the music library.
- View all available songs.
- Search songs by ID, title, or artist.
- Update existing song details.
- Delete songs from the library.
- Automatically generate Song IDs using MySQL `AUTO_INCREMENT`.

### 2. Playlist Management
- Create new playlists.
- View all playlists.
- Rename existing playlists.
- Delete playlists.
- Add songs to playlists.
- Remove songs from playlists.
- Reorder songs within a playlist.

### 3. Playlist Search & Sorting
- Search songs within a playlist by:
  - Title
  - Artist
  - Genre
- Sort playlist songs by:
  - Title
  - Artist
  - Duration

### 4. Playlist Statistics
Generate useful insights about a playlist:
- Total number of songs.
- Total playlist duration.
- Average song duration.
- Most common artist.

### 5. Playback System
- Load a playlist for playback.
- Play the currently selected song.
- Navigate to the next song.
- Navigate to the previous song.
- Shuffle playlist order.
- View the currently selected song.

**Note:** Playback is simulated through console output and background processing; actual audio playback is not implemented.

### 6. Playback History
- Automatically record songs processed by the playback service.
- Store playback records in the MySQL database.
- View recently played songs.

### 7. Top 5 Most Played Songs
- Calculate how many times each song has been played.
- Rank songs by playback count.
- Display the five most-played songs.
- Generate rankings using SQL aggregation.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| JDBC | Java-MySQL connectivity |
| MySQL 8 | Relational database |
| Collections Framework | Managing song and playlist data |
| Stream API | Filtering, sorting and analytics |
| Multithreading | Background playback processing |
| Producer-Consumer Pattern | Queue-based playback processing |
| VS Code | Development environment |

## 📂 Project Structure

```text
MusicPlaylistEngine/
│
├──
