package tbp.game;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Stack;

/**
 * ControlScript
 */
public final class ControlScript {
    static abstract class Statement {
        abstract void execute(Stack<Statement> execStack);
    }

    static abstract class Expression {
        abstract int evaluate();
    }

    static final class Variable extends Expression {
        private int value;

        int evaluate() {
            return value;
        }

        void setValue(int x) {
            value = x;
        }
    }

    private static final class Pause extends Statement {
        void execute(Stack<Statement> execStack) {
            throw new UnsupportedOperationException();
        }
    }

    public static final Statement PAUSE = new Pause();

    static final class Assign extends Statement {
        final private Variable var;
        final private Expression expr;

        Assign(Variable var, Expression expr) {
            this.var = var;
            this.expr = expr;
        }

        void execute(Stack<Statement> execStack) {
            var.setValue(expr.evaluate());
        }
    }

    static final class Block extends Statement {
        final private Statement[] statements;

        public Block(Statement[] statements) {
            this.statements = statements;
        }

        void execute(Stack<Statement> execStack) {
            execStack.ensureCapacity(execStack.size() + statements.length);
            for (int i = statements.length; i-- > 0;) {
                execStack.push(statements[i]);
            }
        }
    }

    static final class While extends Statement {
        final Expression condition;
        final Statement body;

        While(Expression condition, Statement body) {
            this.condition = condition;
            this.body = body;
        }

        void execute(Stack<Statement> execStack) {
            if (condition.evaluate() != 0) {
                execStack.push(this);
                execStack.push(body);
            }
        }
    }

    static final class CondStatement extends Statement {
        final Expression condition;
        final Statement sTrue, sFalse;

        CondStatement(Expression condition, Statement sTrue, Statement sFalse) {
            this.condition = condition;
            this.sTrue = sTrue;
            this.sFalse = sFalse;
        }

        void execute(Stack<Statement> execStack) {
            if (condition.evaluate() != 0) {
                execStack.push(sTrue);
            } else {
                execStack.push(sFalse);
            }
        }
    }

    static final class Neg extends Expression {
        final Expression e;

        Neg(Expression e) {
            this.e = e;
        }

        int evaluate() {
            return -e.evaluate();
        }
    }

    static final class Add extends Expression {
        final Expression a, b;

        Add(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            return a.evaluate() + b.evaluate();
        }
    }

    static final class Sub extends Expression {
        final Expression a, b;

        Sub(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            return a.evaluate() - b.evaluate();
        }
    }

    static final class Lt extends Expression {
        final Expression a, b;

        Lt(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            if (a.evaluate() < b.evaluate()) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    static final class Le extends Expression {
        final Expression a, b;

        Le(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            if (a.evaluate() <= b.evaluate()) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    static final class Gt extends Expression {
        final Expression a, b;

        Gt(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            if (a.evaluate() > b.evaluate()) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    static final class Ge extends Expression {
        final Expression a, b;

        Ge(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            if (a.evaluate() >= b.evaluate()) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    static final class Eq extends Expression {
        final Expression a, b;

        Eq(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            if (a.evaluate() == b.evaluate()) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    static final class Ne extends Expression {
        final Expression a, b;

        Ne(Expression a, Expression b) {
            this.a = a;
            this.b = b;
        }

        int evaluate() {
            if (a.evaluate() != b.evaluate()) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    private final Statement[] script;
    private final Variable left = new Variable(), right = new Variable(), jump = new Variable();
    private final Variable lc = new Variable(), rc = new Variable(), dc = new Variable();
    private final Stack<Statement> execStack = new Stack<>();

    public ControlScript(File script) throws IOException {
        final var comp = new ScriptCompiler(new BufferedReader(new FileReader(script)), left, right, jump, lc, rc, dc);
        this.script = comp.parse();
    }

    public void control(Player player) {
        // (re)start the script if it ends before the game ends
        if (execStack.empty()) {
            for (int i = script.length; i-- > 0;) {
                execStack.push(script[i]);
            }
        }
        player.setCollisions(lc, rc, dc);
        while (!execStack.empty()) {
            final var s = execStack.pop();
            if (s == PAUSE)
                break;
            s.execute(execStack);
        }
        if (left.evaluate() != 0)
            player.goLeft();
        if (right.evaluate() != 0)
            player.goRight();
        if (jump.evaluate() != 0)
            player.jump();
    }
}
