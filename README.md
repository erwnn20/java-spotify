![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)

# Java - Spotify

## Simulation of the Spotify application in Java.

## Table of Contents

- [Installation](#installation)
- [Usage](#usage)
- [Features](#features)
- [Authors](#authors)

## Installation

Instructions to install the project locally :

### Prerequisites

- Java 22
- Maven 4.0

### Steps

1. Clone the repository :
    ```bash
    git clone https://ytrack.learn.ynov.com/git/rcorenti/JavaSpotify.git
    cd JavaSpotify
    ```

2. Compile and package the project :
    ```bash
    mvn clean install
    ```

## Usage

To run the project :

```bash
java -jar target/JavaSpotify-1.0.jar
```

## Features

### User Authentication and Creation

* **User** :
    * Simulate listening to musics, playlists, albums, and artists
    * Create and Modify playlists

* **Artist** :
    * Create Singles
    * Create and Modify albums

* **Administrator** :
    * Create and Modify various elements :
        * Music
        * Playlist
        * Album
        * Artist

### Data Loading and Saving

User data, as well as music, playlists, albums, and artists, are loaded upon program execution and saved when the
program shuts down properly.

## Authors

* Corentin Rey-Le Roux - _[Gitea](https://ytrack.learn.ynov.com/git/rcorenti)_
* Erwann Varlet - _[Gitea](https://ytrack.learn.ynov.com/git/verwann)_
