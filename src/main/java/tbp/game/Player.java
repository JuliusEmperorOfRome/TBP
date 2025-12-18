package tbp.game;

import tbp.*;
import tbp.game.ControlScript.Variable;

import static tbp.Tileset.*;

public class Player implements Position {
    private static final float G = 0.01f;
    private static final float DRAG = 0.02f;
    private static final float FRICTION = 0.00065f;

    private static final float GROUND_SPEED = 0.0015f;
    private static final float AIR_SPEED = 0.0008f;
    private static final float JUMP_SPEED = 0.25f;

    private static final float RADIUS = 0.49f; // The visible radius is 0.5
    private static final float RADIUS2 = RADIUS * RADIUS;

    private static final float TO_FRAME = -12.f / (float) Math.PI;

    private float x, y;
    private float vx, vy;
    private float cpx, cpy;
    private boolean grounded, leftColl, rightColl;
    private Map map;
    private tbp.layers.Player animator;
    private final Runnable stop;

    Player(Map map, float xi, float yi, Runnable stop) {
        this.map = map;
        cpx = x = xi;
        cpy = y = yi;
        this.stop = stop;
    }

    tbp.layers.Player makeLayer(Tileset tileset) {
        if (animator != null)
            return animator;
        int[] tiles = new int[] {
                Tileset.makeTileID(0, 4),
                Tileset.makeTileID(0, 5),
                Tileset.makeTileID(0, 6),
                Tileset.makeTileID(0, 7),
                Tileset.makeTileID(1, 0),
                Tileset.makeTileID(1, 1),
                Tileset.makeTileID(1, 2),
                Tileset.makeTileID(1, 3),
                Tileset.makeTileID(1, 4),
                Tileset.makeTileID(1, 5),
                Tileset.makeTileID(1, 6),
                Tileset.makeTileID(1, 7),
        };
        return (animator = new tbp.layers.Player(tileset, tiles));
    }

    void goLeft() {
        vx -= grounded ? GROUND_SPEED : AIR_SPEED;
    }

    void goRight() {
        vx += grounded ? GROUND_SPEED : AIR_SPEED;
    }

    void jump() {
        if (grounded) {
            vy = JUMP_SPEED;
        }
    }

    void setCollisions(Variable leftC, Variable rightC, Variable downC) {
        leftC.setValue(leftColl ? 1 : 0);
        rightC.setValue(rightColl ? 1 : 0);
        downC.setValue(grounded ? 1 : 0);
    }

    void respawn() {
        x = cpx;
        y = cpy;
        vx = vy = 0;
        grounded = false;
    }

    void update() {
        if (grounded && vx == 0 && vy == 0)
            return;
        grounded = leftColl = rightColl = false;
        x += vx;
        y += vy;

        int left = (int) Math.floor(x - RADIUS);
        int right = (int) Math.floor(x + RADIUS);
        int top = (int) Math.ceil(y + RADIUS);
        int bottom = (int) Math.ceil(y - RADIUS);

        var lt_solid = map.getTile(left, top) > COLLISION_BOUND;
        var rb_solid = map.getTile(right, bottom) > COLLISION_BOUND;

        int collision_case = (right - left) << 1 | (top - bottom);
        switch (collision_case) {
            case 0b00:
                break;
            case 0b01:
                if (lt_solid) {
                    if (rb_solid) {
                        // x
                        // x
                        x = vx > 0 ? right - RADIUS : right + RADIUS;
                        leftColl = vx > 0;
                        rightColl = vx <= 0;
                        vx = 0;
                    } else {
                        y = bottom - RADIUS;
                    }
                } else if (rb_solid) {
                    y = bottom + RADIUS;
                    grounded = true;
                }
                break;
            case 0b10:
                if (lt_solid) {
                    if (rb_solid) {
                        // xx
                        if (vy >= 0) {
                            y = bottom - RADIUS;
                        } else {
                            y = bottom + RADIUS;
                            grounded = true;
                        }
                    } else {
                        x = right + RADIUS;
                        leftColl = true;
                        if (vx < 0)
                            vx = 0;
                    }
                } else if (rb_solid) {
                    x = right - RADIUS;
                    rightColl = true;
                    if (vx > 0)
                        vx = 0;
                }
                break;
            case 0b11:
                var lb_solid = map.getTile(left, bottom) > COLLISION_BOUND;
                var rt_solid = map.getTile(right, top) > COLLISION_BOUND;
                resolve4Coll(lt_solid, lb_solid, rt_solid, rb_solid, right, bottom);
        }

        int centerx = (int) Math.floor(x);
        int centery = (int) Math.ceil(y);

        int tile = map.getTile(centerx, centery);
        if (tile == CHECKPOINT_TILE) {
            cpx = x;
            cpy = y;
        } else if (tile == FINISH_TILE) {
            this.stop.run();
        } else if (y < -5) {
            respawn();
        }

        animator.setFrame(Math.floorMod(Math.round(x * TO_FRAME), 12));
        if (!grounded) {
            vy -= G;
            vy -= Math.signum(vy) * DRAG * vy * vy;
        } else {
            vy = 0;
        }

        float dx = Math.signum(vx);
        vx -= dx * (DRAG * vx * vx);
        if (grounded)
            if (Math.abs(vx) > FRICTION)
                vx -= dx * FRICTION;
            else
                vx = 0;
    }

