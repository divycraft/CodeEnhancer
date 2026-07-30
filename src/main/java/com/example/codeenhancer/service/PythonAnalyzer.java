package com.example.codeenhancer.service;

import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.regex.Pattern;

@Component
class PythonAnalyzer {

    private static final Pattern SORT_CALL = Pattern.compile("\\.sort\\(|\\bsorted\\(");
    private static final Pattern HALVING_DIVISION = Pattern.compile("//\\s*2\\b|/\\s*2\\b");
    private static final Pattern QUEUE_OR_STACK = Pattern.compile("\\bdeque\\(|\\bQueue\\(");
    private static final Pattern VISITED = Pattern.compile("\\bvisited\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LOOP_LINE = Pattern.compile("^(for|while)\\s.*:\\s*$");

    ComplexityResult analyze(String code) {
        if (QUEUE_OR_STACK.matcher(code).find() && VISITED.matcher(code).find()) {
            return new ComplexityResult("O(V+E)", "O(n)",
                    "Found a queue (deque/Queue) paired with a 'visited' tracking variable — a graph traversal (BFS/DFS), which processes each vertex and edge once.");
        }
            if (HALVING_DIVISION.matcher(code).find()) {
            return new ComplexityResult("O(log n)", "O(1)",
                    "Found integer division by 2, typical of computing a midpoint in a binary search.");
        }
        if (SORT_CALL.matcher(code).find()) {
            return new ComplexityResult("O(n log n)", "O(n)",
                    "Found a call to .sort() or sorted() — comparison-based sorting.");
        }

        int loopDepth = maxLoopNestingDepth(code);
        if (loopDepth >= 2) {
            return new ComplexityResult("O(n²)", "O(1)",
                    "Found " + loopDepth + " nested loops — the inner loop runs to completion for every outer iteration.");
        }
        if (loopDepth == 1) {
            return new ComplexityResult("O(n)", "O(1)",
                    "Found a single loop iterating over the input once.");
        }

        return ComplexityResult.unknown();
    }

    private int maxLoopNestingDepth(String code) {
        Deque<Integer> indentStack = new ArrayDeque<>();
        int maxDepth = 0;

        for (String rawLine : code.split("\n")) {
            String stripped = rawLine.strip();
            if (stripped.isEmpty() || stripped.startsWith("#")) {
                continue;
            }
            int indent = rawLine.length() - rawLine.stripLeading().length();

            while (!indentStack.isEmpty() && indent <= indentStack.peek()) {
                indentStack.pop();
            }

            if (LOOP_LINE.matcher(stripped).find()) {
                indentStack.push(indent);
                maxDepth = Math.max(maxDepth, indentStack.size());
            }
        }
        return maxDepth;
    }
}
