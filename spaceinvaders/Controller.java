//Controller.java
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Timer;

public class Controller implements KeyListener, ActionListener {
    private View view;
    private SpaceInvaders game;

    public Controller(View view, SpaceInvaders game) {
        this.view = view;
        this.game = game;

        // le controleur ecoute la vue (clavier) et le timer
        view.addListeners(this);
        Timer t = new Timer(10, this);
        t.start();
    }

    // le Timer est conservé : il ne sert plus qu'à synchroniser le modèle avec la taille de la fenêtre
    @Override
    public void actionPerformed(ActionEvent arg0) {
        game.setFieldSize(view.getFieldWidth(), view.getFieldHeight());
    }

    // Q10 : c'est le contrôleur, qui reçoit les touches, qui demande de lancer un missile
    @Override
    public void keyPressed(KeyEvent kev) {
        switch (kev.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                game.moveLeft();
                break;
            case KeyEvent.VK_RIGHT:
                game.moveRight();
                break;
            case KeyEvent.VK_SPACE:
                game.launchPlayerBullet();
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent arg0) {}

    @Override
    public void keyTyped(KeyEvent arg0) {}
}
