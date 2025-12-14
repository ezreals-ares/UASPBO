package backend;

import java.util.*;

public class GameTest {
    public static void main(String[] args) {
        
        Player hero = new Player("Yusha_Nawaf", 120, 40, 5, new LevelScaledStrategy(2));
        hero.addSkill(new HealSkill(20)); 
        hero.addSkill(new PiercingStrike(1.2));
        hero.addEffect(new Shield(10, 3));
        hero.addEffect(new Regen(8, 4));

        Enemy boss = new BossMonster("Mythical Fire Dragon", 150, 28, 5, new FixedStrategy());
        Enemy goblin = new Monster("Hilichurl", 80, 12, 2, new FixedStrategy());

        
        List<Character> teamA = List.of(hero);
        List<Character> teamB = List.of(boss, goblin);

        Battle battle = new Battle(teamA, teamB);
        battle.run();
    }
}