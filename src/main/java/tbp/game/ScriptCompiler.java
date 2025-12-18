package tbp.game;

import java.io.IOException;
import java.io.Reader;
import java.io.StreamTokenizer;
import java.util.ArrayList;
import java.util.HashMap;

import tbp.game.ControlScript.*;

/**
 * ScriptCompiler
 */
public class ScriptCompiler {
    final StreamTokenizer tokens;
    final Variable lc, rc, dc, li, ri, ji;
    final ArrayList<Statement> statements = new ArrayList<>();
    final HashMap<Integer, Variable> constants = new HashMap<>();
    final HashMap<String, Variable> vars = new HashMap<>();

    private static final class TestStreamTokenizer extends StreamTokenizer {
        TestStreamTokenizer(Reader r) {
            super(r);
        }

        public int nextToken() throws IOException {
            int ret = super.nextToken();
            System.err.println("Got token: " + super.toString());
            return ret;
        }

        public void pushBack() {
            System.err.println("Ungot token");
            super.pushBack();
        }
    }

    ScriptCompiler(Reader reader, Variable left, Variable right, Variable jump, Variable leftCollision,
            Variable rightCollision, Variable downCollision) {
        this.tokens = System.getProperty("debug") == null
                ? new StreamTokenizer(reader)
                : new TestStreamTokenizer(reader);
        this.lc = leftCollision;
        this.rc = rightCollision;
        this.dc = downCollision;
        this.li = left;
        this.ri = right;
        this.ji = jump;

        this.tokens.resetSyntax();
        this.tokens.slashStarComments(true);
        this.tokens.slashSlashComments(true);
        this.tokens.eolIsSignificant(false);
        this.tokens.wordChars('a', 'z');
        this.tokens.wordChars('A', 'Z');
        this.tokens.wordChars('_', '_');
        this.tokens.wordChars('0', '9');
        this.tokens.whitespaceChars(0, ' ');
    }

    private static boolean isAlpha(char c) {
        return ('a' <= c && c <= 'z') || ('A' <= c && c <= 'Z');
    }

    private void check(boolean b) {
        if (!b)
            throw new RuntimeException("Bad code: " + this.tokens.toString());
    }

    private void checkParens() throws IOException {
        this.tokens.nextToken();
        check(this.tokens.ttype == '(');
        this.tokens.nextToken();
        check(this.tokens.ttype == ')');
    }

    Statement parseStatement() throws IOException {
        this.tokens.nextToken();
        switch (this.tokens.ttype) {
            case '{':
                return parseBlock();
            default:
                check(this.tokens.ttype == StreamTokenizer.TT_WORD);
                switch (this.tokens.sval) {
                    case "while":
                        return parseWhile();
                    case "if":
                        return parseIf();
                    case "resolveFrame":
                        checkParens();
                        this.tokens.nextToken();
                        check(this.tokens.ttype == ';');
                        return ControlScript.PAUSE;
                    case "left": {
                        final var cond = parseArgument();
                        this.tokens.nextToken();
                        check(this.tokens.ttype == ';');
                        return new Assign(li, cond);
                    }
                    case "right": {
                        final var cond = parseArgument();
                        this.tokens.nextToken();
                        check(this.tokens.ttype == ';');
                        return new Assign(ri, cond);
                    }
                    case "jump": {
                        final var cond = parseArgument();
                        this.tokens.nextToken();
                        check(this.tokens.ttype == ';');
                        return new Assign(ji, cond);
                    }
                    default:
                        this.tokens.pushBack();
                        return parseAssign();
                }
        }
    }

    Statement parseAssign() throws IOException {
        this.tokens.nextToken();
        check(this.tokens.ttype == StreamTokenizer.TT_WORD && this.tokens.sval.length() != 0
                && isAlpha(this.tokens.sval.charAt(0)));
        final var name = this.tokens.sval;
        this.tokens.nextToken();
        check(this.tokens.ttype == '=');
        final var expr = parseExpression(';');
        final var v = this.vars.computeIfAbsent(name, n -> new Variable());
        return new Assign(v, expr);
    }

    Statement parseBlock() throws IOException {
        ArrayList<Statement> statements = new ArrayList<>();
        for (;;) {
            this.tokens.nextToken();
            if (this.tokens.ttype == '}') {
                return new Block(statements.toArray(Statement[]::new));
            }
            this.tokens.pushBack();
            statements.add(parseStatement());
        }
    }

    Statement parseIf() throws IOException {
        final var cond = parseArgument();
        final var sTrue = parseStatement();
        check(this.tokens.nextToken() == StreamTokenizer.TT_WORD && this.tokens.sval.equals("else"));
        final var sFalse = parseStatement();
        return new CondStatement(cond, sTrue, sFalse);
    }

    Statement parseWhile() throws IOException {
        final var cond = parseArgument();
        final var body = parseStatement();
        return new While(cond, body);
    }

    Statement[] parse() throws IOException {
        while (this.tokens.nextToken() != StreamTokenizer.TT_EOF) {
            this.tokens.pushBack();
            statements.add(parseStatement());
        }
        return statements.toArray(Statement[]::new);
    }

    Expression parseTerm() throws IOException {
        this.tokens.nextToken();
        switch (this.tokens.ttype) {
            case '-':
                return new Neg(parseTerm());
            case '(':
                return parseExpression(')');
            default:
                check(this.tokens.ttype == StreamTokenizer.TT_WORD);
                check(this.tokens.sval.length() != 0);
                if (this.tokens.sval.equals("leftCollision")) {
                    checkParens();
                    return lc;
                } else if (this.tokens.sval.equals("rightCollision")) {
                    checkParens();
                    return rc;
                } else if (this.tokens.sval.equals("downCollision")) {
                    checkParens();
                    return dc;
                } else if (isAlpha(this.tokens.sval.charAt(0))) {
                    final var variable = vars.get(this.tokens.sval);
                    check(variable != null);
                    return variable;
                } else {
                    final var val = Integer.parseInt(this.tokens.sval);
                    return constants.computeIfAbsent(val, v -> {
                        final var variable = new Variable();
                        variable.setValue(v);
                        return variable;
                    });
                }
        }
    }

    Expression parseExpression(char term) throws IOException {
        var expr = parseTerm();
        this.tokens.nextToken();
        switch (this.tokens.ttype) {
            case '+':
                return new Add(expr, parseExpression(term));
            case '-':
                return new Sub(expr, parseExpression(term));
            case '<':
                this.tokens.nextToken();
                if (this.tokens.ttype == '=') {
                    return new Le(expr, parseExpression(term));
                } else {
                    this.tokens.pushBack();
                    return new Lt(expr, parseExpression(term));
                }
            case '>':
                this.tokens.nextToken();
                if (this.tokens.ttype == '=') {
                    return new Ge(expr, parseExpression(term));
                } else {
                    this.tokens.pushBack();
                    return new Gt(expr, parseExpression(term));
                }
            default:
                check(this.tokens.ttype == term);
                return expr;
        }
    }

    Expression parseArgument() throws IOException {
        this.tokens.nextToken();
        check(this.tokens.ttype == '(');
        return parseExpression(')');
    }
}
