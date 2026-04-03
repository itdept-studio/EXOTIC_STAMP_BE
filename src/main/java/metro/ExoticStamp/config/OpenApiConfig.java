package metro.ExoticStamp.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;

@OpenAPIDefinition(
        tags = {
                @Tag(
                        name = "Auth",
                        description = "Authentication APIs"
                ),
                @Tag(
                        name = "User",
                        description = "Manage user through out this API, where we can manage role, remove user"
                ),
                @Tag(
                        name = "Realtime",
                        description = "Call API from third-party EZS to serving realtime for report"
                ),
                @Tag(
                        name = "App",
                        description = "Application-level APIs for configuration, health checks, and system metadata"
                ),
                @Tag(
                        name = "Booking",
                        description = "APIs for managing bookings, reservations, scheduling, and booking status"
                ),
                @Tag(
                        name = "Customer",
                        description = "APIs for managing customer profiles, customer information, and customer-related data"
                ),
                @Tag(
                        name = "Sale",
                        description = "APIs for handling sales operations, orders, transactions, and payment-related data"
                ),
                @Tag(
                        name = "Service",
                        description = "APIs for managing services, service catalogs, pricing, and service availability"
                )
        },
        info = @Info(
                title = "Open API MetricsX",
                version = "2.0",
                description = "Open API document for MetricsX, used for reporting metrics and statistics for FB Network",
                contact = @Contact(
                        name = "MetricsX",
                        email = "itdept.fbnetwork@gmail.com",
                        url = "https://www.linkedin.com/in/d%C5%A9ng-l%C3%AA-v%C4%83n-7a48a6259/"
                ),
                license = @License(
                        name = "Apache 2.0 License",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                ),
                termsOfService = "https://www.termsfeed.com/live/de90fe36-021f-4bef-92df-c1130e800ef2"
        ),
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "Local Server"
                ),
                @Server(
                        url = "https://backend.facewashfox.com",
                        description = "Production Server"
                )
        },
        security = {
                @SecurityRequirement(
                        name = "Bearer Authentication"
                )
        }
)
@SecurityScheme(
        name = "Bearer Authentication",
        description = "JWT Authorization header using the Bearer scheme",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT"
)
public class OpenApiConfig {
}