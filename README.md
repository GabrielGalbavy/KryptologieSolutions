# Crypto Solver — Desktop GUI Application for AP3KR Cryptology at UTB Zlín

A modular desktop application built with **Kotlin** and **Java Swing** for solving, visualizing, and analyzing classical and modern cryptographic algorithms.

> For classmates: please do not steal 🙏🥀

![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-orange?style=flat)
![License](https://img.shields.io/badge/License-MIT-blue.svg)

---

## Features

### **Launch Menu**
- Unified entry point for navigating between all implemented cryptographic modules
### **Affine Cipher**
  - **Encryption & Decryption** using modular affine transformations ($E(x) = (a \cdot x + b) \bmod 26$)
  - **Live Alphabet Substitution Grid** for real-time character mapping visualization
  - **Text Normalization** and automatic input filtering
  - **Keyword Formatting** generated from a custom dictionary
  - **Key Validation** with support for positive and negative key normalizations
### **Playfair Cipher**
  - **Encryption & Decryption** using classic digraph substitution rules
  - **Live 5×5 Matrix Substitution Grid**
  - **Multi-Language Alphabet Support** (English: `J = I`, Czech: `W = V`)
  - **Text Normalization & Filtering** with smart separator insertion (`X` / `Q`)
  - **Dynamic Key Processing** with custom keyword mapping support
  - **Formatted Output** chunked into 5-character blocks
### **ADFG(V)X Cipher**
  - **Encryption & Decryption** with selectable 5×5 (`ADFGX`) and 6×6 (`ADFGVX`) Polybius grids
  - **Multi-Language Alphabet Support** (English: `J = I`, Czech: `W = V`)
  - **Text Normalization & Filtering** with dynamic wildcard masking (including digits in 5×5 mode)
  - **Seed-Based Table Generation** for reproducible cipher grids
  - **Formatted Output** chunked into 5-character blocks
### **RSA Cipher**
  - **Encryption & Decryption** using asymmetric public/private key pairs
  - Variable **key length** and Rabin Miller **test depth**
  - **Miller–Rabin Primality Test** with configurable test depth and prime bit length
  - **Local Key-Pair Generation** displaying public and private modulus/exponent values
  - **Dual Encoding Standards** supporting both `UTF-8` and `UTF-16`
  - **Block Message Masking** into 8- or 4-character chunks (8/16 bits per character) with out-of-range fallback (`?`)
### **Digital Signature Algorithm (DSA)**
  - **RSA Key-Pair Export** into standardized `.priv` and `.pub` files (`RSA <Base64>`)
  - **File Metadata Inspection** (file name, type/extension, byte size, path, creation & modification timestamps)
  - **Streaming SHA3-512 Hashing** with an 8 KB buffer for memory-safe processing of large binary files
  - **Document Signing & ZIP Packaging** generating a `.sign` file (`RSA_SHA3-512 <Base64>`) bundled alongside the original document into a `.zip` archive
  - **In-Memory Signature Verification** reading `.zip` entries directly via `ZipFile` against a `.pub` key without extracting files to disk
  - **Native OS Integration** using Windows Explorer (`FileDialog`) with asynchronous background execution

---

## Tech Stack & Architecture

- **Language:** Kotlin
- **UI Framework:** Java Swing with native AWT `FileDialog` integration
- **Pattern:** Clean separation of concerns (decoupling Swing UI frames from cryptographic engines)
- **Concurrency:** Asynchronous background execution off the Event Dispatch Thread (EDT)

> This project is licensed under the [MIT License](LICENSE).