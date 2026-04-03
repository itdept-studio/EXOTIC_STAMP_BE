package metro.ExoticStamp.modules.metro.domain.repository;

import metro.ExoticStamp.modules.metro.domain.model.Station;

import java.util.List;
import java.util.Optional;

public interface StationRepository {

    List<Station> findAllByLineId(Integer lineId);

    List<Station> findAllByLineIdAndIsActive(Integer lineId, boolean active);

    Optional<Station> findByNfcTagId(String nfcTagId);

    Optional<Station> findByQrCodeToken(String qrCodeToken);
}

