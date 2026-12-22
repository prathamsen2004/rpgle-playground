package com.rpgle.backend.service;

import com.rpgle.ast.Program;
import com.rpgle.errors.DiagnosticException;
import com.rpgle.lexer.Lexer;
import com.rpgle.lexer.SourceFormat;
import com.rpgle.lexer.SourceFormatDetector;
import com.rpgle.parser.Parser;
import com.rpgle.runtime.Interpreter;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RpgExecutionService {

    private final SourceFormatDetector sourceFormatDetector =
            new SourceFormatDetector();

    public List<String> execute(String source) {

        SourceFormat format = sourceFormatDetector.detect(source);

        if (format != SourceFormat.FREE) {
            throw new IllegalArgumentException(
                    "Only free-format RPGLE source (**FREE) is supported."
            );
        }

        List<com.rpgle.token.Token> tokens =
                new Lexer(source).tokenize();

        Program program = new Parser(tokens).parseProgram();

        Interpreter interpreter = new Interpreter();

        return interpreter.execute(program);
    }
}