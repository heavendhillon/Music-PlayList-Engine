package dao;
import config.DBConnection;
import model.Playlist;
import model.Song;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAO {

    // CREATE PLAYLIST
    public int createPlaylist(String name) throws SQLException {

        String query = "INSERT INTO playlists (playlist_name) VALUES (?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(
                     query, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, name);
            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }

    // VIEW ALL PLAYLISTS
    public List<Playlist> getAllPlaylists() throws SQLException {

        List<Playlist> playlists = new ArrayList<>();

        String query = "SELECT * FROM playlists ORDER BY playlist_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                Timestamp timestamp = rs.getTimestamp("created_at");

                playlists.add(new Playlist(
                        rs.getInt("playlist_id"),
                        rs.getString("playlist_name"),
                        timestamp == null ? null : timestamp.toLocalDateTime()
                ));
            }
        }

        return playlists;
    }

    // RENAME PLAYLIST
    public boolean renamePlaylist(int id, String newName)
            throws SQLException {

        String query = "UPDATE playlists SET playlist_name=? " +
                "WHERE playlist_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, newName);
            pst.setInt(2, id);

            return pst.executeUpdate() > 0;
        }
    }

    // DELETE PLAYLIST
    public boolean deletePlaylist(int id) throws SQLException {

        String query = "DELETE FROM playlists WHERE playlist_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);

            return pst.executeUpdate() > 0;
        }
    }
    public int SearchSongsinplaylist(int playlistId,int songId) throws Exception{
        
        String query="Select * from playlist_songs where song_id=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(query)){
                
                ps.setInt(1,playlistId);
                ResultSet rs=ps.executeQuery();
                while(rs.next()){
                    return rs.getInt(1);
                }
            }
            return -1;
            
       

    }
 
    // ADD SONG TO PLAYLIST
    public boolean addSongToPlaylist(int playlistId, int songId)
            throws SQLException {

        String query = """
                INSERT INTO playlist_songs
                (playlist_id, song_id, position)
                SELECT ?, ?, COALESCE(MAX(position), 0) + 1
                FROM playlist_songs
                WHERE playlist_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, playlistId);
            pst.setInt(2, songId);
            pst.setInt(3, playlistId);

            return pst.executeUpdate() > 0;
        }
    }

    // REMOVE SONG FROM PLAYLIST
    public boolean removeSongFromPlaylist(int playlistId, int songId)
            throws SQLException {

        String query = "DELETE FROM playlist_songs " +
                "WHERE playlist_id=? AND song_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, playlistId);
            pst.setInt(2, songId);

            return pst.executeUpdate() > 0;
        }
    }

    // VIEW SONGS INSIDE A PLAYLIST
    public List<Song> getPlaylistSongs(int playlistId)
            throws SQLException {

        List<Song> songs = new ArrayList<>();

        String query = """
                SELECT s.*
                FROM songs s
                JOIN playlist_songs ps
                ON s.song_id = ps.song_id
                WHERE ps.playlist_id = ?
                ORDER BY ps.position, s.song_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, playlistId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    songs.add(new Song(
                            rs.getInt("song_id"),
                            rs.getString("title"),
                            rs.getString("artist"),
                            rs.getString("album"),
                            rs.getString("genre"),
                            rs.getInt("duration")
                    ));
                }
            }
        }

        return songs;
    }

    // CHANGE SONG POSITION
    public boolean changeSongPosition(
            int playlistId, int songId, int newPosition)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int oldPosition;
                int count;

                String countQuery =
                        "SELECT COUNT(*) FROM playlist_songs WHERE playlist_id=?";

                try (PreparedStatement pst = con.prepareStatement(countQuery)) {
                    pst.setInt(1, playlistId);

                    try (ResultSet rs = pst.executeQuery()) {
                        rs.next();
                        count = rs.getInt(1);
                    }
                }

                if (newPosition < 1 || newPosition > count) {
                    con.rollback();
                    return false;
                }

                String positionQuery =
                        "SELECT position FROM playlist_songs " +
                        "WHERE playlist_id=? AND song_id=?";

                try (PreparedStatement pst = con.prepareStatement(positionQuery)) {
                    pst.setInt(1, playlistId);
                    pst.setInt(2, songId);

                    try (ResultSet rs = pst.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        oldPosition = rs.getInt("position");
                    }
                }

                if (oldPosition == newPosition) {
                    con.commit();
                    return true;
                }

                // Temporarily move the selected song out of the way
                String tempQuery =
                        "UPDATE playlist_songs SET position=-1 " +
                        "WHERE playlist_id=? AND song_id=?";

                try (PreparedStatement pst = con.prepareStatement(tempQuery)) {
                    pst.setInt(1, playlistId);
                    pst.setInt(2, songId);
                    pst.executeUpdate();
                }

                // Shift the other songs
                String shiftQuery;

                if (oldPosition < newPosition) {
                    shiftQuery = "UPDATE playlist_songs " +
                            "SET position=position-1 " +
                            "WHERE playlist_id=? AND position>? AND position<=?";
                } else {
                    shiftQuery = "UPDATE playlist_songs " +
                            "SET position=position+1 " +
                            "WHERE playlist_id=? AND position>=? AND position<?";
                }

                try (PreparedStatement pst = con.prepareStatement(shiftQuery)) {
                    pst.setInt(1, playlistId);
                    pst.setInt(2, Math.min(oldPosition, newPosition));
                    pst.setInt(3, Math.max(oldPosition, newPosition));
                    pst.executeUpdate();
                }

                // Set the selected song to its new position
                String finalQuery =
                        "UPDATE playlist_songs SET position=? " +
                        "WHERE playlist_id=? AND song_id=?";

                try (PreparedStatement pst = con.prepareStatement(finalQuery)) {
                    pst.setInt(1, newPosition);
                    pst.setInt(2, playlistId);
                    pst.setInt(3, songId);
                    pst.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
