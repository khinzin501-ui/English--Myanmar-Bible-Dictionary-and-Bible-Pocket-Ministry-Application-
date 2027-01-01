# PDF.js runtime

This directory contains the browser build of PDF.js 6.5.438 from `pdfjs-dist`.
The runtime, worker, CMaps, standard fonts, and WebAssembly decoders are kept
local so the PDF viewer does not depend on a third-party CDN at runtime.

PDF.js is distributed under Apache License 2.0; see `LICENSE`. The bundled CMaps,
fonts, and WebAssembly components include their respective license notices in
`cmaps/`, `standard_fonts/`, and `wasm/`.
