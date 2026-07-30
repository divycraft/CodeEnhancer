package com.example.codeenhancer.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JavaAnalyzerTest {

    private final JavaAnalyzer analyzer = new JavaAnalyzer();

    @Test
    void analyze_singleLoop_returnsLinearTime() {
        ComplexityResult result = analyzer.analyze("""
                for (int i = 0; i < n; i++) {
                    System.out.println(i);
                }
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(n)");
        assertThat(result.spaceComplexity()).isEqualTo("O(1)");
    }

    @Test
    void analyze_nestedLoops_returnsQuadraticTime() {
        ComplexityResult result = analyzer.analyze("""
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        System.out.println(i + j);
                    }
                }
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(n²)");
    }

    @Test
    void analyze_binarySearch_returnsLogarithmicTime() {
        ComplexityResult result = analyzer.analyze("""
                int low = 0, high = arr.length - 1;
                while (low <= high) {
                    int mid = (low + high) / 2;
                    if (arr[mid] == target) {
                        return mid;
                    } else if (arr[mid] < target) {
                        low = mid + 1;
                    } else {
                        high = mid - 1;
                    }
                }
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(log n)");
        assertThat(result.spaceComplexity()).isEqualTo("O(1)");
    }

    @Test
    void analyze_sortingCall_returnsLinearithmicTime() {
        ComplexityResult result = analyzer.analyze("Arrays.sort(nums);");

        assertThat(result.timeComplexity()).isEqualTo("O(n log n)");
    }

    @Test
    void analyze_bfsWithVisitedSet_returnsVPlusETime() {
        ComplexityResult result = analyzer.analyze("""
                Queue<Integer> queue = new LinkedList<>();
                boolean[] visited = new boolean[n];
                queue.add(start);
                while (!queue.isEmpty()) {
                    int node = queue.poll();
                }
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(V+E)");
    }

    @Test
    void analyze_noRecognizablePattern_returnsUnknown() {
        ComplexityResult result = analyzer.analyze("int x = a + b;");

        assertThat(result.timeComplexity()).isEqualTo("O(unknown)");
        assertThat(result.spaceComplexity()).isEqualTo("O(unknown)");
    }

    @Test
    void analyze_unparsableCode_returnsUnknown() {
        ComplexityResult result = analyzer.analyze("this is not valid java {{{");

        assertThat(result.timeComplexity()).isEqualTo("O(unknown)");
    }
}
