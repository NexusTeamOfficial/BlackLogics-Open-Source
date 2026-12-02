package com.nexusteam.sdk.code;

import java.util.Arrays;

/**
 * Small, dependency-free re-indenter for brace languages (Java, Kotlin).
 *
 * It only fixes indentation and trailing whitespace; it never moves tokens, so it cannot
 * change what the code means. Strings, char literals, line comments, block comments and
 * text blocks ("""...""") are skipped when counting brackets, and text-block contents and
 * non-star comment lines are left exactly as they are.
 *
 * Indent rules (classic bracket stack):
 *   - line inside { }            -> indent of the line that opened it + one level
 *   - line inside ( ) or [ ]     -> indent of the line that opened it + two levels
 *   - line starting with a closer -> same indent as the line that opened it
 *
 * Pure Java 7, no Android classes, so it can be tested on a plain JVM.
 */
public final class SrcCodeFormatter {

    private SrcCodeFormatter() {
    }

    private static final class State {
        int[] indent = new int[64];
        char[] type = new char[64];
        int sp;
        boolean inBlockComment;
        boolean inTextBlock;
        int commentIndent;

        void push(char t, int ind) {
            if (sp == indent.length) {
                indent = Arrays.copyOf(indent, sp * 2);
                type = Arrays.copyOf(type, sp * 2);
            }
            indent[sp] = ind;
            type[sp] = t;
            sp++;
        }
    }

    public static String reindent(String src, int size) {
        if (src == null || src.length() == 0) return "";
        if (size < 1) size = 4;
        String nl = src.indexOf("\r\n") >= 0 ? "\r\n" : "\n";
        String[] lines = src.split("\n", -1);
        StringBuilder out = new StringBuilder(src.length() + 128);
        State st = new State();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
            String trimmed = trim(line);
            String emitted;

            if (st.inTextBlock) {
                emitted = line;
                scan(line, 0, st.commentIndent, st);
            } else if (st.inBlockComment) {
                if (trimmed.startsWith("*")) {
                    emitted = spaces(st.commentIndent + 1) + trimmed;
                } else if (trimmed.length() == 0) {
                    emitted = "";
                } else {
                    emitted = line;
                }
                scan(line, 0, st.commentIndent, st);
            } else if (trimmed.length() == 0) {
                emitted = "";
            } else {
                int ind;
                int from = 0;
                if (isCloser(trimmed.charAt(0))) {
                    ind = st.sp > 0 ? st.indent[st.sp - 1] : 0;
                    while (from < trimmed.length() && isCloser(trimmed.charAt(from))) {
                        if (st.sp > 0) st.sp--;
                        from++;
                    }
                } else if (st.sp == 0) {
                    ind = 0;
                } else {
                    int top = st.sp - 1;
                    ind = st.indent[top] + (st.type[top] == '{' ? size : 2 * size);
                }
                emitted = spaces(ind) + trimRight(trimmed);
                // the line's own text starts at column 'ind' after re-indenting
                scan(trimmed, from, ind, st);
            }

            out.append(emitted);
            if (i < lines.length - 1) out.append(nl);
        }
        return out.toString();
    }

    private static void scan(String s, int from, int ind, State st) {
        int j = from;
        int n = s.length();
        while (j < n) {
            if (st.inBlockComment) {
                if (s.startsWith("*/", j)) {
                    st.inBlockComment = false;
                    j += 2;
                } else {
                    j++;
                }
                continue;
            }
            if (st.inTextBlock) {
                if (s.charAt(j) == '\\') {
                    j += 2;
                } else if (s.startsWith("\"\"\"", j)) {
                    st.inTextBlock = false;
                    j += 3;
                } else {
                    j++;
                }
                continue;
            }
            char c = s.charAt(j);
            if (c == '/' && j + 1 < n && s.charAt(j + 1) == '/') {
                return;
            }
            if (c == '/' && j + 1 < n && s.charAt(j + 1) == '*') {
                st.inBlockComment = true;
                st.commentIndent = ind;
                j += 2;
                continue;
            }
            if (c == '"') {
                if (s.startsWith("\"\"\"", j)) {
                    st.inTextBlock = true;
                    st.commentIndent = ind;
                    j += 3;
                    continue;
                }
                j = skipQuoted(s, j, '"');
                continue;
            }
            if (c == '\'') {
                j = skipQuoted(s, j, '\'');
                continue;
            }
            if (c == '{' || c == '(' || c == '[') {
                st.push(c, ind);
            } else if (c == '}' || c == ')' || c == ']') {
                if (st.sp > 0) st.sp--;
            }
            j++;
        }
    }

    /** Returns the index just after the closing quote (or the end of the line). */
    private static int skipQuoted(String s, int start, char quote) {
        int j = start + 1;
        int n = s.length();
        while (j < n) {
            char c = s.charAt(j);
            if (c == '\\') {
                j += 2;
            } else if (c == quote) {
                return j + 1;
            } else {
                j++;
            }
        }
        return n;
    }

    private static boolean isCloser(char c) {
        return c == '}' || c == ')' || c == ']';
    }

    private static String spaces(int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(' ');
        return sb.toString();
    }

    private static String trim(String s) {
        int a = 0;
        int b = s.length();
        while (a < b && (s.charAt(a) == ' ' || s.charAt(a) == '\t')) a++;
        while (b > a && (s.charAt(b - 1) == ' ' || s.charAt(b - 1) == '\t')) b--;
        return s.substring(a, b);
    }

    private static String trimRight(String s) {
        int b = s.length();
        while (b > 0 && (s.charAt(b - 1) == ' ' || s.charAt(b - 1) == '\t')) b--;
        return s.substring(0, b);
    }
}
