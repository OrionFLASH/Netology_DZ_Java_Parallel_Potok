package ru.netology.task1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Демонстрационный класс для решения задачи №1.
 * <p>
 * Программа генерирует набор строк и обрабатывает каждую строку
 * в отдельном потоке. Внутренний алгоритм поиска максимального
 * интервала символов 'a' сохранен в исходном виде по условиям задания.
 */
public final class Main {

    private static final int TEXT_COUNT = 25;
    private static final int TEXT_LENGTH = 30_000;
    private static final int PREVIEW_LENGTH = 100;

    private Main() {
    }

    /**
     * Точка входа в программу.
     *
     * @param args аргументы командной строки
     * @throws InterruptedException если ожидание завершения потока прервано
     */
    public static void main(final String[] args) throws InterruptedException {
        final String[] texts = new String[TEXT_COUNT];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("aab", TEXT_LENGTH);
        }

        final long startTs = System.currentTimeMillis();
        final List<Thread> threads = new ArrayList<>();

        for (final String text : texts) {
            final Thread thread = new Thread(() -> {
                final int maxSize = calculateMaxIntervalWithoutB(text);
                System.out.println(text.substring(0, PREVIEW_LENGTH) + " -> " + maxSize);
            });
            threads.add(thread);
            thread.start();
        }

        for (final Thread thread : threads) {
            thread.join();
        }

        final long endTs = System.currentTimeMillis();
        System.out.println("Time: " + (endTs - startTs) + "ms");
    }

    /**
     * Генерирует случайную строку заданной длины
     * на основе переданного набора символов.
     *
     * @param letters набор символов-источников
     * @param length  длина результирующей строки
     * @return сгенерированная строка
     */
    public static String generateText(final String letters, final int length) {
        final Random random = new Random();
        final StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    /**
     * Исходный алгоритм поиска максимального интервала символов 'a'.
     * По условиям задачи алгоритм преднамеренно не оптимизируется.
     *
     * @param text входная строка
     * @return максимальная длина непрерывного интервала без символа 'b'
     */
    private static int calculateMaxIntervalWithoutB(final String text) {
        int maxSize = 0;
        for (int i = 0; i < text.length(); i++) {
            for (int j = 0; j < text.length(); j++) {
                if (i >= j) {
                    continue;
                }
                boolean bFound = false;
                for (int k = i; k < j; k++) {
                    if (text.charAt(k) == 'b') {
                        bFound = true;
                        break;
                    }
                }
                if (!bFound && maxSize < j - i) {
                    maxSize = j - i;
                }
            }
        }
        return maxSize;
    }
}
