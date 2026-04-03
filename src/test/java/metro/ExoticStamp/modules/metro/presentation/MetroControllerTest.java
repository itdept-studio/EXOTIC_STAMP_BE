package metro.ExoticStamp.modules.metro.presentation;

import metro.ExoticStamp.modules.auth.infrastructure.jwt.JwtProvider;
import metro.ExoticStamp.modules.auth.infrastructure.security.CustomAccessDeniedHandler;
import metro.ExoticStamp.modules.auth.infrastructure.security.CustomAuthEntryPoint;
import metro.ExoticStamp.modules.auth.infrastructure.security.UserDetailsServiceImpl;
import metro.ExoticStamp.modules.metro.application.MetroQueryService;
import metro.ExoticStamp.modules.metro.presentation.dto.response.StationResponse;
import metro.ExoticStamp.modules.rbac.application.RoleQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MetroController.class)
class MetroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MetroQueryService queryService;

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @MockBean
    private RoleQueryService roleQueryService;

    @MockBean
    private CustomAuthEntryPoint authEntryPoint;

    @MockBean
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Test
    @WithMockUser
    void resolveStationByNfc_smoke200() throws Exception {
        StationResponse res = StationResponse.builder()
                .id(1)
                .code("S1")
                .name("Central")
                .isActive(true)
                .build();
        when(queryService.resolveStationByNfc("NFC_1")).thenReturn(res);

        mockMvc.perform(get("/api/v1/metro/stations/scan/nfc/NFC_1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Central"));
    }

    @Test
    @WithMockUser
    void resolveStationByQr_smoke200() throws Exception {
        StationResponse res = StationResponse.builder()
                .id(2)
                .code("S2")
                .name("Airport")
                .isActive(true)
                .build();
        when(queryService.resolveStationByQr("QR_2")).thenReturn(res);

        mockMvc.perform(get("/api/v1/metro/stations/scan/qr/QR_2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.name").value("Airport"));
    }
}

