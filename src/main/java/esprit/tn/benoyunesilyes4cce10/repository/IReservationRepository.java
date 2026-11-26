package esprit.tn.benoyunesilyes4cce10.repository;

import esprit.tn.benoyunesilyes4cce10.domain.Reservation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClient_Email(String clientEmail);
}
