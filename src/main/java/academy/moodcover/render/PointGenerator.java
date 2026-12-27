package academy.moodcover.render;

import academy.moodcover.model.RenderConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class PointGenerator {

    private PointGenerator() {}

    public static List<Point> generate(RenderConfig config) {
        int threads = config.threads();

        if (threads <= 1) {
            PointGenerationTask task = new PointGenerationTask(config, config.iterations(), config.seed());
            return task.generate();
        }

        int baseIterations = config.iterations() / threads;
        int remainder = config.iterations() % threads;

        List<Callable<List<Point>>> tasks = new ArrayList<>(threads);
        for (int i = 0; i < threads; i++) {
            int iterationsThread = baseIterations + (i < remainder ? 1 : 0);
            long threadSeed = config.seed() + i;
            PointGenerationTask task = new PointGenerationTask(config, iterationsThread, threadSeed);
            tasks.add(task::generate);
        }

        List<Point> allPoints = new ArrayList<>(config.iterations());
        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
            List<Future<List<Point>>> futures = executor.invokeAll(tasks);
            for (Future<List<Point>> future : futures) {
                allPoints.addAll(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Прерывание при многопоточной генерации", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Ошибка при многопоточной генерации", e);
        }

        return allPoints;
    }
}
