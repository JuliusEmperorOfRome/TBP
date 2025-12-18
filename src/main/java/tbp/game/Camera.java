package tbp.game;

import tbp.*;

public class Camera implements Position {
    private static final float FOLLOW_SPEED = 0.05f;
    private float x, y;
    private Position target;

    Camera(Position target) {
        this.target = target;
        this.x = target.x();
        this.y = target.y();
    }

    void update() {
        float dx = target.x() - x;
        float dy = target.y() - y;
        float dstSqr = dx * dx + dy * dy;
        var movex = dx * dstSqr * FOLLOW_SPEED;
        var movey = dy * dstSqr * FOLLOW_SPEED;
        if(movex * movex + movey * movey > dstSqr) {
            movex = dx;
            movey = dy;
        }
        x += movex;
        y += movey;
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }
}
