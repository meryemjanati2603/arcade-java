//SpaceInvaders.java (ancienne classe Pong)
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class SpaceInvaders implements Runnable {
    private View view;                // Q9 : la vue, pour pouvoir l'ajouter comme observateur
    volatile Sprite sprite;           // le joueur (volatile : remplacé quand on rejoue)
    private volatile Enemies enemies; // Q12 : le bloc d'ennemis (idem)

    // Q15 : tous les missiles (joueur et ennemis) dans une même liste.
    // CopyOnWriteArrayList : plusieurs threads (clavier, jeu, missiles) y accèdent en même temps
    private List<Bullet> bullets = new CopyOnWriteArrayList<Bullet>();

    // score : points gagnés pour chaque ennemi détruit
    static final int POINTS_PER_ENEMY = 10;
    private volatile int score = 0;

    // Q16 : probabilité de tir d'un ennemi à chaque lancement (elle augmente quand le bloc approche)
    static final double SHOOT_PROBABILITY = 0.008;

    // dimensions du terrain (mises à jour quand la fenêtre est redimensionnée)
    int width = 400;
    int height = 370;
    static final int SPRITE_MARGIN = 50; // distance entre le bas du terrain et le lutin

    public SpaceInvaders(View view) {
        this.view = view;
        startGame();
    }

    // crée le joueur et le bloc d'ennemis, puis lance les threads : sert au démarrage et pour rejouer
    private void startGame() {
        score = 0;

        // le joueur : un lutin centré en bas de l'écran au démarrage
        sprite = new Sprite("player.png", 0, 0, width);
        sprite.setMaxPositionX(width - sprite.sizeX());
        sprite.setX((width - sprite.sizeX()) / 2);
        sprite.setY(height - SPRITE_MARGIN);

        // la vue observe le lutin, puis on la prévient pour qu'elle l'affiche
        sprite.add(view);
        sprite.notifyObserver();

        // Q13 : un bloc de 3 lignes de 6 ennemis, qui ne doit pas descendre plus bas que le joueur
        enemies = new Enemies(3, 6, 20, 30, width, sprite.getY());
        for (Entity enemy : enemies.getList()) {
            enemy.add(view);
            enemy.notifyObserver();
        }

        // Q14 : le bloc d'ennemis se déplace dans son propre thread
        new Thread(enemies).start();

        // Q17 : le jeu a aussi son thread (tirs ennemis, collisions)
        new Thread(this).start();
    }

    // bouton « Rejouer » : on arrête ce qui reste de la partie précédente et on en démarre une nouvelle
    public void restart() {
        for (Bullet b : bullets) b.kill();
        bullets.clear();
        enemies.kill();
        sprite.kill();
        view.reset();
        startGame();
    }

    public Sprite getSprite() { return sprite; }
    public Enemies getEnemies() { return enemies; }

    public void moveRight() { if (sprite.isalive()) sprite.moveRight(); }
    public void moveLeft() { if (sprite.isalive()) sprite.moveLeft(); }

    // appelée par le contrôleur quand la taille de la fenêtre change
    public void setFieldSize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        if (w == width && h == height) return;
        width = w;
        height = h;
        sprite.setMaxPositionX(width - sprite.sizeX());
        sprite.setX(Math.max(0, Math.min(sprite.getX(), width - sprite.sizeX())));
        sprite.setY(height - SPRITE_MARGIN);
        enemies.setMaxPositionX(width);
        enemies.setMaxPositionY(sprite.getY());
    }

    // Q8 : le joueur tire un missile vers le haut depuis le milieu du canon
    // (plus de tir si la partie est terminée)
    public void launchPlayerBullet() {
        if (!sprite.isalive() || !enemies.isalive()) return;
        launchBullet(sprite.getX() + sprite.sizeX() / 2, sprite.getY(), -1);
    }

    // Q16 : chaque ennemi tire (ou non) au hasard. Plus le bloc est proche du joueur,
    // plus la probabilité de tir est élevée.
    public void launchEnemyBullet() {
        List<Entity> block;
        synchronized (enemies.getList()) {
            block = new ArrayList<Entity>(enemies.getList());
        }
        if (block.isEmpty()) return;

        int bottom = 0;
        for (Entity e : block) bottom = Math.max(bottom, e.getY() + e.sizeY());
        double progress = Math.min(1.0, (double) bottom / Math.max(1, sprite.getY()));
        double probability = SHOOT_PROBABILITY * (1 + 3 * progress);

        for (Entity enemy : block) {
            if (Math.random() < probability) {
                // le tir part du dessous de l'ennemi, vers le bas (vitesse positive)
                launchBullet(enemy.getX() + enemy.sizeX() / 2, enemy.getY() + enemy.sizeY(), 1);
            }
        }
    }

    // crée un missile, lui donne son thread, le range dans la liste et ajoute la vue comme observateur.
    // Vitesse négative : missile du joueur (vers le haut). Vitesse positive : missile ennemi (vers le bas).
    private void launchBullet(final int x, final int y, final int speed) {
        Bullet bullet = new Bullet(speed, speed < 0 ? "shoot1.png" : "shoot2.png", x, y, height);
        bullet.setX(x - bullet.sizeX() / 2); // centre le missile sur x
        bullets.add(bullet);
        bullet.add(view);
        final Thread thread = new Thread(bullet);
        thread.start();
    }

    // Q18 : collisions entre les missiles, les ennemis et le joueur.
    public void collisions() {
        for (Bullet bullet : bullets) {
            // Q20 : un missile hors de l'écran (ou déjà détruit) est détruit et retiré de la liste
            if (!bullet.isalive() || bullet.getY() <= 0 || bullet.getY() >= height) {
                bullet.kill();
                bullets.remove(bullet);
                continue;
            }

            // collision d'un missile ennemi (vitesse positive) avec le joueur
            if (sprite.isalive() && bullet.getSpeed() > 0 && bullet.collides(sprite)) {
                sprite.kill();
                bullet.kill();
                bullets.remove(bullet);
                return;
            }

            // collisions d'un missile du joueur (vitesse négative) avec les ennemis.
            // Le parcours des ennemis est refait pour chaque missile (nouvel itérateur)
            // et protégé, car le thread des ennemis lit aussi cette liste.
            if (bullet.getSpeed() < 0) {
                synchronized (enemies.getList()) {
                    final ListIterator<Entity> itEnemy = enemies.getList().listIterator();
                    while (itEnemy.hasNext()) {
                        Entity enemy = itEnemy.next();
                        if (bullet.collides(enemy)) {
                            enemy.kill();
                            bullet.kill();
                            bullets.remove(bullet);
                            itEnemy.remove();
                            score += POINTS_PER_ENEMY;
                            view.showScore(score);
                            return;
                        }
                    }
                }
            }
        }
    }

    // Q17 et Q19 : thread du jeu. Il lance périodiquement les tirs ennemis
    // et teste les collisions en continu. Il s'arrête quand la partie est finie.
    @Override
    public void run() {
        int tick = 0;
        while (enemies.isalive() && sprite.isalive()) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {}
            tick++;
            if (tick % 50 == 0) launchEnemyBullet(); // toutes les 500 ms
            collisions();                            // toutes les 10 ms
        }

        // fin de partie : message, score final et bouton « Rejouer »
        if (!sprite.isalive()) {
            enemies.kill();
            view.showEndScreen("GAME OVER", score, this::restart);
        } else {
            view.showEndScreen("BRAVO !", score, this::restart);
        }
    }
}
