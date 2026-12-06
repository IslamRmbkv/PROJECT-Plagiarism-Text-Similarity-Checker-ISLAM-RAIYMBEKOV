# Project: Plagiarism & Text Similarity Checker

## Prepared By:
**Islam Raiymbekov SCA-25C**

## Contents
- [Presentation](#presentation-link)
- [Video](#video-link)
- [Description](#description)
- [Algorithms & Data Structures](#algorithms--data-structures)
- [Code Snippet](#key-code-implementation)
- [Screenshots](#screenshots)
- [Tests](#tests)
- [Conclusion](#conclusion)

---

### Presentation Link

Click [here](https://canva.link/blbzle3qdgfdmw8) to open my presentation.

### Video Link

Click [here](https://drive.google.com/file/d/19XcRts449DSD7_TlRMKViWw9uDZGFo-4/view?usp=drive_link) to watch my 20-minute walkthrough video.

---

### Description

This **project** is a **Plagiarism & Text Similarity Checker** tool that compares two text documents, calculates how similar they are, extracts copied phrases, and generates a structured plagiarism report.

This tool is written with:
> **Java** (Standard JDK, no external libraries).

#### Project Overview
- **Design & Architecture:** The program is built as a modular pipeline with **16 single-responsibility functions** covering File I/O (`readFile`, `writeFile`), Text Cleaning (`normalizeText`, `tokenize`), N-Gram Generation (`generateNGrams`), Set Operations (`countIntersection`, `countUnion`, `calculateJaccard`), and Reporting (`buildReport`).
- **Challenges:** Handling edge cases such as empty documents, files shorter than $N=3$ words (where 3-grams cannot be created), and preventing division by zero during Jaccard calculation. Another challenge was preserving the natural reading order of matched phrases in the report using `LinkedHashSet`.
- **Future Improvements:** Adding **Cosine Similarity** with TF-IDF vectors to detect synonym-based paraphrasing and **Levenshtein Edit Distance** to catch minor spelling changes inside sentences.

---

### Algorithms & Data Structures

1. **Text Normalization & Tokenization:** Converts text to lowercase, strips punctuation (`.,!?;:"'()`) via regular expressions, normalizes whitespace, and splits text into word tokens.
2. **Sliding Window N-Grams ($N=3$):** Generates 3-word consecutive sequences to detect copied sentence fragments rather than isolated words.
3. **Jaccard Similarity Coefficient:** Measures overlap between sets $A$ and $B$ for both unique words and 3-grams:
   $$J(A, B) = \frac{|A \cap B|}{|A \cup B|} \times 100\%$$
4. **Risk Classification:** Categorizes similarity into three tiers: `LOW (< 20%)`, `MODERATE (20%–50%)`, and `HIGH (> 50%)`.
5. **Data Structures Used:**
   - `ArrayList` — stores ordered word tokens and sliding 3-grams.
   - `HashSet` & `LinkedHashSet` — provides $O(1)$ lookup speed for set intersections/unions while keeping phrase order intact.
   - `HashMap` — counts word frequencies to rank the top shared keywords.

---

### Key Code Implementation

```java
// Jaccard Similarity Calculation with zero-division protection
public static double calculateJaccard(int intersection, int union) {
    if (union == 0) {
        return 0.0;
    }
    return ((double) intersection / union) * 100.0;
}

// Sliding Window 3-Gram Generation
public static List<String> generateNGrams(List<String> tokens, int n) {
    List<String> nGrams = new ArrayList<>();
    if (tokens == null || tokens.size() < n || n <= 0) {
        return nGrams;
    }
    for (int i = 0; i <= tokens.size() - n; i++) {
        nGrams.add(String.join(" ", tokens.subList(i, i + n)));
    }
    return nGrams;
}
```
### Screenshots
**Note:** Project screenshots and visual results are included in the presentation slides linked above.

### Tests

The project includes **10 test cases** covering normal and edge cases:

| Test # | Scenario | Expected Verdict |
| :--- | :--- | :--- |
| **Test 1** | Assignment sample (`doc_a` vs `doc_b`) | `MODERATE` (Word: 55.56%, 3-Gram: 30%) |
| **Test 2** | Identical documents (100% copy) | `HIGH` (100.00%) |
| **Test 3** | Completely different texts | `LOW` (0.00%) |
| **Test 4** | Edge: Both files empty | `LOW` (0.00%, safe crash handling) |
| **Test 5** | Edge: One file empty | `LOW` (0.00%) |
| **Test 6** | Edge: Text shorter than $N=3$ words | `HIGH` (Word metric fallback) |
| **Test 7** | Edge: Only punctuation/whitespace | `LOW` (0 words, 0.00%) |
| **Test 8** | Uppercase & multiline differences | `HIGH` (100.00%) |
| **Test 9** | High borrowing & reordered clauses | `HIGH` (> 50%) |
| **Test 10** | Minor citation overlap | `LOW` (< 20%) |

### Conclusion
This project successfully implements an automated **Plagiarism & Text Similarity Checker** in Java. By combining string normalization, 3-gram tokenization, and Jaccard similarity metrics across 16 modular functions, the tool accurately identifies copied text fragments, handles all edge cases reliably, and meets all project requirements.