package com.example.codeenhancer.service;

import com.github.javaparser.ParseProblemException;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import org.springframework.stereotype.Component;

@Component
class JavaAnalyzer {

    ComplexityResult analyze(String code) {
        Node ast = parse(code);
        if (ast == null) {
            return ComplexityResult.unknown();
        }

        if (hasBfsDfsPattern(ast)) {
            return new ComplexityResult("O(V+E)", "O(n)",
                    "Found a queue/stack paired with a 'visited' tracking variable — a graph traversal (BFS/DFS), which processes each vertex and edge once.");
        }
        if (hasBinarySearchPattern(ast)) {
            return new ComplexityResult("O(log n)", "O(1)",
                    "Found a loop whose range is halved each iteration (division by 2) — a binary search pattern.");
        }
        if (hasSortCall(ast)) {
            return new ComplexityResult("O(n log n)", "O(n)",
                    "Found a call to a sort method (Arrays.sort / Collections.sort / list.sort) — comparison-based sorting.");
        }

        int loopDepth = maxLoopNestingDepth(ast);
        if (loopDepth >= 2) {
            return new ComplexityResult("O(n^"+ loopDepth + ")", "O(1)",
                    "Found " + loopDepth + " nested loops — the inner loop runs to completion for every outer iteration.");
        }
        if (loopDepth == 1) {
            return new ComplexityResult("O(n)", "O(1)",
                    "Found a single loop iterating over the input once.");
        }

        return ComplexityResult.unknown();
    }

    private Node parse(String code) {
        try {
            return StaticJavaParser.parse(code);
        } catch (ParseProblemException fullSourceFailed) {
            try {
                return StaticJavaParser.parse("class Wrapper { void wrapper() { " + code + " } }");
            } catch (ParseProblemException wrappedFailed) {
                return null;
            }
        }
    }

    private int maxLoopNestingDepth(Node ast) {
        LoopDepthVisitor visitor = new LoopDepthVisitor();
        ast.accept(visitor, null);
        return visitor.maxDepth;
    }

    private boolean hasSortCall(Node ast) {
        boolean[] found = {false};
        ast.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(MethodCallExpr n, Void arg) {
                if (n.getNameAsString().equals("sort")) {
                    found[0] = true;
                }
                super.visit(n, arg);
            }
        }, null);
        return found[0];
    }

    private boolean hasBinarySearchPattern(Node ast) {
        boolean[] found = {false};
        ast.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(BinaryExpr n, Void arg) {
                if (n.getOperator() == BinaryExpr.Operator.DIVIDE
                        && n.getRight().toString().trim().equals("2")) {
                    found[0] = true;
                }
                super.visit(n, arg);
            }
        }, null);
        return found[0];
    }

    private boolean hasBfsDfsPattern(Node ast) {
        boolean[] hasQueueOrStack = {false};
        boolean[] hasVisited = {false};

        ast.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(VariableDeclarator n, Void arg) {
                if (n.getTypeAsString().matches(".*(Queue|Deque|Stack).*")) {
                    hasQueueOrStack[0] = true;
                }
                if (n.getNameAsString().toLowerCase().contains("visited")) {
                    hasVisited[0] = true;
                }
                super.visit(n, arg);
            }
        }, null);

        return hasQueueOrStack[0] && hasVisited[0];
    }

    private static class LoopDepthVisitor extends VoidVisitorAdapter<Void> {
        private int depth = 0;
        private int maxDepth = 0;

        @Override
        public void visit(ForStmt n, Void arg) {
            depth++;
            maxDepth = Math.max(maxDepth, depth);
            super.visit(n, arg);
            depth--;
        }

        @Override
        public void visit(ForEachStmt n, Void arg) {
            depth++;
            maxDepth = Math.max(maxDepth, depth);
            super.visit(n, arg);
            depth--;
        }

        @Override
        public void visit(WhileStmt n, Void arg) {
            depth++;
            maxDepth = Math.max(maxDepth, depth);
            super.visit(n, arg);
            depth--;
        }

        @Override
        public void visit(DoStmt n, Void arg) {
            depth++;
            maxDepth = Math.max(maxDepth, depth);
            super.visit(n, arg);
            depth--;
        }
    }
}
