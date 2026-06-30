package rj.kilicompat.util;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 中心线程池，区分 IO 与 CPU
 * 简化自 BiliTerminal util/CenterThreadPool.java
 */
public final class CenterThreadPool {

    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    private static final int CORE_POOL_SIZE = Math.max(2, Math.min(CPU_COUNT - 1, 4));
    private static final int MAX_POOL_SIZE = CPU_COUNT * 2 + 1;
    private static final long KEEP_ALIVE = 30L;

    private static final ThreadFactory FACTORY = new ThreadFactory() {
        private final AtomicInteger idx = new AtomicInteger(1);
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "kilicompat-worker-" + idx.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    };

    private static final ThreadPoolExecutor IO = new ThreadPoolExecutor(
            CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE, TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(128), FACTORY,
            new ThreadPoolExecutor.CallerRunsPolicy());

    private static final ThreadPoolExecutor CPU = new ThreadPoolExecutor(
            CORE_POOL_SIZE, CORE_POOL_SIZE, 0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>(64), FACTORY,
            new ThreadPoolExecutor.CallerRunsPolicy());

    private static final ConcurrentLinkedQueue<Runnable> TICK = new ConcurrentLinkedQueue<>();

    static {
        Executors.newSingleThreadScheduledExecutor(FACTORY).scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                Runnable r;
                while ((r = TICK.poll()) != null) {
                    try { r.run(); } catch (Throwable t) { t.printStackTrace(); }
                }
            }
        }, 0, 16, TimeUnit.MILLISECONDS);
    }

    private CenterThreadPool() {}

    /** 网络/IO 任务 */
    public static void run(Runnable r) { IO.execute(r); }

    /** CPU 任务 */
    public static void runOnCpu(Runnable r) { CPU.execute(r); }

    /** 主线程 tick（轮询） */
    public static void post(Runnable r) { TICK.offer(r); }

    public static void shutdown() {
        IO.shutdown();
        CPU.shutdown();
    }
}
