package music;

public class Music
{
    private String name;
    private String artist;
    private String album;
    private String genre;
    private String length;
    private int nbrListeners;

    public Music(String name, String artist, String album, String genre, String length)
    {
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.genre = genre;
        this.length = length;
    }

    public String getName()
    {
        return name;
    }

    public String getArtist()
    {
        return artist;
    }

    public String getAlbum()
    {
        return album;
    }

    public String getGenre()
    {
        return genre;
    }

    public String getLength()
    {
        return length;
    }

    public int getNbrListeners()
    {
        return nbrListeners;
    }

    public void setName(String newName)
    {
        this.name = newName;
    }

    public void setArtist(String newArtist)
    {
        this.artist = newArtist;
    }

    public void setAlbum(String newAlbum)
    {
        this.album = newAlbum;
    }

    public void setGenre(String newGenre)
        {
            this.genre = newGenre;
        }

    public void setLength(String newLength)
    {
        this.length = newLength;
    }

    public void setNbrListeners(int newNbrListeners)
    {
        this.nbrListeners = newNbrListeners;
    }


}
