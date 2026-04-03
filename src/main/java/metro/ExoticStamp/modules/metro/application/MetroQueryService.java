package metro.ExoticStamp.modules.metro.application;

import lombok.RequiredArgsConstructor;
import metro.ExoticStamp.modules.metro.application.mapper.MetroAppMapper;
import metro.ExoticStamp.modules.metro.domain.exception.LineNotFoundException;
import metro.ExoticStamp.modules.metro.domain.exception.StationInactiveException;
import metro.ExoticStamp.modules.metro.domain.exception.StationNotFoundException;
import metro.ExoticStamp.modules.metro.domain.model.Line;
import metro.ExoticStamp.modules.metro.domain.model.Station;
import metro.ExoticStamp.modules.metro.domain.repository.LineRepository;
import metro.ExoticStamp.modules.metro.domain.repository.StationRepository;
import metro.ExoticStamp.modules.metro.infrastructure.cache.StationScanCacheRepository;
import metro.ExoticStamp.modules.metro.presentation.dto.response.LineResponse;
import metro.ExoticStamp.modules.metro.presentation.dto.response.StationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MetroQueryService {

    private final LineRepository lineRepository;
    private final StationRepository stationRepository;
    private final StationScanCacheRepository stationScanCacheRepository;
    private final MetroAppMapper mapper;

    public List<LineResponse> getAllLines(boolean activeOnly) {
        List<Line> lines = activeOnly
                ? lineRepository.findAllByIsActive(true)
                : lineRepository.findAll();
        return lines.stream().map(mapper::toLineResponse).toList();
    }

    public LineResponse getLineById(Integer lineId) {
        Line line = lineRepository.findById(lineId)
                .orElseThrow(() -> new LineNotFoundException(lineId));
        return mapper.toLineResponse(line);
    }

    public List<StationResponse> getStationsByLine(Integer lineId, boolean activeOnly) {
        lineRepository.findById(lineId).orElseThrow(() -> new LineNotFoundException(lineId));
        List<Station> stations = activeOnly
                ? stationRepository.findAllByLineIdAndIsActive(lineId, true)
                : stationRepository.findAllByLineId(lineId);
        return stations.stream().map(mapper::toStationResponse).toList();
    }

    public StationResponse resolveStationByNfc(String nfcTagId) {
        StationResponse cached = stationScanCacheRepository.getByNfcTagId(nfcTagId).orElse(null);
        if (cached != null) {
            if (!cached.isActive()) throw new StationInactiveException(cached.getId());
            return cached;
        }

        Station station = stationRepository.findByNfcTagId(nfcTagId)
                .orElseThrow(() -> new StationNotFoundException("nfcTagId", nfcTagId));
        if (!Boolean.TRUE.equals(station.getIsActive())) throw new StationInactiveException(station.getId());

        StationResponse res = mapper.toStationResponse(station);
        stationScanCacheRepository.putByNfcTagId(nfcTagId, res);
        return res;
    }

    public StationResponse resolveStationByQr(String qrCodeToken) {
        StationResponse cached = stationScanCacheRepository.getByQrCodeToken(qrCodeToken).orElse(null);
        if (cached != null) {
            if (!cached.isActive()) throw new StationInactiveException(cached.getId());
            return cached;
        }

        Station station = stationRepository.findByQrCodeToken(qrCodeToken)
                .orElseThrow(() -> new StationNotFoundException("qrCodeToken", qrCodeToken));
        if (!Boolean.TRUE.equals(station.getIsActive())) throw new StationInactiveException(station.getId());

        StationResponse res = mapper.toStationResponse(station);
        stationScanCacheRepository.putByQrCodeToken(qrCodeToken, res);
        return res;
    }
}