    private static int b2i(boolean b) {
        return b ? 1 : 0;
    }

    private void resolve4Coll(boolean lt_solid, boolean lb_solid, boolean rt_solid, boolean rb_solid,
            int right, int bottom) {
        var center_left = right != Math.floor(x);
        var center_top = bottom != Math.ceil(y);
        int collision_case = b2i(lt_solid) + b2i(rt_solid) + b2i(lb_solid) + b2i(rb_solid);
        switch (collision_case) {
            case 1:
                if (center_left == (lt_solid || lb_solid)) {
                    // o. x. .o .x
                    // x. o. .x .o
                    if (center_top) {
                        y = bottom + RADIUS;
                        grounded = true;
                    } else {
                        y = bottom - RADIUS;
                    }
                } else if (center_top == (lt_solid || rt_solid)) {
                    // ox .. xo ..
                    // .. ox .. xo
                    if (center_left) {
                        x = right - RADIUS;
                        rightColl = true;
                    } else {
                        x = right + RADIUS;
                        leftColl = true;
                    }
                    if (vx > 0 == center_left)
                        vx = 0;
                } else {
                    // x. .x .o o.
                    // .o o. x. .x
                    float dx = x - right;
                    float dy = y - bottom;
                    float dstSqr = dx * dx + dy * dy;
                    if (dstSqr < RADIUS2) {
                        float rdist = rsqrt(dstSqr);
                        dx *= rdist * RADIUS;
                        dy *= rdist * RADIUS;
                        x = right + dx;
                        y = bottom + dy;
                    }
                }
                break;
            case 2:
                if (lt_solid == rb_solid) {
                    if (lt_solid) {
                        // x.
                        // .x
                        if (vx + vy > 0) {
                            // Going right and up
                            x = right - RADIUS;
                            y = bottom - RADIUS;
                            rightColl = true;
                        } else {
                            x = right + RADIUS;
                            y = bottom + RADIUS;
                            leftColl = true;
                            grounded = true;
                        }
                    } else {
                        // .x
                        // x.
                        if (vx - vy > 0) {
                            // Right and down
                            x = right - RADIUS;
                            y = bottom + RADIUS;
                            rightColl = true;
                            grounded = true;
                        } else {
                            x = right + RADIUS;
                            y = bottom - RADIUS;
                            leftColl = true;
                        }
                    }
                } else {
                    if (lt_solid) {
                        // x?
                        // ?.
                        if (lb_solid) {
                            // x.
                            // x.
                            x = right + RADIUS;
                            leftColl = true;
                            if (vx < 0)
                                vx = 0;
                        } else {
                            // xx
                            // ..
                            y = bottom - RADIUS;
                        }
                    } else {
                        // .?
                        // ?x
                        if (lb_solid) {
                            // ..
                            // xx
                            y = bottom + RADIUS;
                            grounded = true;
                        } else {
                            // .x
                            // .x
                            x = right - RADIUS;
                            rightColl = true;
                            if (vx > 0)
                                vx = 0;
                        }
                    }
                }
                break;
            case 3:
                if (lt_solid && lb_solid) {
                    x = right + RADIUS;
                    leftColl = true;
                } else {
                    x = right - RADIUS;
                    rightColl = true;
                }
                if (lt_solid && rt_solid) {
                    y = bottom - RADIUS;
                } else {
                    y = bottom + RADIUS;
                    grounded = true;
                }
                vx = 0;
                break;
            case 4:
                throw new RuntimeException("Player had too much speed");
        }
    }

    // See:
    // https://en.wikipedia.org/wiki/Fast_inverse_square_root#Overview_of_the_code
    private static float rsqrt(float x) {
        float xhalf = 0.5f * x;
        int i = Float.floatToIntBits(x);
        i = 0x5f3759df - (i >> 1);
        x = Float.intBitsToFloat(i);
        x *= (1.5f - xhalf * x * x);
        x *= (1.5f - xhalf * x * x);
        return x;
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    void setX(float x) {
        this.x = x;
    }

    void setY(float y) {
        this.y = y;
    }
}
