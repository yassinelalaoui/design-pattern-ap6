package ma.glsid.ap6.aspect;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class CacheAspect {
    private static final Map<Object, Map<String, Entry>> CACHE = new WeakHashMap<>();
    private static final AtomicLong HITS = new AtomicLong();
    private static final AtomicLong MISSES = new AtomicLong();

    private static final class Entry {
        final long revision;
        final Object value;
        Entry(long revision, Object value) { this.revision = revision; this.value = value; }
    }

    @Around("execution(@ma.glsid.ap6.aspect.Cachable * *(..))")
    public Object cache(ProceedingJoinPoint point) throws Throwable {
        Object target = point.getTarget();
        if (!(target instanceof Versioned) || point.getArgs().length != 0) {
            throw new IllegalStateException("@Cachable exige une méthode sans argument sur un objet Versioned");
        }
        synchronized (target) {
            long revision = ((Versioned) target).getRevision();
            String method = point.getSignature().toLongString();
            synchronized (CACHE) {
                Map<String, Entry> entries = CACHE.get(target);
                Entry entry = entries == null ? null : entries.get(method);
                if (entry != null && entry.revision == revision) {
                    HITS.incrementAndGet();
                    return entry.value;
                }
            }
            Object value = point.proceed();
            synchronized (CACHE) {
                CACHE.computeIfAbsent(target, key -> new HashMap<>()).put(method, new Entry(revision, value));
            }
            MISSES.incrementAndGet();
            return value;
        }
    }

    public static void clear() {
        synchronized (CACHE) { CACHE.clear(); }
        HITS.set(0);
        MISSES.set(0);
    }

    public static long getHits() { return HITS.get(); }
    public static long getMisses() { return MISSES.get(); }
}
