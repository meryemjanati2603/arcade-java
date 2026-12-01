//Controller.java
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Timer;

public class Controller implements KeyListener, ActionListener {
    private View view;
    private Pong pong;

    public Controller(View view, Pong pong) {
        this.view = view;
        this.pong = pong;

        // le controleur ecoute la vue (clavier) et le timer
        view.addListeners(this);
        Timer t = new Timer(10, this);
        t.start();
    }

    @Override
    public void actionPerformed(ActionEvent arg0) {
        // le modèle suit la taille de la fenêtre
        pong.setFieldSize(view.getFieldWidth(), view.getFieldHeight());
        if (pong.getBall() != null) pong.moveBall();
        view.update();
    }

    @Override
    public void keyPressed(KeyEvent kev) {
        switch (kev.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                pong.moveLeft();
                break;
            case KeyEvent.VK_RIGHT:
                pong.moveRight();
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent arg0) {}

    @Override
    public void keyTyped(KeyEvent arg0) {}
}