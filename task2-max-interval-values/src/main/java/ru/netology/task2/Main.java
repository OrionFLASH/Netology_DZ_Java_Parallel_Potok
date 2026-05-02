package ru.netology.task2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Демонстрационный класс для решения задачи №2.
 * <p>
 * Для каждой строки создается задача типа Callable,
 * которая возвращает локальный максимум интервала 'a'.
 * Главный поток собирает результаты через Future и вычисляет
 * глобальный максимальный интервал среди всех строк.
 */
public final class Main {

    private static final int TEXT_COUNT = 25;
    private static final int TEXT_LENGTH = 30_000;

    private Main() {
    }

    /**
     * Точка входа в программу.
     *
     * @param args аргументы командной строки
     * @throws InterruptedException если выполнение пула прервано
     * @throws ExecutionException   если задача завершилась ошибкой
     */
    public static void main(final String[] args) throws InterruptedException, ExecutionException {
        final String[] texts = new String[TEXT_COUNT];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("aab", TEXT_LENGTH);
        }

        final long startTs = System.currentTimeMillis();
        final ExecutorService executorService = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );
        final List<Future<Integer>> futures = new ArrayList<>();

        for (final String text : texts) {
            final Callable<Integer> task = () -> calculateMaxIntervalWithoutB(text);
            futures.add(executorService.submit(task));
        }

        int globalMax = 0;
        for (final Future<Integer> future : futures) {
            final int localMax = future.get();
            if (localMax > globalMax) {
                globalMax = localMax;
            }
        }

        executorService.shutdown();
        final long endTs = System.currentTimeMillis();

        System.out.println("Global max interval: " + globalMax);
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
