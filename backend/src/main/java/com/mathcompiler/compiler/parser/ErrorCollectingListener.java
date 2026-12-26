package com.mathcompiler.compiler.parser;

import com.mathcompiler.model.CompilerError;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Custom ANTLR4 error listener that captures lexical or syntax errors
 * with 1-based line and column positions.
 */
public class ErrorCollectingListener extends BaseErrorListener {

    private final String category;
    private final List<CompilerError> errors = new ArrayList<>();

    public ErrorCollectingListener(String category) {
        this.category = category;
    }

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        int column = charPositionInLine + 1;
        String cleanMessage = formatMessage(msg);
        errors.add(new CompilerError(category, cleanMessage, line, column));
    }

    private String formatMessage(String msg) {
        if (msg == null || msg.isBlank()) {
            return "Unrecognized " + category.toLowerCase() + " error.";
        }
        if ("LEXICAL".equals(category) && msg.startsWith("token recognition error at:")) {
            String bad = msg.substring("token recognition error at:".length()).trim();
            return "Invalid character or unrecognized token: " + bad;
        }
        return msg;
    }

    public List<CompilerError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
