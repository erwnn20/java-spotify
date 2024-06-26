package com.spotify;

import com.spotify.data.Data;
import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;
import com.spotify.util.Action;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class Main {
    public static void main2(String[] args) {
        Main.loadData();

        Scanner input;
        Action action = new Action();
        Account currentAccount = null;

        while (true) {
            // clear screen

            while (currentAccount == null) {
                action.setList(List.of("Connect", "Create a new account", "End program"));
                System.out.println("Welcome to Spotify !");
                for (int i = 0; i < action.size(); i++)
                    System.out.println("\t" + ((action.get(i).equals("Connect") && Account.getList().isEmpty()) ? "-" : i + 1) + " : " + action.get(i));
                System.out.print("-> ");
                input = new Scanner(System.in);

                int index = -1;
                try {
                    index = input.nextInt() - 1;
                    System.out.println();

                    if (index < 0 || index >= action.size()) throw new InputMismatchException();
                } catch (InputMismatchException _) {
                    System.out.println("please enter a valid index, between 1 and " + action.size());
                    index = -1;
                } finally {
                    switch (index) {
                        case 0 -> {
                            if (Account.getList().isEmpty()) System.out.println("No account to log in to");
                            else currentAccount = Account.connectSelect();
                        }
                        case 1 -> currentAccount = Account.create();
                        case 2 -> {
                            Main.saveData();
                            System.exit(0);
                        }
                    }
                    System.out.println();
                }
            }
            // clear screen

            action.setMessage("Select an action :");
            if (currentAccount.getClass() == Admin.class) {
                action.setList(List.of("Create Element", "Modify Element", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0 -> ((Admin) currentAccount).createElement();
                    case 1 -> ((Admin) currentAccount).modifyElement();
                    case 2 -> currentAccount.modify();
                    case 3 -> currentAccount = null;
                }
            }

            //

            if (currentAccount != null && currentAccount.getClass() == Artist.class) {
                action.setList(List.of("Create Single", "Create Album", "Modify Album", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0 -> ((Artist) currentAccount).createSingle();
                    case 1 -> ((Artist) currentAccount).createAlbum();
                    case 2 -> ((Artist) currentAccount).modifyAlbum();
                    case 3 -> currentAccount.modify();
                    case 4 -> currentAccount = null;
                }
            }

            //

            if (currentAccount != null && currentAccount.getClass() == User.class) {
                action.setList(List.of("Listen song", "Create a Playlist", "Modify a Playlist", "Modify profile", "Log out"));
                // add search music
                int index = action.select();
                switch (index) {
                    case 0 -> ((User) currentAccount).listen();
                    case 1 -> ((User) currentAccount).createPlaylist();
                    case 2 -> ((User) currentAccount).modifyPlaylist();
                    case 3 -> currentAccount.modify();
                    case 4 -> currentAccount = null;
                }
            }

        }

    }

    public static void main(String[] args) throws IOException {
        //createData();

        //User.save();
        //Admin.save();
        //Artist.save();
        //Playlist.save();
        //Album.save();
        //Music.save();
        loadData();
    }

    private static void loadData() {
        User.load();
        Admin.load();
        Artist.load();
        Music.load();
        Album.load();
        Playlist.load();
    }

    private static void saveData() {
        User.save();
        Admin.save();
        Artist.save();
        Playlist.save();
        Album.save();
        Music.save();
    }

    private static void createData() {
        Admin Corentin = new Admin("Corentin", "corentin.reyleroux@ynov.com", "admin.corentin");
        Admin Erwann = new Admin("Erwann", "erwann.varlet@ynov.com", "admin.erwann");
        Admin Daniel = new Admin("Daniel", "danielCreatorofspotify@ynov.com", "admin.daniel");

        User Aymeric = new User("Aymeric", "aymeric.moncla@ynov.com", "mdp1234");
        User Alexandre = new User("Alexandre", "alexandre.echazerreta@ynov.com", "Warhammer");
        User Melvin = new User("Melvin", "melvin.favaro", "mdp1234");
        User Hildrich = new User("Hildrich", "hildrich.salmon@ynov.com", "1234567890");
        User Mathieu = new User("Mathieu", "mathieu.bouffil@ynov.com", "execute29");
        User Kyrian = new User("Kyrian", "kyrian.delaplace@ynov.com", "mercipourl'infra");
        User Flash = new User("Flash", "flash.McQueen@ynov.com", "JeSuisRapide");
        User Sarah = new User("Sarah", "sarah.cameron@gmail.com", "S5debutjuillet");
        User Lionel = new User("Lionel", "lionelandres.messi@world.com", "roadtousa");
        User Peter = new User("Peter", "peter.parker@hotmail.com", "spiderman");
        User Margot = new User("Margot", "robbiemargot@gmail.com", "joker");
        User Spotify = new User("Spotify", "spotify.gmail.com", "azerty");


        Artist Tate = new Artist("Tate McRae", "tatemcrae.assistante@gmail.com", "tatemcraenewartist0", null, "Tate McRae est une chanteuse, compositrice et danseuse canadienne, née en 2003. Elle est devenue célèbre grâce à \"So You Think You Can Dance\" et son single à succès \"You Broke Me First\".");
        Artist Gambi = new Artist("Gambi", "gambi@gmail.fr", "2018", null, "Gambi est un rappeur français, né en 1998. Il est connu pour ses morceaux entraînants comme \"Hé oh\" et \"Popopop\". Gambi a rapidement gagné en popularité grâce à ses clips énergiques et son style unique.");
        Artist Billie = new Artist("Billie Eillish", "billieeillish@gmail.com", "newepdispo", null, "Billie Eilish est une chanteuse et compositrice américaine, née en 2001. Elle est connue pour ses succès comme \"Bad Guy\" et \"Ocean Eyes\". Billie est célèbre pour son style unique et son approche innovante de la musique pop.");
        Artist Plk = new Artist("PLK", "plk.torunee@gmail.fr", "Ilpleutaparis", null, "Billie Eilish est une chanteuse et compositrice américaine, née en 2001. Elle est connue pour ses succès comme \"Bad Guy\" et \"Ocean Eyes\". Billie est célèbre pour son style unique et son approche innovante de la musique pop.");
        Artist Michael = new Artist("Micheal Jackson", "jacksonmichael@hotmail.com", "Beat it", null, "Michael Jackson, né en 1958 et décédé en 2009, était un chanteur, compositeur et danseur américain. Surnommé le \"Roi de la Pop\", il est célèbre pour des hits comme \"Thriller\", \"Billie Jean\" et \"Beat It\". Michael Jackson est reconnu pour ses performances scéniques impressionnantes et ses contributions révolutionnaires à la musique et à la danse.");
        Artist Weeknd = new Artist("The Weeknd", "theWeeknd@gmail.com", "best12", null, "Michael Jackson, né en 1958 et décédé en 2009, était un chanteur, compositeur et danseur américain. Surnommé le \"Roi de la Pop\", il est célèbre pour des hits comme \"Thriller\", \"Billie Jean\" et \"Beat It\". Michael Jackson est reconnu pour ses performances scéniques impressionnantes et ses contributions révolutionnaires à la musique et à la danse.");
        Artist Bunny = new Artist("Bad Bunny", "espana@gmail.com", "lapin", null, "Bad Bunny, de son vrai nom Benito Antonio Martínez Ocasio, est un chanteur, rappeur et compositeur portoricain né en 1994. Il est célèbre pour ses hits comme \"Mía\", \"I Like It\" et \"Dakiti\". Connu pour son style unique et son influence sur la musique latine et reggaeton, Bad Bunny a acquis une renommée mondiale et de nombreux prix.");
        Artist Eminem = new Artist("Eminem", "newbegin", "houdini", null, "Eminem, de son vrai nom Marshall Bruce Mathers III, est un rappeur, producteur et acteur américain né en 1972. Connu pour ses paroles percutantes et son flow exceptionnel, il est célèbre pour des albums comme \"The Slim Shady LP\", \"The Marshall Mathers LP\" et \"Recovery\". Eminem est considéré comme l'un des plus grands rappeurs de tous les temps et a remporté de nombreux Grammy Awards.");
        Artist Patrick = new Artist("Patrick Sébastien", "patrick.sebastien@hotmail.fr", "mdp1234", null, "Patrick Sébastien, né Patrick Boutot en 1953, est un animateur de télévision, chanteur, imitateur et écrivain français. Il est célèbre pour avoir animé des émissions populaires comme \"Le Plus Grand Cabaret du Monde\" et \"Les Années Bonheur\". En tant que chanteur, il est connu pour des chansons festives comme \"Les Sardines\".");
        Artist Snake = new Artist("Dj Snake", "dj.snake@gmail.com", "pardon my french", null, "DJ Snake, de son vrai nom William Sami Étienne Grigahcine, est un DJ et producteur français né en 1986. Il est célèbre pour ses succès internationaux tels que \"Turn Down for What\", \"Lean On\" avec Major Lazer et \"Taki Taki\" avec Selena Gomez, Ozuna et Cardi B. DJ Snake est reconnu pour son style de musique électronique influencé par le hip-hop, le trap et la musique pop.");

        Artist SDM = new Artist("SDM", "sdm.gmail.com", "SDMSDM", null, "SDM est un rappeur français de Clamart, signé sous le label 92i de Booba. Il s'est fait connaître avec des morceaux comme \"La Zone\" et \"Jack Fuego\". Son premier album, \"Ocho\" (2021), a reçu un bon accueil, consolidant sa place dans le rap français.");
        Artist OBOY = new Artist("OBOY", "oboy.oboy@hotmail.fr", "yobo", null, "Oboy est un rappeur français d'origine malgache, connu pour son style mélodieux et ses paroles introspectives. Il s'est fait remarquer avec des titres comme \"Cobra\" et \"TDB\". Son premier album, \"Omega\" (2019), a solidifié sa place dans le rap français.");
        Artist SCH = new Artist("SCH", "sch.gmail.fr", "NAN", null, "SCH est un rappeur français de Marseille, connu pour son style sombre et ses paroles incisives. Il a gagné en popularité avec des albums comme \"A7\" et \"Deo Favente\". Son album \"JVLIVS\" a été un grand succès, confirmant sa place parmi les grands noms du rap français.");
        Artist Niska = new Artist("Niska", "niska.rap@gmail.com", "on sait jamais", null, "Niska est un rappeur français d'origine congolaise, célèbre pour ses flows énergiques et ses hits comme \"Réseaux\" et \"Matuidi Charo\". Il s'est imposé sur la scène du rap français avec des albums à succès tels que \"Commando\" et \"Mr Sal\".");
        Artist HeussLEnfoire = new Artist("Heuss L'Enfoiré", "heuss.gmail.com", "enfoiré", null, "Heuss l'Enfoiré est un rappeur français originaire de Villeneuve-la-Garenne. Connu pour son style décalé et ses paroles humoristiques, il s'est fait remarquer avec des titres comme \"Khapta\" et \"Les Méchants\". Son album \"En esprit\" a rencontré un grand succès, le plaçant parmi les figures populaires du rap français.");
        Artist RimK = new Artist("Rim'K", "rimrim@gmail.com", "riri", null, "Rim'K est un rappeur français, membre du groupe légendaire 113. Originaire de Vitry-sur-Seine, il est connu pour ses textes authentiques et engagés. Il a sorti plusieurs albums solo à succès, comme \"Mutant\" et \"Fantôme\". Rim'K est une figure respectée du rap français, avec une carrière influente qui s'étend sur plusieurs décennies.");
        Artist Hamza = new Artist("Hamza", "hamza@gmail.com", "hamzaaa1", null, "Hamza est un rappeur belge d'origine marocaine, connu pour son style trap mélodique et son utilisation autotune. Il s'est fait connaître avec des projets comme \"H-24\" et \"1994\". Son album \"Paradise\" a consolidé sa place sur la scène rap francophone.");


        Music cutMyHair = new Music("cut my hair", List.of(Tate), null, Music.Genre.POP, 155, LocalDate.of(2023, 12, 8));
        Music greedy = new Music("greedy", List.of(Tate), null, Music.Genre.POP, 129, LocalDate.of(2023, 12, 8));
        Music runForTheHills = new Music("run for the hills", List.of(Tate), null, Music.Genre.POP, 143, LocalDate.of(2023, 12, 8));
        Music hurtMyFeelings = new Music("hurt my feelings", List.of(Tate), null, Music.Genre.POP, 122, LocalDate.of(2023, 12, 8));
        Music grave = new Music("grave", List.of(Tate), null, Music.Genre.POP, 193, LocalDate.of(2023, 12, 8));
        Music stayDone = new Music("stay done", List.of(Tate), null, Music.Genre.POP, 171, LocalDate.of(2023, 12, 8));
        Music exes = new Music("exes", List.of(Tate), null, Music.Genre.POP, 159, LocalDate.of(2023, 12, 8));
        Music wereNotAlike = new Music("we're not alike", List.of(Tate), null, Music.Genre.POP, 180, LocalDate.of(2023, 12, 8));
        Music calgary = new Music("calgary", List.of(Tate), null, Music.Genre.POP, 140, LocalDate.of(2023, 12, 8));
        Music messier= new Music("messier", List.of(Tate), null, Music.Genre.POP, 237, LocalDate.of(2023, 12, 8));
        Music thinkLater = new Music("think later", List.of(Tate), null, Music.Genre.POP, 133, LocalDate.of(2023,12,8));
        Music guiltyConscience = new Music("guilty conscience", List.of(Tate), null, Music.Genre.POP, 152, LocalDate.of(2023, 12, 8));
        Music wantThatToo = new Music("want that too", List.of(Tate), null, Music.Genre.POP, 190, LocalDate.of(2023, 12, 8));
        Music plasticPalmTrees = new Music("plastic that too", List.of(Tate), null, Music.Genre.POP, 172, LocalDate.of(2023, 12, 8));

        Album ThinkLater = new Album("Think Later", Tate, null, List.of(cutMyHair, greedy, runForTheHills, hurtMyFeelings, grave, stayDone, exes, wereNotAlike, calgary, messier, thinkLater, guiltyConscience, wantThatToo, plasticPalmTrees), LocalDate.of(2023, 12, 8));

        Music vivre = new Music("VIVRE", List.of(Gambi), null, Music.Genre.RAP, 200, LocalDate.of(2020, 7, 10));
        Music macintosh = new Music("MACINTOSH", List.of(Gambi), null, Music.Genre.RAP, 145, LocalDate.of(2020, 7, 10));
        Music popopop = new Music("POPOPOP", List.of(Gambi), null, Music.Genre.RAP, 155, LocalDate.of(2020, 7, 10));
        Music puffPuffPuff = new Music("PUFF PUFF PUFF", List.of(Gambi), null, Music.Genre.RAP, 163, LocalDate.of(2020, 7, 10));
        Music festival = new Music("FESTIVAL", List.of(Gambi), null, Music.Genre.RAP, 169, LocalDate.of(2020, 7, 10));
        Music bienvenue = new Music("BIENVENUE", List.of(Gambi), null, Music.Genre.RAP, 179, LocalDate.of(2020, 7, 10));
        Music heOh = new Music("HE OH", List.of(Gambi), null, Music.Genre.RAP, 172, LocalDate.of(2020, 7, 10));
        Music ouh = new Music("OUH", List.of(Gambi), null, Music.Genre.RAP, 134, LocalDate.of(2020, 7, 10));
        Music jDeviensFou = new Music("J'DEVIENS FOU", List.of(Gambi), null, Music.Genre.RAP, 169, LocalDate.of(2020, 7, 10));
        Music laVieEstBelle = new Music("LA VIE EST BELLE", List.of(Gambi), null, Music.Genre.RAP, 162,LocalDate.of(2020, 7, 10));
        Music loinDIci = new Music("LOIN D'ICI", List.of(Gambi), null, Music.Genre.RAP, 143, LocalDate.of(2020, 7, 10));
        Music parisLaNuit = new Music("PARIS LA NUIT", List.of(Gambi), null, Music.Genre.RAP, 183, LocalDate.of(2020, 7, 10));
        Music onSTaille = new Music("ON S'TAILLE", List.of(Gambi), null, Music.Genre.RAP, 131, LocalDate.of(2020, 7, 10));
        Music coteDAzur = new Music("COTE D'AZUR", List.of(Gambi), null, Music.Genre.RAP, 201, LocalDate.of(2020, 7, 10));
        Music merciLahess = new Music("MERCI LA HESS", List.of(Gambi), null, Music.Genre.RAP, 232, LocalDate.of(2020, 7, 10));

        Album laVieEstBelleAlbum = new Album("LA VIE EST BELLE", Gambi, null, List.of(vivre, macintosh, popopop, puffPuffPuff, festival, bienvenue, heOh, ouh, jDeviensFou, laVieEstBelle, loinDIci, parisLaNuit, onSTaille, coteDAzur, merciLahess), LocalDate.of(2020, 7, 10));

        Music skinny = new Music("SKNNY", List.of(Billie), null, Music.Genre.POP, 219, LocalDate.of(2024, 5, 17));
        Music lunch = new Music("LUNCH", List.of(Billie), null, Music.Genre.POP, 179, LocalDate.of(2024, 5, 17));
        Music chihiro = new Music("CHIHIRO", List.of(Billie), null, Music.Genre.POP, 303, LocalDate.of(2024, 5, 17));
        Music birdsOfFeather = new Music("BIRDS OF FEATHER", List.of(Billie), null, Music.Genre.POP, 210, LocalDate.of(2024, 5, 17));
        Music wildflower = new Music("WILDFLOWER", List.of(Billie), null, Music.Genre.POP, 261, LocalDate.of(2024, 5, 17));
        Music theGreatest = new Music("THE GREATEST", List.of(Billie), null, Music.Genre.POP, 293, LocalDate.of(2024, 5, 17));
        Music lAmourDeMaVie = new Music("L'AMOUR DE MA VIE", List.of(Billie), null, Music.Genre.POP, 533, LocalDate.of(2024, 5, 17));
        Music theDinner = new Music("THE DINNER", List.of(Billie), null, Music.Genre.POP, 183, LocalDate.of(2024, 5, 17));
        Music bittersuite = new Music("BITTERSUITE", List.of(Billie), null, Music.Genre.POP, 298, LocalDate.of(2024, 5, 17));
        Music blue = new Music("BLUE", List.of(Billie), null, Music.Genre.POP, 343, LocalDate.of(2024, 5, 17));

        Album hitMeHardAndSoft = new Album("HIT ME HARD AND SOFT", Billie, null, List.of(skinny, lunch, chihiro, birdsOfFeather, wildflower, theGreatest, lAmourDeMaVie, theDinner,bittersuite, blue), LocalDate.of(2024, 5, 17));

        Music boost = new Music("Boost", List.of(Plk), null, Music.Genre.RAP, 239, LocalDate.of(2021, 11, 12));
        Music rAF= new Music("R.A.F", List.of(Plk), null, Music.Genre.RAP, 195, LocalDate.of(2021, 11, 12));
        Music enVille = new Music("En Ville", List.of(Plk, SDM), null , Music.Genre.RAP, 213, LocalDate.of(2021, 11, 12));
        Music siCaMarchePlus = new Music("SI ca marche plus", List.of(Plk), null, Music.Genre.RAP, 169, LocalDate.of(2021, 11, 12));
        Music attentat = new Music("Attentat", List.of(Plk, OBOY), null, Music.Genre.RAP, 194, LocalDate.of(2021, 11, 12));
        Music hubertEtSaid = new Music("Hubert et Said", List.of(Plk), null, Music.Genre.RAP, 196, LocalDate.of(2021, 11, 12));
        Music perdu = new Music("Perdu", List.of(Plk), null, Music.Genre.RAP, 103, LocalDate.of(2021, 11, 12));
        Music amerique =  new Music("Amerique", List.of(Plk), null, Music.Genre.RAP, 162, LocalDate.of(2021, 11, 12));
        Music incontrolables = new Music("Incontrolables", List.of(Plk, SCH), null, Music.Genre.RAP, 202, LocalDate.of(2021, 11, 12));
        Music aLaBase = new Music("A La Base", List.of(Plk), null, Music.Genre.RAP, 266, LocalDate.of(2021, 11, 12));
        Music dixMillions = new Music(" 10 Millions", List.of(Plk), null, Music.Genre.RAP, 174, LocalDate.of(2021, 11, 12));
        Music benef = new Music("Benef", List.of(Plk), null, Music.Genre.RAP, 190, LocalDate.of(2021, 11, 12));
        Music onSaitJamais= new Music("On sait jamais", List.of(Plk, Niska), null, Music.Genre.RAP, 194, LocalDate.of(2021, 11, 12));
        Music lesComptes = new Music("Les comptes", List.of(Plk), null, Music.Genre.RAP, 172, LocalDate.of(2021, 11, 12));
        Music billetDVinght = new Music("Billet d'20", List.of(Plk), null, Music.Genre.RAP, 202, LocalDate.of(2021, 11, 12));
        Music degaineDeBandit = new Music("Degaine de bandit", List.of(Plk), null, Music.Genre.RAP, 170, LocalDate.of(2021, 11, 12));
        Music dansLesClips = new Music("Dans les clips", List.of(Plk), null, Music.Genre.RAP, 188, LocalDate.of(2021, 11, 12));
        Music cEstMort = new Music("C'est mort", List.of(Plk), null, Music.Genre.RAP,198, LocalDate.of(2021, 11, 12));
        Music pourtant = new Music("Pourtant", List.of(Plk), null, Music.Genre.RAP, 191, LocalDate.of(2021, 11, 12));
        Music mamie = new Music("Mamie", List.of(Plk), null, Music.Genre.RAP, 206, LocalDate.of(2021, 11, 12));
        Music alleluia = new Music("Alleluia", List.of(Plk), null, Music.Genre.RAP, 209, LocalDate.of(2021, 11, 12));
        Music chandonEtMoet = new Music("Chandon et Moet", List.of(Plk, HeussLEnfoire), null, Music.Genre.RAP, 236, LocalDate.of(2021, 11, 12));
        Music calme = new Music("Calme", List.of(Plk), null, Music.Genre.RAP, 204, LocalDate.of(2021, 11, 12));
        Music laVieCEstMarrant = new Music("La vie c'est marrant", List.of(Plk), null, Music.Genre.RAP, 135, LocalDate.of(2021, 11, 12));
        Music troisEnUn = new Music("3 en 1", List.of(Plk), null, Music.Genre.RAP, 204, LocalDate.of(2021, 11, 12));
        Music toutesGeneration = new Music("Toutes générations", List.of(Plk, RimK), null, Music.Genre.RAP, 179, LocalDate.of(2021, 11, 12));
        Music auFondDMaTete = new Music("Au fond d'ma tête", List.of(Plk), null, Music.Genre.RAP, 164, LocalDate.of(2021, 11, 12));
        Music pilote = new Music("Pilote", List.of(Plk, Hamza), null, Music.Genre.RAP, 187,LocalDate.of(2021, 11, 12));
        Music terrible = new Music("Terrible", List.of(Plk), null, Music.Genre.RAP, 161, LocalDate.of(2021, 11, 12));

        Album EnnaBoost = new Album("Enna Boost", Plk, null, List.of(boost, rAF, enVille, siCaMarchePlus, attentat, hubertEtSaid, perdu, amerique, incontrolables, aLaBase, dixMillions,benef, onSaitJamais, lesComptes, billetDVinght, degaineDeBandit, dansLesClips, cEstMort, pourtant, mamie, alleluia, chandonEtMoet, calme, laVieCEstMarrant, troisEnUn, toutesGeneration, auFondDMaTete, pilote, terrible), LocalDate.of(2021, 11, 12));

        Music butterflyEffect = new Music("Butterfly Effect", List.of(Snake), null, Music.Genre.TRAP, 204, LocalDate.of(2019, 7, 25));
        Music beatIt = new Music("Beat It", List.of(Michael), null, Music.Genre.ROCK, 204, LocalDate.of(1982, 11, 30));
        Music heartless = new Music("Heartless", List.of(Weeknd), null, Music.Genre.POP, 198, LocalDate.of(2020, 3, 20));
        Music titiMePregonto = new Music("Titi Me Pregonto", List.of(Bunny), null, Music.Genre.RAP, 243, LocalDate.of(2022, 5, 6));
        Music houdini = new Music("Houdini", List.of(Eminem), null, Music.Genre.RAP, 247, LocalDate.of(2024, 5, 31));
        Music tournerLesServiettes = new Music("Tourner les serviettes", List.of(Patrick), null, Music.Genre.POP, 233, LocalDate.of(2001, 1, 1));



        Playlist DiscoveryOfTheWeek = new Playlist("Discovery of the week", Spotify, null, List.of(greedy, beatIt, heartless, popopop, butterflyEffect, titiMePregonto, chihiro, blue, houdini, tournerLesServiettes));
        //faire tendancep


        Main.saveData();






    }

}
