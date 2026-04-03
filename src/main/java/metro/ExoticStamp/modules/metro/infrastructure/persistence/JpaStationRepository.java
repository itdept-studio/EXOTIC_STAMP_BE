package metro.ExoticStamp.modules.metro.infrastructure.persistence;

import metro.ExoticStamp.modules.metro.domain.model.Station;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaStationRepository extends JpaRepository<Station, Integer> {

    List<Station> findAllByLineIdOrderBySequenceAsc(Integer lineId);

    List<Station> findAllByLineIdAndIsActiveOrderBySequenceAsc(Integer lineId, boolean isActive);

    Optional<Station> findByNfcTagId(String nfcTagId);

    Optional<Station> findByQrCodeToken(String qrCodeToken);
}

