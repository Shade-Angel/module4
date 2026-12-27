package academy.moodcover.benchmark;

import academy.moodcover.model.RenderConfig;
import academy.moodcover.render.Render;
import java.util.ArrayList;
import java.util.List;

public final class BenchmarkRunner {

    private BenchmarkRunner() {}

    public static List<BenchmarkResult> run(RenderConfig baseConfig, List<Integer> threadCounts) {
        Render.render(withThreads(baseConfig, 1));

        List<BenchmarkResult> results = new ArrayList<>();
        long baseTime = -1;

        for (int threads : threadCounts) {
            RenderConfig config = withThreads(baseConfig, threads);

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

    private static RenderConfig withThreads(RenderConfig base, int threads) {
        String pngThreads = base.output().replace(".png", "_" + threads + ".png");
        return new RenderConfig(
                base.width(),
                base.height(),
                base.iterations(),
                threads,
                base.seed(),
                pngThreads,
                base.functions(),
                base.palette(),
                base.preset());
    }
}
