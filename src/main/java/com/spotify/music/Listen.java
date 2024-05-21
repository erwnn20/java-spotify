package com.spotify.music;

import java.util.Date;

public abstract class Listen
{
    protected String title;
    protected String artist;
    protected String genre;
    protected int length;
    protected int nbrListeners;
    protected Date releaseDate;

    public Listen(String title, String artist, String genre, int length, int nbrListeners, Date releaseDate)
    {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.length = length;
        this.nbrListeners = nbrListeners;
        this.releaseDate = releaseDate;
    }

    protected void play()
    {
        //this is a method for Override in subclass
    }







    public String getTitle()
    {
        return title;
    }

    public void setTitle(String newTitle)
    {
        this.title = newTitle;
    }

    public String getArtist()
    {
        return artist;
    }

    public void setArtist(String newArtist)
    {
        this.artist = newArtist;
    }

    public String getGenre()
    {
        return genre;
    }

    public void setGenre(String newGenre)
    {
        this.genre = newGenre;
    }

    public int getLength()
    {
        return length;
    }

    public void setLength(int newLength)
    {
        this.length = newLength;
    }

    public int getNbrListeners()
    {
        return nbrListeners;
    }

    public void setNbrListeners(int newNbrListeners)
    {
        this.nbrListeners = newNbrListeners;
    }

    public Date getReleaseDate()
    {
        return releaseDate;
    }

    public void setReleaseDate(Date newReleaseDate)
    {
        this.releaseDate = newReleaseDate;
    }

}
