package com.example.codeenhancer.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PythonAnalyzerTest {

    private final PythonAnalyzer analyzer = new PythonAnalyzer();

    @Test
    void analyze_singleLoop_returnsLinearTime() {
        ComplexityResult result = analyzer.analyze("""
                for i in range(n):
                    print(i)
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(n)");
        assertThat(result.spaceComplexity()).isEqualTo("O(1)");
    }

    @Test
    void analyze_nestedLoops_returnsQuadraticTime() {
        ComplexityResult result = analyzer.analyze("""
                for i in range(n):
                    for j in range(n):
                        print(i, j)
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(n²)");
    }

    @Test
    void analyze_binarySearch_returnsLogarithmicTime() {
        ComplexityResult result = analyzer.analyze("""
                low, high = 0, len(arr) - 1
                while low <= high:
                    mid = (low + high) // 2
                    if arr[mid] == target:
                        return mid
                    elif arr[mid] < target:
                        low = mid + 1
                    else:
                        high = mid - 1
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(log n)");
        assertThat(result.spaceComplexity()).isEqualTo("O(1)");
    }

    @Test
    void analyze_sortedCall_returnsLinearithmicTime() {
        ComplexityResult result = analyzer.analyze("nums.sort()");

        assertThat(result.timeComplexity()).isEqualTo("O(n log n)");
    }

    @Test
    void analyze_bfsWithVisitedSet_returnsVPlusETime() {
        ComplexityResult result = analyzer.analyze("""
                queue = deque([start])
                visited = set()
                while queue:
                    node = queue.popleft()
                """);

        assertThat(result.timeComplexity()).isEqualTo("O(V+E)");
    }

    @Test
    void analyze_noRecognizablePattern_returnsUnknown() {
        ComplexityResult result = analyzer.analyze("x = a + b");

        assertThat(result.timeComplexity()).isEqualTo("O(unknown)");
        assertThat(result.spaceComplexity()).isEqualTo("O(unknown)");
    }
}
