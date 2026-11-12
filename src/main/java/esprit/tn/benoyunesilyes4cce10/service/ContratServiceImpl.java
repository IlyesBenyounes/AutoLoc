package esprit.tn.benoyunesilyes4cce10.service;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import esprit.tn.benoyunesilyes4cce10.domain.Contrat;
import esprit.tn.benoyunesilyes4cce10.domain.Paiement;
import esprit.tn.benoyunesilyes4cce10.domain.Reservation;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IContratRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IReservationRepository;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;

    @Override
    public Contrat add(Contrat contrat) {
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Contrat addWithPayments(Contrat contrat) {
        if (contrat.getReservation() == null || contrat.getReservation().getIdReservation() == null) {
            throw new IllegalArgumentException("La réservation est obligatoire");
        }
        Long idReservation = contrat.getReservation().getIdReservation();
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));
        contrat.setReservation(reservation);

        Contrat saved = contratRepository.save(contrat);

        BigDecimal somme = BigDecimal.ZERO;
        for (Paiement paiement : saved.getPaiements()) {
            if (paiement.getMontant() == null) {
                throw new IllegalArgumentException("Chaque paiement doit avoir un montant");
            }
            somme = somme.add(paiement.getMontant());
        }
        if (saved.getMontantTotal() == null || somme.compareTo(saved.getMontantTotal()) != 0) {
            throw new IllegalStateException(
                    "Somme des paiements (" + somme + ") différente du montant total ("
                            + saved.getMontantTotal() + "). Transaction annulée.");
        }
        return saved;
    }

    @Override
    public List<Contrat> getAll() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat getById(Long id) {
        return contratRepository.findById(id).orElse(null);
    }

    @Override
    public Contrat update(Contrat contrat) {
        return contratRepository.save(contrat);
    }

    @Override
    public void delete(Long id) {
        contratRepository.deleteById(id);
    }
}
