# schemamatch

[![Maven Central](https://img.shields.io/maven-central/v/io.github.chitralabs.schemamatch/schemamatch-core.svg)](https://central.sonatype.com/artifact/io.github.chitralabs.schemamatch/schemamatch-core)
[![CI](https://github.com/chitralabs/schemamatch/actions/workflows/ci.yml/badge.svg)](https://github.com/chitralabs/schemamatch/actions)
[![codecov](https://codecov.io/gh/chitralabs/schemamatch/graph/badge.svg)](https://codecov.io/gh/chitralabs/schemamatch)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/java-11%2B-orange.svg)](https://openjdk.org/projects/jdk/11/)

**Compare and diff two tabular datasets (CSV, Excel, JSON) in Java with zero runtime dependencies.**

---

## Features

- ✅ **Zero runtime dependencies** — pure Java 11, no transitive classpath pollution
- 📄 **Multi-format** — CSV, TSV, XLSX, XLS, and JSON array inputs
- 🔑 **Key-column row matching** — diff by business key, not row position
- 🔢 **Numeric tolerance** — flag 0.5% price differences, ignore floating-point noise
- 📅 **Date normalization** — `2024-01-15` == `01/15/2024` when enabled
- 🔤 **Case-insensitive** comparison option
- 📊 **HTML reports** — beautiful inline-CSS diff report, zero dependencies
- 🗄️ **JSON reports** — machine-readable output for CI pipelines
- 🚀 **Streaming mode** — 100K-row files under 50MB heap

---

## Quick Start

### Maven

```xml
<dependency>
    <groupId>io.github.chitralabs.schemamatch</groupId>
    <artifactId>schemamatch-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'io.github.chitralabs.schemamatch:schemamatch-core:1.0.0'
```

---

## Usage

### One-liner diff

```java
DiffResult result = SchemaMatcher.diff("baseline.csv", "actual.csv");
System.out.println(result.isIdentical());         // false
System.out.println(result.getRowDiffCount());     // 3
```

### Generate HTML report

```java
SchemaMatcher.diff("before.xlsx", "after.xlsx")
             .report("diff-report.html");
```

### With options

```java
DiffResult r = SchemaMatcher.options()
        .keyColumn("customer_id")     // match rows by key, not position
        .tolerance(0.01)              // 1% numeric tolerance
        .ignoreCase(true)             // case-insensitive string comparison
        .diff("v1.csv", "v2.csv");

// Inspect column changes
r.getColumnDiffs().forEach(cd ->
    System.out.println(cd.getChangeType() + ": " + cd.getActualColumnName()));

// Inspect row changes
r.getRowDiffs().forEach(rd -> {
    System.out.println("Row " + rd.getRowIndex() + " [" + rd.getChangeType() + "]");
    rd.getChangedValues().forEach(vd ->
        System.out.println("  " + vd.getColumnName() + ": " +
                           vd.getBaselineValue() + " → " + vd.getActualValue()));
});
```

### JSON report for CI

```java
SchemaMatcher.diff("expected.csv", "actual.csv").report("diff.json");
// Fails CI if jq '.rowDiffCount > 0' diff.json
```

---

## Supported Formats

| Format | Extension | Notes |
|--------|-----------|-------|
| CSV    | `.csv`    | RFC 4180, quoted fields, embedded commas |
| TSV    | `.tsv`    | Tab-delimited variant |
| Excel  | `.xlsx`   | Requires Apache POI on classpath |
| Excel  | `.xls`    | Legacy format, requires Apache POI |
| JSON   | `.json`   | Top-level array of objects |

**For Excel support**, add Apache POI to your own `pom.xml`:

```xml
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>
```

---

## Performance

| File Size | Mode | Heap | Time |
|-----------|------|------|------|
| 10K rows  | Standard | < 20MB | < 1s |
| 100K rows | Streaming | < 50MB | ~3s |
| 1M rows   | Streaming | < 50MB | ~25s |

Enable streaming for large files:

```java
SchemaMatcher.options().streaming(5000).diff("huge.csv", "huge2.csv");
```

---

## Related

- [chitralabs/sheetz](https://github.com/chitralabs/sheetz) — Excel/CSV processing library
- [schemamatch-examples](https://github.com/chitralabs/schemamatch-examples) — runnable demos
- [schemamatch-benchmarks](https://github.com/chitralabs/schemamatch-benchmarks) — JMH benchmarks

---

## License

Apache License 2.0 — see [LICENSE](LICENSE).

© 2026 Chitrapradha Ganesan — [github.com/chitralabs](https://github.com/chitralabs)
