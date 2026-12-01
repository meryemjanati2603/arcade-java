//Pong.java
public class Pong {
    Entity ball;
    Entity paddle;
    int speedX, speedY;

    // dimensions du terrain (mises à jour quand la fenêtre est redimensionnée)
    int width = 400;
    int height = 370;
    static final int PADDLE_MARGIN = 70; // distance entre le bas du terrain et la raquette

    // nombre de rebonds sur la raquette sans avoir perdu
    int score = 0;

    public Pong() {
        ball = new Entity("ball.png", 0, 0);
        paddle = new Entity("paddle.png", 200, height - PADDLE_MARGIN);
        speedX = 1;
        speedY = 1;
    }

    public Entity getBall() { return ball; }
    public Entity getPaddle() { return paddle; }
    public int getScore() { return score; }

    public void moveRight() {
        paddle.setX(Math.min(paddle.getX() + 10, width - paddle.sizeX()));
    }

    public void moveLeft() {
        paddle.setX(Math.max(paddle.getX() - 10, 0));
    }

    // appelée par le contrôleur quand la taille de la fenêtre change
    public void setFieldSize(int w, int h) {
        if (w <= 0 || h <= 0) return;
        width = w;
        height = h;
        paddle.setY(height - PADDLE_MARGIN);
        paddle.setX(Math.max(0, Math.min(paddle.getX(), width - paddle.sizeX())));
    }

    public void moveBall() {
        if (ball.getX() > width - ball.sizeX()) speedX = -1;
        if (ball.getX() < 0) speedX = 1;
        if (ball.getY() < 0) speedY = 1;

        // on ne compte le rebond que lorsque la balle descend vers la raquette
        if (ball.collides(paddle) && speedY > 0) {
            speedY = -1;
            score++;
        }

        ball.move(speedX, speedY);
        if (ball.getY() > paddle.getY()) restart();
    }

    // Balle perdue : on remet la balle et la raquette au départ, le score repart à 0
    public void restart() {
        ball.setX(0);
        ball.setY(0);
        paddle.setX(Math.max(0, Math.min(200, width - paddle.sizeX())));
        paddle.setY(height - PADDLE_MARGIN);
        speedX = 1;
        speedY = 1;
        score = 0;
    }
}