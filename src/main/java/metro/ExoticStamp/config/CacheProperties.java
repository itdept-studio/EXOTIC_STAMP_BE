package metro.ExoticStamp.config;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@ConfigurationProperties(prefix = "cache")
@Component
@Data
public class CacheProperties {

    @NotNull
    @DurationMin(seconds = 1)
    private Duration userTtl     = Duration.ofMinutes(30);   // Set default value in code, no need to declare yml
    private Duration salesTtl    = Duration.ofMinutes(10);
    private Duration bookingTtl  = Duration.ofMinutes(10);
    private Duration customerTtl = Duration.ofMinutes(10);

    @NotNull
    @DurationMin(seconds = 30)  // realtime không được dưới 30s
    @DurationMax(seconds = 120) // và không được quá 120s
    private Duration realtimeTtl = Duration.ofSeconds(70);   // đặc thù realtime module

    private Duration refreshTokenTtl = Duration.ofDays(7);

    /**
     * private Duration userTtl; // No default, have to declare in yml
     * In this case, we combine default value in code + override by yml
    */
}