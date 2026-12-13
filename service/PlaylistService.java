package service;



import dao.PlaylistDAO;
import model.Playlist;
import model.Song;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class PlaylistService {

    private final PlaylistDAO playlistDAO = new PlaylistDAO();

    // CREATE PLAYLIST
    public int createPlaylist(String name) throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Playlist name cannot be empty."
            );
        }

        return playlistDAO.createPlaylist(name.trim());
    }

    // VIEW ALL PLAYLISTS
    public List<Playlist> getAllPlaylists() throws SQLException {

        return playlistDAO.getAllPlaylists();
    }

    // RENAME PLAYLIST
    public boolean renamePlaylist(int id, String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Playlist name cannot be empty."
            );
        }

        return playlistDAO.renamePlaylist(id, name.trim());
    }

    // DELETE PLAYLIST
    public boolean deletePlaylist(int id) throws SQLException {

        return playlistDAO.deletePlaylist(id);
    }

    // ADD SONG TO PLAYLIST
    public boolean addSongToPlaylist(int playlistId, int songId)
            throws SQLException {

        return playlistDAO.addSongToPlaylist(
                playlistId, songId
        );
    }

    // REMOVE SONG FROM PLAYLIST
    public boolean removeSongFromPlaylist(int playlistId, int songId)
            throws SQLException {

        return playlistDAO.removeSongFromPlaylist(
                playlistId, songId
        );
    }

    // VIEW PLAYLIST SONGS
    public List<Song> getPlaylistSongs(int playlistId)
            throws SQLException {

        return playlistDAO.getPlaylistSongs(playlistId);
    }

    // CHANGE SONG POSITION
    public boolean changeSongPosition(
            int playlistId, int songId, int newPosition)
            throws SQLException {

        return playlistDAO.changeSongPosition(
                playlistId, songId, newPosition
        );
    }

    // SHUFFLE PLAYLIST
    public List<Song> shufflePlaylist(int playlistId)
            throws SQLException {

        List<Song> shuffledSongs = new ArrayList<>(
                playlistDAO.getPlaylistSongs(playlistId)
        );

        Collections.shuffle(shuffledSongs);

        return shuffledSongs;
    }
    // SEARCH SONGS BY TITLE
     public List<Song> searchByTitle(int playlistId, String title)
        throws SQLException {
            if (title == null || title.isBlank()) {
    throw new IllegalArgumentException("Search keyword cannot be empty.");
}

    List<Song> songs = getPlaylistSongs(playlistId);

    return songs.stream()
            .filter(s -> s.getTitle().toLowerCase()
                    .contains(title.toLowerCase()))
            .collect(Collectors.toList());
}

   // SEARCH SONGS BY ARTIST
   public List<Song> searchByArtist(int playlistId, String artist)
        throws SQLException {
            if (artist == null || artist.isBlank()) {
    throw new IllegalArgumentException("Search keyword cannot be empty.");
}

    List<Song> songs = getPlaylistSongs(playlistId);

    return songs.stream()
            .filter(s -> s.getArtist().toLowerCase()
                    .contains(artist.toLowerCase()))
            .collect(Collectors.toList());
}

   // SEARCH SONGS BY GENRE
    public List<Song> searchByGenre(int playlistId, String genre)
        throws SQLException {
            if (genre == null || genre.isBlank()) {
    throw new IllegalArgumentException("Search keyword cannot be empty.");
}
    List<Song> songs = getPlaylistSongs(playlistId);

    return songs.stream()
            .filter(s -> s.getGenre().toLowerCase()
                    .contains(genre.toLowerCase()))
            .collect(Collectors.toList());
}
// SORT PLAYLIST SONGS
public List<Song> sortPlaylist(int playlistId, String criteria)
        throws SQLException {

    List<Song> songs = new ArrayList<>(
            getPlaylistSongs(playlistId)
    );

    switch (criteria) {

        case "title":
            songs.sort(Comparator.comparing(
                    Song::getTitle,
                    String.CASE_INSENSITIVE_ORDER
            ));
            break;

        case "artist":
            songs.sort(Comparator.comparing(
                    Song::getArtist,
                    String.CASE_INSENSITIVE_ORDER
            ));
            break;

        case "duration":
            songs.sort(Comparator.comparingInt(
                    Song::getDuration
            ));
            break;

        default:
            throw new IllegalArgumentException("Invalid sorting criteria.");
    }

    return songs;
}
// GET PLAYLIST STATISTICS
public void showPlaylistStatistics(int playlistId)
        throws SQLException {

    List<Song> songs = getPlaylistSongs(playlistId);

    if (songs.isEmpty()) {
        System.out.println("Playlist is empty.");
        return;
    }

    // Total number of songs
    int totalSongs = songs.size();

    // Total duration
    int totalDuration = songs.stream()
            .mapToInt(Song::getDuration)
            .sum();

    // Average duration
    double averageDuration = songs.stream()
            .mapToInt(Song::getDuration)
            .average()
            .orElse(0);

    // Most common artist
    String mostCommonArtist = songs.stream()
            .collect(Collectors.groupingBy(
                    Song::getArtist,
                    Collectors.counting()
            ))
            .entrySet()
            .stream()
            .max(Comparator.comparingLong(
                    entry -> entry.getValue()
            ))
            .get()
            .getKey();

    System.out.println("\n========== PLAYLIST STATISTICS ==========");
    System.out.println("Total Songs: " + totalSongs);
    System.out.println("Total Duration: " + totalDuration + " seconds");
    System.out.println("Average Duration: " + averageDuration + " seconds");
    System.out.println("Most Common Artist: " + mostCommonArtist);
}
    
}
