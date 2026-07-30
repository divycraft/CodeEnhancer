package com.example.codeenhancer.service;

record ComplexityResult(String timeComplexity, String spaceComplexity, String explanation) {

    static ComplexityResult unknown() {
        return new ComplexityResult(
                "O(unknown)",
                "O(unknown)",
                "Static analysis could not recognize a known pattern in this code."
        );
    }
}
