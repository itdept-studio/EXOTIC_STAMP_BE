package metro.ExoticStamp.modules.metro.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import metro.ExoticStamp.modules.metro.domain.model.Station;
import metro.ExoticStamp.modules.metro.domain.repository.StationRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StationRepositoryAdapter implements StationRepository {

    private final JpaStationRepository jpaStationRepository;

    @Override
    public List<Station> findAllByLineId(Integer lineId) {
        return jpaStationRepository.findAllByLineIdOrderBySequenceAsc(lineId);
    }

    @Override
    public List<Station> findAllByLineIdAndIsActive(Integer lineId, boolean active) {
        return jpaStationRepository.findAllByLineIdAndIsActiveOrderBySequenceAsc(lineId, active);
    }

    @Override
    public Optional<Station> findByNfcTagId(String nfcTagId) {
        return jpaStationRepository.findByNfcTagId(nfcTagId);
    }

    @Override
    public Optional<Station> findByQrCodeToken(String qrCodeToken) {
        return jpaStationRepository.findByQrCodeToken(qrCodeToken);
    }
}

