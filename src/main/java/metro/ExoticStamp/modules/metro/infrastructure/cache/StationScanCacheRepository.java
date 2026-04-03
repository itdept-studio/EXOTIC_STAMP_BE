package metro.ExoticStamp.modules.metro.infrastructure.cache;

import lombok.extern.slf4j.Slf4j;
import metro.ExoticStamp.modules.metro.presentation.dto.response.StationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Slf4j
@Component
public class StationScanCacheRepository {

    private static final String NFC_PREFIX = "station:nfc:";
    private static final String QR_PREFIX = "station:qr:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final Duration ttl;

    public StationScanCacheRepository(
            RedisTemplate<String, Object> redisTemplate,
            @Value("${cache.ttl.metro.station-scan-seconds:300}") long stationScanTtlSeconds
    ) {
        this.redisTemplate = redisTemplate;
        this.ttl = Duration.ofSeconds(stationScanTtlSeconds);
    }

    public Optional<StationResponse> getByNfcTagId(String nfcTagId) {
        return get(NFC_PREFIX + nfcTagId);
    }

    public void putByNfcTagId(String nfcTagId, StationResponse value) {
        put(NFC_PREFIX + nfcTagId, value);
    }

    public Optional<StationResponse> getByQrCodeToken(String qrCodeToken) {
        return get(QR_PREFIX + qrCodeToken);
    }

    public void putByQrCodeToken(String qrCodeToken, StationResponse value) {
        put(QR_PREFIX + qrCodeToken, value);
    }

    private Optional<StationResponse> get(String key) {
        try {
            Object raw = redisTemplate.opsForValue().get(key);
            if (raw == null) return Optional.empty();
            return Optional.of((StationResponse) raw);
        } catch (Exception e) {
            log.warn("[MetroStationScanCache] get failed key={}: {}", key, e.getMessage());
            return Optional.empty();
        }
    }

    private void put(String key, StationResponse value) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
        } catch (Exception e) {
            log.warn("[MetroStationScanCache] put failed key={}: {}", key, e.getMessage());
        }
    }
}

