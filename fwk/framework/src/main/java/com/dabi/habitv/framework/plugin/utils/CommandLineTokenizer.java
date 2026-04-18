package com.dabi.habitv.framework.plugin.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Minimal shell-like tokenizer used by {@link CmdExecutor} to avoid
 * {@code Runtime.getRuntime().exec(String)} and its shell-style parsing.
 *
 * <p>Tokens are separated by whitespace. Double and single quoted substrings
 * are preserved as a single token (quotes stripped). A backslash inside a
 * double-quoted string escapes the next character.</p>
 *
 * <p>This is intentionally simple: habiTv command lines come from
 * {@code configuration.xml} plus a controlled set of placeholders; users who
 * need more complex quoting should switch to the future {@code List<String>}
 * API on {@code CmdExecutor}.</p>
 */
public final class CommandLineTokenizer {

    private CommandLineTokenizer() {}

    public static List<String> tokenize(final String cmd) {
        if (cmd == null) {
            return Collections.emptyList();
        }
        final List<String> out = new ArrayList<>();
        final StringBuilder current = new StringBuilder();
        boolean inDouble = false;
        boolean inSingle = false;
        boolean tokenStarted = false;
        for (int i = 0; i < cmd.length(); i++) {
            final char c = cmd.charAt(i);
            if (inDouble) {
                if (c == '\\' && i + 1 < cmd.length()) {
                    current.append(cmd.charAt(++i));
                    tokenStarted = true;
                } else if (c == '"') {
                    inDouble = false;
                } else {
                    current.append(c);
                    tokenStarted = true;
                }
            } else if (inSingle) {
                if (c == '\'') {
                    inSingle = false;
                } else {
                    current.append(c);
                    tokenStarted = true;
                }
            } else {
                if (c == '"') {
                    inDouble = true;
                    tokenStarted = true;
                } else if (c == '\'') {
                    inSingle = true;
                    tokenStarted = true;
                } else if (Character.isWhitespace(c)) {
                    if (tokenStarted) {
                        out.add(current.toString());
                        current.setLength(0);
                        tokenStarted = false;
                    }
                } else {
                    current.append(c);
                    tokenStarted = true;
                }
            }
        }
        if (tokenStarted) {
            out.add(current.toString());
        }
        return out;
    }
}
