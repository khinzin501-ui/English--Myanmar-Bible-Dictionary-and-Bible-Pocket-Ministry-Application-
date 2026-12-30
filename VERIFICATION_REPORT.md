# PDF Catalog Verification Report

**Date:** 2026-12-30
**Scope:** All 73 entries in `pdf_manifest.json` and their corresponding PDF files.

## Previous failed verification operations

1. The first browser navigation used an incorrect forwarded hostname and failed with `ERR_NAME_NOT_RESOLVED`. The local test server was used instead at `http://127.0.0.1:4173/`.
2. The first Playwright click passed the snapshot reference as `[ref=f1e376]`; Playwright expects the reference without brackets. The corrected link selector was used, and opening the Genesis PDF produced a new tab at `Genesis.pdf`.

These were test-invocation errors, not catalog or PDF failures.

## Test definitions and results

| Operation | Test | Result |
| --- | --- | --- |
| Search | For each manifest entry, enter its exact title in the catalog search field and assert exactly one card appears with that title. | **73/73 passed** |
| Open | For each result, assert the “ဖွင့်မည်” link points to the encoded PDF path and declares a new tab; request every PDF URL and verify HTTP 200, `application/pdf`, and the `%PDF-` signature. Also clicked the Genesis link and confirmed its new tab opened at `Genesis.pdf`. | **73/73 passed** |
| Download | For each result, assert the Download link points to the same PDF and has the expected filename; fetch each file and compare its SHA-256 digest with the repository copy. | **73/73 passed** |

All downloaded files were non-empty and matched their repository counterparts byte-for-byte. No failed search terms, links, or PDF responses were reported.

## Verification limits

Tests ran against the local static HTTP server. They verify the catalog behavior and file serving locally; they do not verify deployment configuration or availability of GitHub Pages.
