package com.japa.long2.scan;

import java.util.List;

public record ScanReport(int scannedClasses, int scannedMods,
                         List<Finding> findings, List<String> errors) {
    public ScanReport {
        findings = List.copyOf(findings);
        errors = List.copyOf(errors);
    }

    public long initMethods() {
        return findings.size();
    }

    public long numericCandidates() {
        return findings.stream().filter(Finding::numericCandidate).count();
    }

    public record Finding(String modId, String className, String methodName,
                          String descriptor, int longFields, int longSignatureValues,
                          int longArithmeticOps, boolean annotated, List<String> fieldNames) {
        public Finding {
            fieldNames = List.copyOf(fieldNames);
        }

        public boolean numericCandidate() {
            return longFields > 0 || longSignatureValues > 0 || longArithmeticOps > 0;
        }

        public String status() {
            return annotated ? "OPT_IN" : numericCandidate() ? "NEEDS_ADAPTER" : "NO_LONG_DATA";
        }
    }
}
