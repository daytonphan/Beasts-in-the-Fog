package core;

import java.util.List;

public class Game {
    Avatar avatar;
    List<Zombie> zombies;

    Game(Avatar a, List<Zombie> z) {
        avatar = a;
        zombies = z;
    }
}
