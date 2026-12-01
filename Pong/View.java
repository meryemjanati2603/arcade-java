//View.java
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class View {
    private Pong pong;
    JFrame frame = new JFrame();
    JPanel panel = new JPanel();
    JLabel ball;
    JLabel paddle;
    JLabel scoreLabel = new JLabel("Score : 0");

    public View(Pong pong) {
        this.pong = pong;
        panel.setLayout(null);

        scoreLabel.setBounds(10, 5, 200, 20);
        panel.add(scoreLabel);

        ball = new JLabel(pong.getBall().getimage());
        ball.setBounds(pong.getBall().getX(), pong.getBall().getY(), 60, 20);
        panel.add(ball);

        paddle = new JLabel(pong.getPaddle().getimage());
        paddle.setBounds(pong.getPaddle().getX(), pong.getPaddle().getY(), 60, 20);
        panel.add(paddle);

        frame.add(panel);
        frame.pack();
        frame.setSize(400, 400);
        frame.setVisible(true);
    }

    // appelee par le controleur : la frame (vue) est ecoutee par le controleur
    public void addListeners(Controller controller) {
        frame.addKeyListener(controller);
    }

    // taille de la zone de jeu (change quand on redimensionne la fenêtre)
    public int getFieldWidth() { return panel.getWidth(); }
    public int getFieldHeight() { return panel.getHeight(); }

    public void update() {
        if (pong.getBall() != null)
            ball.setBounds(pong.getBall().getX(), pong.getBall().getY(), 60, 20);
        else
            panel.remove(ball);
        paddle.setBounds(pong.getPaddle().getX(), pong.getPaddle().getY(), 60, 20);
        scoreLabel.setText("Score : " + pong.getScore());
        frame.getContentPane().repaint();
    }
}