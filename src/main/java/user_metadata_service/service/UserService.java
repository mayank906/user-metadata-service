package user_metadata_service.service;

import user_metadata_service.entity.User;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import user_metadata_service.repository.IUserRepository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class UserService {

    private final IUserRepository userRepository;
    private final Counter totalRequests;
    private final Counter successCount;
    private final Counter failureCount;
    private final Timer requestLatency;

    @Autowired
    public UserService(IUserRepository userRepository, MeterRegistry meterRegistry) {
        this.userRepository = userRepository;
        this.totalRequests = meterRegistry.counter("user_service_total_requests");
        this.successCount = meterRegistry.counter("user_service_success_count");
        this.failureCount = meterRegistry.counter("user_service_failure_count");
        this.requestLatency = meterRegistry.timer("user_service_request_latency_ms");
    }

    @Retry(name = "userServiceRetry", fallbackMethod = "saveFallback")
    @CircuitBreaker(name = "userServiceCircuitBreaker", fallbackMethod = "saveFallback")
    public User createUser(User user) {
        totalRequests.increment();
        long start = System.currentTimeMillis();
        try {
            // Idempotency check
            if (userRepository.existsById(user.getUserId())) {
                User existing = userRepository.findById(user.getUserId()).get();
                successCount.increment();
                requestLatency.record(System.currentTimeMillis() - start, TimeUnit.MILLISECONDS);
                return existing;
            }
            user.setCreatedAt(LocalDateTime.now());
            User saved = userRepository.save(user);
            successCount.increment();
            requestLatency.record(System.currentTimeMillis() - start, TimeUnit.MILLISECONDS);
            log.info("RequestID={}, Latency={}ms, Status=SUCCESS", UUID.randomUUID(), System.currentTimeMillis() - start);
            return saved;
        } catch (Exception e) {
            failureCount.increment();
            requestLatency.record(System.currentTimeMillis() - start, TimeUnit.MILLISECONDS);
            log.error("RequestID={}, Latency={}ms, Error={}", UUID.randomUUID(), System.currentTimeMillis() - start, e.getMessage());
            throw e;
        }
    }

    public User getUser(String id) {
        totalRequests.increment();
        long start = System.currentTimeMillis();
        try {
            User found = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            successCount.increment();
            requestLatency.record(System.currentTimeMillis() - start, TimeUnit.MILLISECONDS);
            log.info("RequestID={}, Latency={}ms, Status=SUCCESS", UUID.randomUUID(), System.currentTimeMillis() - start);
            return found;
        } catch (Exception e) {
            failureCount.increment();
            requestLatency.record(System.currentTimeMillis() - start, TimeUnit.MILLISECONDS);
            log.error("RequestID={}, Latency={}ms, Error={}", UUID.randomUUID(), System.currentTimeMillis() - start, e.getMessage());
            throw e;
        }
    }

    // Fallback method
    public User saveFallback(User user, Throwable t) {
        log.error("RequestID={}, Fallback triggered due to: {}", UUID.randomUUID(), t.getMessage());
        throw new RuntimeException("DB unavailable, please retry later");
    }
}