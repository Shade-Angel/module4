package academy.moodcover.benchmark;

import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import java.util.ArrayList;
import java.util.List;

public final class BenchmarkRunner {

    private BenchmarkRunner() {}

    public static List<BenchmarkResult> run(RenderConfig baseConfig, List<Integer> threadCounts) {
        List<BenchmarkResult> results = new ArrayList<>();
        long baseTime = -1;

        for (int threads : threadCounts) {
            RenderConfig config = new RenderConfig(
                    baseConfig.width(),
                    baseConfig.height(),
                    baseConfig.iterations(),
                    threads,
                    baseConfig.seed(),
                    baseConfig.output(),
                    baseConfig.functions(),
                    baseConfig.palette(),
                    baseConfig.preset());

            long startTime = System.currentTimeMillis();
            Render.render(config);
            long timeMs = System.currentTimeMillis() - startTime;

            if (threads == 1) {
                baseTime = timeMs;
            }

            double speedup = baseTime > 0 ? (double) baseTime / timeMs : 1.0;
            results.add(new BenchmarkResult(threads, timeMs, speedup));
        }

        return results;
    }
}
