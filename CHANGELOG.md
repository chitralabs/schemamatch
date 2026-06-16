# Changelog

All notable changes to schemamatch will be documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - TBD

### Added
- `SchemaMatcher.diff(baseline, actual)` — one-liner static API
- `SchemaMatcher.options()` — fluent builder for `DiffOptions`
- `DiffResult` — aggregated result with column and row diffs
- `ColumnDiff` — detects ADDED, REMOVED, RENAMED, TYPE_CHANGED columns
- `RowDiff` — detects INSERTED, DELETED, MODIFIED rows
- `ValueDiff` — per-cell before/after change with `ChangeType`
- `CsvReader` — zero-dependency RFC 4180 CSV parser with quoted field support
- `ExcelReader` — Apache POI-based .xlsx/.xls reader
- `JsonReader` — JSON array reader using org.json
- `HtmlReporter` — self-contained HTML diff report with inline CSS
- `JsonReporter` — machine-readable JSON diff output
- `DiffOptions.keyColumn()` — key-column row matching
- `DiffOptions.tolerance()` — relative numeric tolerance
- `DiffOptions.ignoreCase()` — case-insensitive string comparison
- `DiffOptions.normalizeDates()` — cross-format date comparison
- `DiffOptions.streaming()` — bounded-heap streaming mode for large files
- JUnit 5 test suite with >80% line coverage
- GitHub Actions CI (Java 11, Codecov)
- GitHub Actions release workflow (Maven Central via Sonatype)

[Unreleased]: https://github.com/chitralabs/schemamatch/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/chitralabs/schemamatch/releases/tag/v1.0.0
