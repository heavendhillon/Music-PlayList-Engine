
package model;

public class SongPlayCount {

    private Song song;
    private int playCount;

    public SongPlayCount(Song song, int playCount) {
        this.song = song;
        this.playCount = playCount;
    }

    public Song getSong() {
        return song;
    }

    public int getPlayCount() {
        return playCount;
    }
}

