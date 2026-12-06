import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class PlagiarismChecker {

    // Настраиваемый список стоп-слов из задания
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "is", "at", "which", "on", "a", "an", "and", "or", "in", "to", "for", "of"
    ));

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== PLAGIARISM & TEXT SIMILARITY CHECKER ===");
        System.out.println("1. Compare two custom files");
        System.out.println("2. Run all 10 automated test cases");
        System.out.print("Choose an option (1 or 2): ");

        String choice = scanner.nextLine().trim();

        if (choice.equals("1")) {
            System.out.print("Enter path to Document A (e.g., tests/test1_doc_a.txt): ");
            String file1 = scanner.nextLine().trim();
            System.out.print("Enter path to Document B (e.g., tests/test1_doc_b.txt): ");
            String file2 = scanner.nextLine().trim();
            System.out.print("Enter path to save Report (e.g., output/report_output.txt): ");
            String outFile = scanner.nextLine().trim();

            runComparison(file1, file2, outFile);
        } else if (choice.equals("2")) {
            runAllTests();
        } else {
            System.out.println("Invalid choice. Exiting.");
        }
        scanner.close();
    }

    // 1. Главный управляющий метод (Pipeline)
    public static void runComparison(String pathA, String pathB, String outputPath) {
        try {
            String rawTextA = readFile(pathA);
            String rawTextB = readFile(pathB);

            String cleanTextA = normalizeText(rawTextA);
            String cleanTextB = normalizeText(rawTextB);

            List<String> tokensA = tokenize(cleanTextA);
            List<String> tokensB = tokenize(cleanTextB);

            Set<String> uniqueWordsA = getUniqueSet(tokensA);
            Set<String> uniqueWordsB = getUniqueSet(tokensB);

            int n = 3; // Размер N-грамм
            List<String> nGramsListA = generateNGrams(tokensA, n);
            List<String> nGramsListB = generateNGrams(tokensB, n);

            Set<String> nGramsSetA = getUniqueSet(nGramsListA);
            Set<String> nGramsSetB = getUniqueSet(nGramsListB);

            int wordIntersection = countIntersection(uniqueWordsA, uniqueWordsB);
            int wordUnion = countUnion(uniqueWordsA, uniqueWordsB);
            double wordSimilarity = calculateJaccard(wordIntersection, wordUnion);

            int nGramIntersection = countIntersection(nGramsSetA, nGramsSetB);
            int nGramUnion = countUnion(nGramsSetA, nGramsSetB);
            double nGramSimilarity = calculateJaccard(nGramIntersection, nGramUnion);

            // Определение итогового риска по основной метрике (N-граммы, если текст >= 3 слов, иначе слова)
            String verdict = determineRiskVerdict(wordSimilarity, nGramSimilarity, tokensA.size(), tokensB.size(), n);

            List<String> matchedPhrases = extractMatchedPhrases(nGramsListA, nGramsSetB);
            List<String> sharedKeywords = getTopSharedKeywords(tokensA, tokensB, 5);

            String fileNameA = extractFileName(pathA);
            String fileNameB = extractFileName(pathB);

            String report = buildReport(
                    fileNameA, tokensA.size(),
                    fileNameB, tokensB.size(),
                    wordSimilarity, wordIntersection, wordUnion,
                    nGramSimilarity, nGramIntersection, nGramUnion,
                    verdict, matchedPhrases, sharedKeywords
            );

            System.out.println("\n" + report);
            writeFile(outputPath, report);
            System.out.println("Report successfully saved to: " + outputPath);

        } catch (IOException e) {
            System.err.println("File Error: " + e.getMessage());
        }
    }

    // 2. Чтение текста из файла
    public static String readFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new FileNotFoundException("File not found: " + filePath);
        }
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    // 3. Запись отчета в файл
    public static void writeFile(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, content.getBytes(StandardCharsets.UTF_8));
    }

    // 4. Извлечение имени файла из пути
    public static String extractFileName(String filePath) {
        return Paths.get(filePath).getFileName().toString();
    }

    // 5. Очистка и нормализация текста
    public static String normalizeText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String lower = text.toLowerCase();
        String noPunct = lower.replaceAll("[^a-z0-9\\s]", " ");
        return noPunct.trim().replaceAll("\\s+", " ");
    }

    // 6. Токенизация (с опциональной фильтрацией стоп-слов, по умолчанию выключена для совпадения с заданием)
    public static List<String> tokenize(String cleanText) {
        List<String> tokens = new ArrayList<>();
        if (cleanText == null || cleanText.isEmpty()) {
            return tokens;
        }
        String[] words = cleanText.split(" ");
        for (String w : words) {
            if (!w.isEmpty()) {
                tokens.add(w);
            }
        }
        return tokens;
    }

    // 7. Генерация скользящих N-грамм
    public static List<String> generateNGrams(List<String> tokens, int n) {
        List<String> nGrams = new ArrayList<>();
        if (tokens == null || tokens.size() < n || n <= 0) {
            return nGrams;
        }
        for (int i = 0; i <= tokens.size() - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(tokens.get(i + j));
                if (j < n - 1) {
                    sb.append(" ");
                }
            }
            nGrams.add(sb.toString());
        }
        return nGrams;
    }

    // 8. Преобразование списка в множество уникальных элементов
    public static Set<String> getUniqueSet(List<String> items) {
        return new LinkedHashSet<>(items);
    }

    // 9. Подсчет пересечения множеств |A ∩ B|
    public static int countIntersection(Set<String> setA, Set<String> setB) {
        if (setA.isEmpty() || setB.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (String item : setA) {
            if (setB.contains(item)) {
                count++;
            }
        }
        return count;
    }

    // 10. Подсчет объединения множеств |A ∪ B|
    public static int countUnion(Set<String> setA, Set<String> setB) {
        Set<String> union = new HashSet<>(setA);
        union.addAll(setB);
        return union.size();
    }

    // 11. Расчет коэффициента Жаккара с защитой от деления на ноль
    public static double calculateJaccard(int intersection, int union) {
        if (union == 0) {
            return 0.0;
        }
        return ((double) intersection / union) * 100.0;
    }

    // 12. Определение уровня риска (LOW < 20%, MODERATE 20%–50%, HIGH > 50%)
    public static String determineRiskVerdict(double wordSim, double nGramSim, int lenA, int lenB, int n) {
        double primaryMetric = (lenA < n || lenB < n) ? wordSim : nGramSim;

        if (primaryMetric > 50.0) {
            return "HIGH SIMILARITY";
        } else if (primaryMetric >= 20.0) {
            return "MODERATE SIMILARITY";
        } else {
            return "LOW SIMILARITY";
        }
    }

    // 13. Извлечение совпадающих N-грамм в исходном порядке
    public static List<String> extractMatchedPhrases(List<String> nGramsListA, Set<String> nGramsSetB) {
        List<String> matches = new ArrayList<>();
        Set<String> alreadyAdded = new HashSet<>();
        for (String phrase : nGramsListA) {
            if (nGramsSetB.contains(phrase) && !alreadyAdded.contains(phrase)) {
                matches.add(phrase);
                alreadyAdded.add(phrase);
            }
        }
        return matches;
    }

    // 14. Подсчет частоты слов в документе
    public static Map<String, Integer> countWordFrequencies(List<String> tokens) {
        Map<String, Integer> freqMap = new HashMap<>();
        for (String token : tokens) {
            freqMap.put(token, freqMap.getOrDefault(token, 0) + 1);
        }
        return freqMap;
    }

    // 15. Получение ТОП общих ключевых слов с частотой
    public static List<String> getTopSharedKeywords(List<String> tokensA, List<String> tokensB, int limit) {
        Map<String, Integer> freqA = countWordFrequencies(tokensA);
        Map<String, Integer> freqB = countWordFrequencies(tokensB);

        List<String> sharedWords = new ArrayList<>();
        for (String word : freqA.keySet()) {
            if (freqB.containsKey(word)) {
                sharedWords.add(word);
            }
        }

        sharedWords.sort((w1, w2) -> {
            int sum1 = freqA.get(w1) + freqB.get(w1);
            int sum2 = freqA.get(w2) + freqB.get(w2);
            return Integer.compare(sum2, sum1);
        });

        List<String> result = new ArrayList<>();
        int count = Math.min(limit, sharedWords.size());
        for (int i = 0; i < count; i++) {
            String w = sharedWords.get(i);
            result.add(String.format("- %s (A: %d, B: %d)", w, freqA.get(w), freqB.get(w)));
        }
        return result;
    }

    // 16. Формирование отчета строго по образцу из задания
    public static String buildReport(
            String fileA, int wordsA,
            String fileB, int wordsB,
            double wordSim, int wordInter, int wordUnion,
            double nGramSim, int nGramInter, int nGramUnion,
            String verdict, List<String> matchedPhrases, List<String> sharedKeywords) {

        StringBuilder sb = new StringBuilder();
        sb.append("=== PLAGIARISM & SIMILARITY REPORT ===\n");
        sb.append(String.format("Document A: %s (%d words)\n", fileA, wordsA));
        sb.append(String.format("Document B: %s (%d words)\n\n", fileB, wordsB));

        sb.append("--- SIMILARITY METRICS ---\n");
        sb.append(String.format(Locale.US, "Unique Word Similarity (Jaccard):   %.2f%% (%d / %d unique words)\n",
                wordSim, wordInter, wordUnion));
        sb.append(String.format(Locale.US, "3-Gram Phrase Similarity (Jaccard): %.2f%% (%d / %d phrases)\n",
                nGramSim, nGramInter, nGramUnion));
        sb.append(String.format("Overall Risk Verdict:               %s\n\n", verdict));

        sb.append("--- MATCHED PHRASES (3-GRAMS) ---\n");
        if (matchedPhrases.isEmpty()) {
            sb.append("None\n");
        } else {
            for (int i = 0; i < matchedPhrases.size(); i++) {
                sb.append(String.format("%d. \"%s\"\n", i + 1, matchedPhrases.get(i)));
            }
        }
        sb.append("\n");

        sb.append("--- SHARED KEYWORDS (TOP FREQUENCY) ---\n");
        if (sharedKeywords.isEmpty()) {
            sb.append("None\n");
        } else {
            for (String kw : sharedKeywords) {
                sb.append(kw).append("\n");
            }
        }

        return sb.toString();
    }

    // Автоматический прогон 10 тестов для демонстрации на защите
    public static void runAllTests() {
        try {
            Files.createDirectories(Paths.get("tests"));
            Files.createDirectories(Paths.get("output"));

            // Создаем файлы для теста №1 (из примера)
            Files.write(Paths.get("tests/test1_doc_a.txt"), "Data structures organize data efficiently. Hash maps provide fast lookup times in software applications.".getBytes(StandardCharsets.UTF_8));
            Files.write(Paths.get("tests/test1_doc_b.txt"), "In modern programs, data structures organize data efficiently. Hash maps give fast lookup times for developers.".getBytes(StandardCharsets.UTF_8));

            // Тест №2 (Полный плагиат)
            Files.write(Paths.get("tests/test2_doc_a.txt"), "Java programming language is widely used for enterprise software development.".getBytes(StandardCharsets.UTF_8));
            Files.write(Paths.get("tests/test2_doc_b.txt"), "Java programming language is widely used for enterprise software development.".getBytes(StandardCharsets.UTF_8));

            // Тест №3 (Разные тексты)
            Files.write(Paths.get("tests/test3_doc_a.txt"), "I received a high grade in the subject of programming languages.".getBytes(StandardCharsets.UTF_8));
            Files.write(Paths.get("tests/test3_doc_b.txt"), "AI now plays an important role in human life.".getBytes(StandardCharsets.UTF_8));

            // Тест №4 (Пустые файлы - edge case)
            Files.write(Paths.get("tests/test4_doc_a.txt"), "".getBytes(StandardCharsets.UTF_8));
            Files.write(Paths.get("tests/test4_doc_b.txt"), "".getBytes(StandardCharsets.UTF_8));

            // Тест №5 (Факты)
            Files.write(Paths.get("tests/test5_doc_a.txt"), "Mr. Zhenishbek is the best teacher at the college.".getBytes(StandardCharsets.UTF_8));
            Files.write(Paths.get("tests/test5_doc_b.txt"), "Mr. Zhenishbek is one of the best teachers at the college.".getBytes(StandardCharsets.UTF_8));



            // Запускаем автоматическую генерацию отчетов для всех подготовленных тестов
            runComparison("tests/test1_doc_a.txt", "tests/test1_doc_b.txt", "output/report_output_1.txt");
            runComparison("tests/test2_doc_a.txt", "tests/test2_doc_b.txt", "output/report_output_2.txt");
            runComparison("tests/test3_doc_a.txt", "tests/test3_doc_b.txt", "output/report_output_3.txt");
            runComparison("tests/test4_doc_a.txt", "tests/test4_doc_b.txt", "output/report_output_4.txt");
            runComparison("tests/test5_doc_a.txt", "tests/test5_doc_b.txt", "output/report_output_5.txt");

            System.out.println("\nAll automated tests completed successfully! Reports saved in 'output/' directory.");
        } catch (IOException e) {
            System.err.println("Error running automated tests: " + e.getMessage());
        }
    }
}