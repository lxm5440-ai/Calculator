package com.xlm.calculator;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView modeView, historyView, exprView, previewView;
    private LinearLayout sciBox;
    private final StringBuilder expr = new StringBuilder();
    private boolean deg = true, inv = false, justEvaluated = false, sciShown = true;
    private Button radBtn, invBtn;
    private final java.util.List<Button> sciButtons = new java.util.ArrayList<>();

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F4F4F4"));
        root.setPadding(dp(14), dp(10), dp(14), dp(12));

        modeView = text("DEG", 24, "#777777", Gravity.LEFT);
        root.addView(modeView, lp(-1, dp(42)));

        LinearLayout display = new LinearLayout(this);
        display.setOrientation(LinearLayout.VERTICAL);
        display.setGravity(Gravity.BOTTOM | Gravity.RIGHT);
        historyView = text("", 20, "#999999", Gravity.RIGHT);
        exprView = text("0", 56, "#222222", Gravity.RIGHT);
        exprView.setTypeface(Typeface.DEFAULT);
        exprView.setSingleLine(false);
        previewView = text("", 24, "#888888", Gravity.RIGHT);
        display.addView(historyView, lp(-1, -2));
        display.addView(exprView, lp(-1, -2));
        display.addView(previewView, lp(-1, dp(36)));
        LinearLayout.LayoutParams dlp = lp(-1, 0); dlp.weight = 1;
        root.addView(display, dlp);

        View divider = new View(this);
        divider.setBackgroundColor(Color.parseColor("#DDDDDD"));
        root.addView(divider, lp(-1, dp(1)));

        sciBox = new LinearLayout(this);
        sciBox.setOrientation(LinearLayout.VERTICAL);
        sciBox.setBackgroundColor(Color.WHITE);
        String[][] sci = {
            {"√", "π", "^", "!", "⌃"},
            {"RAD", "sin", "cos", "tan", ""},
            {"INV", "e", "ln", "log", "log₂"}
        };
        for (String[] row : sci) {
            LinearLayout r = rowLayout();
            for (String label : row) {
                Button btn = sciButton(label);
                if (label.equals("RAD")) radBtn = btn;
                if (label.equals("INV")) invBtn = btn;
                sciButtons.add(btn);
                r.addView(btn, cell(0, dp(52)));
            }
            sciBox.addView(r, lp(-1, dp(52)));
        }
        root.addView(sciBox, lp(-1, -2));

        String[][] keys = {
            {"AC", "( )", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {"0", ".", "⌫", "="}
        };
        LinearLayout pad = new LinearLayout(this);
        pad.setOrientation(LinearLayout.VERTICAL);
        pad.setBackgroundColor(Color.WHITE);
        for (String[] row : keys) {
            LinearLayout r = rowLayout();
            for (String label : row) r.addView(keyButton(label), cell(0, dp(74)));
            pad.addView(r, lp(-1, dp(74)));
        }
        root.addView(pad, lp(-1, -2));
        setContentView(root);
        refresh();
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    private LinearLayout.LayoutParams cell(int w, int h) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.weight = 1; p.setMargins(dp(5), dp(5), dp(5), dp(5));
        return p;
    }
    private LinearLayout rowLayout() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }
    private TextView text(String s, int sp, String color, int gravity) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(Color.parseColor(color));
        t.setGravity(gravity); t.setPadding(dp(6), dp(2), dp(6), dp(2));
        return t;
    }
    private GradientDrawable pill(String color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor(color));
        g.setCornerRadius(dp(999));
        return g;
    }
    private Button sciButton(String label) {
        Button btn = new Button(this);
        btn.setText(label); btn.setTextSize(20); btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor("#222222"));
        btn.setBackgroundColor(Color.TRANSPARENT);
        btn.setStateListAnimator(null);
        if (!label.isEmpty()) btn.setOnClickListener(v -> onSci(label));
        return btn;
    }
    private Button keyButton(String label) {
        Button btn = new Button(this);
        btn.setText(label); btn.setTextSize(28); btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor("#222222"));
        btn.setStateListAnimator(null);
        String color = "#EFEFEF";
        if (label.equals("AC")) color = "#B9DDBD";
        else if (label.equals("=")) color = "#E3B7C8";
        else if ("( )%÷×-+".contains(label)) color = "#BDD3E8";
        btn.setBackground(pill(color));
        btn.setOnClickListener(v -> onKey(label));
        if (label.equals("⌫")) btn.setOnLongClickListener(v -> { clearAll(); return true; });
        return btn;
    }

    private void clearAll() { expr.setLength(0); historyView.setText(""); justEvaluated = false; refresh(); }

    private void onKey(String label) {
        switch (label) {
            case "AC": clearAll(); return;
            case "⌫":
                if (expr.length() > 0) {
                    // 删除整个函数名，如 sin(
                    String s = expr.toString();
                    String[] fns = {"asin(", "acos(", "atan(", "sin(", "cos(", "tan(", "log2(", "sqrt(", "ln(", "log("};
                    boolean cut = false;
                    for (String f : fns) if (s.endsWith(f)) { expr.setLength(s.length() - f.length()); cut = true; break; }
                    if (!cut) expr.setLength(expr.length() - 1);
                }
                justEvaluated = false; break;
            case "=": equals(); return;
            case "( )": paren(); break;
            default:
                if (justEvaluated && label.matches("[0-9.]")) { expr.setLength(0); historyView.setText(""); }
                justEvaluated = false;
                if (label.matches("[+\\-×÷%]") && expr.length() == 0 && !label.equals("-")) return;
                // 连续运算符替换（负号除外，允许 3×-2）
                if (label.matches("[+×÷]") && expr.length() > 0) {
                    char last = expr.charAt(expr.length() - 1);
                    if ("+×÷-".indexOf(last) >= 0) expr.setLength(expr.length() - 1);
                }
                expr.append(label);
        }
        refresh();
    }

    private void paren() {
        if (justEvaluated) { expr.setLength(0); historyView.setText(""); justEvaluated = false; }
        String s = expr.toString();
        int open = 0, close = 0;
        for (char c : s.toCharArray()) { if (c == '(') open++; else if (c == ')') close++; }
        boolean operandEnd = s.length() > 0 && "0123456789)!%πe".indexOf(s.charAt(s.length() - 1)) >= 0;
        if (open > close && operandEnd) expr.append(')');
        else expr.append('(');
    }

    private void onSci(String label) {
        switch (label) {
            case "⌃":
                sciShown = !sciShown;
                // 只收起后两行，保留第一行展开按钮
                for (int i = 1; i < sciBox.getChildCount(); i++)
                    sciBox.getChildAt(i).setVisibility(sciShown ? View.VISIBLE : View.GONE);
                return;
            case "RAD":
                deg = !deg;
                modeView.setText(deg ? "DEG" : "RAD");
                radBtn.setText(deg ? "RAD" : "DEG");
                refresh(); return;
            case "INV":
                inv = !inv;
                invBtn.setTextColor(Color.parseColor(inv ? "#2F6FED" : "#222222"));
                relabelSci(); return;
        }
        if (justEvaluated && !label.equals("^") && !label.equals("!")) { /* 函数作用于结果时保留 */ }
        justEvaluated = false;
        switch (label) {
            case "√": expr.append(inv ? "^2" : "sqrt("); break;
            case "π": expr.append("π"); break;
            case "^": expr.append("^"); break;
            case "!": expr.append("!"); break;
            case "e": expr.append("e"); break;
            case "sin": case "cos": case "tan":
                expr.append(inv ? "a" + label + "(" : label + "("); break;
            case "ln": expr.append(inv ? "e^(" : "ln("); break;
            case "log": expr.append(inv ? "10^(" : "log("); break;
            case "log₂": expr.append(inv ? "2^(" : "log2("); break;
        }
        refresh();
    }

    private void relabelSci() {
        for (Button b : sciButtons) {
            String t = b.getText().toString();
            if (inv) {
                if (t.equals("sin")) b.setText("sin⁻¹");
                else if (t.equals("cos")) b.setText("cos⁻¹");
                else if (t.equals("tan")) b.setText("tan⁻¹");
                else if (t.equals("ln")) b.setText("eˣ");
                else if (t.equals("log")) b.setText("10ˣ");
                else if (t.equals("log₂")) b.setText("2ˣ");
                else if (t.equals("√")) b.setText("x²");
            } else {
                if (t.equals("sin⁻¹")) b.setText("sin");
                else if (t.equals("cos⁻¹")) b.setText("cos");
                else if (t.equals("tan⁻¹")) b.setText("tan");
                else if (t.equals("eˣ")) b.setText("ln");
                else if (t.equals("10ˣ")) b.setText("log");
                else if (t.equals("2ˣ")) b.setText("log₂");
                else if (t.equals("x²")) b.setText("√");
            }
            // 点击回调按原始 label 绑定，不受改名影响
        }
    }

    private void equals() {
        if (expr.length() == 0) return;
        try {
            double v = eval(expr.toString());
            historyView.setText(expr + " =");
            expr.setLength(0); expr.append(format(v));
            justEvaluated = true;
        } catch (Exception e) {
            previewView.setText("错误");
            return;
        }
        refresh();
    }

    private void refresh() {
        exprView.setText(expr.length() == 0 ? "0" : expr.toString());
        if (justEvaluated || expr.length() == 0) { previewView.setText(""); return; }
        try {
            double v = eval(expr.toString());
            String f = format(v);
            previewView.setText(f.equals(expr.toString()) ? "" : "= " + f);
        } catch (Exception e) { previewView.setText(""); }
    }

    private String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new ArithmeticException("bad");
        if (v == 0) return "0";
        BigDecimal bd = new BigDecimal(v, new MathContext(12)).stripTrailingZeros();
        String s = bd.toPlainString();
        if (s.length() > 16) s = String.format(Locale.US, "%.10g", v);
        return s;
    }

    private double eval(String s) {
        Parser p = new Parser(s.replace("×", "*").replace("÷", "/"), deg);
        double v = p.parseExpr();
        p.skip();
        if (!p.end()) throw new IllegalArgumentException("trailing");
        return v;
    }

    private static class Parser {
        private final String s; private final boolean deg; private int i;
        Parser(String s, boolean deg) { this.s = s; this.deg = deg; }
        boolean end() { return i >= s.length(); }
        void skip() { while (!end() && s.charAt(i) == ' ') i++; }
        private boolean eat(char c) { skip(); if (!end() && s.charAt(i) == c) { i++; return true; } return false; }
        private void expect(char c) { if (!eat(c)) throw new IllegalArgumentException("expect " + c); }

        double parseExpr() {
            double v = parseTerm();
            while (true) {
                if (eat('+')) v += parseTerm();
                else if (eat('-')) v -= parseTerm();
                else return v;
            }
        }
        double parseTerm() {
            double v = parseFactor();
            while (true) {
                if (eat('*')) v *= parseFactor();
                else if (eat('/')) v /= parseFactor();
                else if (implicitNext()) v *= parseFactor();
                else return v;
            }
        }
        private boolean implicitNext() {
            skip();
            if (end()) return false;
            char c = s.charAt(i);
            return c == '(' || c == 'π' || Character.isLetter(c);
        }
        double parseFactor() {
            double base = parseUnary();
            if (eat('^')) return Math.pow(base, parseFactor());
            return base;
        }
        double parseUnary() {
            if (eat('-')) return -parseUnary();
            if (eat('+')) return parseUnary();
            return parsePostfix();
        }
        double parsePostfix() {
            double v = parsePrimary();
            while (true) {
                if (eat('!')) v = factorial(v);
                else if (eat('%')) v = v / 100.0;
                else return v;
            }
        }
        double parsePrimary() {
            skip();
            if (end()) throw new IllegalArgumentException("eof");
            char c = s.charAt(i);
            if (c == '(') { i++; double v = parseExpr(); expect(')'); return v; }
            if (c == 'π') { i++; return Math.PI; }
            if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (!end() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
                return Double.parseDouble(s.substring(start, i));
            }
            if (Character.isLetter(c)) {
                int start = i;
                while (!end() && (Character.isLetter(s.charAt(i)) || Character.isDigit(s.charAt(i)))) i++;
                String name = s.substring(start, i);
                if (name.equals("e")) return Math.E;
                expect('(');
                double arg = parseExpr();
                expect(')');
                return apply(name, arg);
            }
            throw new IllegalArgumentException("bad char " + c);
        }
        private double apply(String name, double a) {
            switch (name) {
                case "sin": return Math.sin(deg ? Math.toRadians(a) : a);
                case "cos": return Math.cos(deg ? Math.toRadians(a) : a);
                case "tan": return Math.tan(deg ? Math.toRadians(a) : a);
                case "asin": return deg ? Math.toDegrees(Math.asin(a)) : Math.asin(a);
                case "acos": return deg ? Math.toDegrees(Math.acos(a)) : Math.acos(a);
                case "atan": return deg ? Math.toDegrees(Math.atan(a)) : Math.atan(a);
                case "ln": return Math.log(a);
                case "log": return Math.log10(a);
                case "log2": return Math.log(a) / Math.log(2);
                case "sqrt": return Math.sqrt(a);
                default: throw new IllegalArgumentException(name);
            }
        }
        private double factorial(double v) {
            if (v < 0 || v != Math.floor(v) || v > 170) throw new ArithmeticException("factorial");
            double r = 1;
            for (int k = 2; k <= (int) v; k++) r *= k;
            return r;
        }
    }
}
