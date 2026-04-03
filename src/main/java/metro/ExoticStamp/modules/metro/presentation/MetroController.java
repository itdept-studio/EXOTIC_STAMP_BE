package metro.ExoticStamp.modules.metro.presentation;

import lombok.RequiredArgsConstructor;
import metro.ExoticStamp.common.response.ApiResponse;
import metro.ExoticStamp.modules.metro.application.MetroQueryService;
import metro.ExoticStamp.modules.metro.presentation.dto.response.LineResponse;
import metro.ExoticStamp.modules.metro.presentation.dto.response.StationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/metro")
@RequiredArgsConstructor
public class MetroController {

    private final MetroQueryService queryService;

    @GetMapping("/lines")
    public ResponseEntity<ApiResponse<List<LineResponse>>> getAllLines(
            @RequestParam(defaultValue = "true") boolean activeOnly
    ) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getAllLines(activeOnly)));
    }

    @GetMapping("/lines/{lineId}")
    public ResponseEntity<ApiResponse<LineResponse>> getLineById(@PathVariable Integer lineId) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getLineById(lineId)));
    }

    @GetMapping("/lines/{lineId}/stations")
    public ResponseEntity<ApiResponse<List<StationResponse>>> getStationsByLine(
            @PathVariable Integer lineId,
            @RequestParam(defaultValue = "true") boolean activeOnly
    ) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.getStationsByLine(lineId, activeOnly)));
    }

    @GetMapping("/stations/scan/nfc/{nfcTagId}")
    public ResponseEntity<ApiResponse<StationResponse>> resolveStationByNfc(@PathVariable String nfcTagId) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.resolveStationByNfc(nfcTagId)));
    }

    @GetMapping("/stations/scan/qr/{qrCodeToken}")
    public ResponseEntity<ApiResponse<StationResponse>> resolveStationByQr(@PathVariable String qrCodeToken) {
        return ResponseEntity.ok(ApiResponse.ok(queryService.resolveStationByQr(qrCodeToken)));
    }
}

