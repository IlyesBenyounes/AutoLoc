package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Client;
import esprit.tn.benoyunesilyes4cce10.domain.Reservation;
import esprit.tn.benoyunesilyes4cce10.domain.Vehicule;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IClientRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IReservationRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IVehiculeRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.ReservationDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;

    @Override
    @Transactional
    public ReservationDto add(ReservationDto dto) {
        if (dto.getVehiculeId() == null) {
            throw new IllegalArgumentException("vehiculeId est obligatoire");
        }
        if (dto.getClientId() == null) {
            throw new IllegalArgumentException("clientId est obligatoire");
        }
        Reservation reservation = new Reservation();
        DtoMapper.copyFields(dto, reservation);
        reservation.setVehicule(findVehicule(dto.getVehiculeId()));
        reservation.setClient(findClient(dto.getClientId()));
        return DtoMapper.toDto(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto> getAll() {
        return reservationRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDto getById(Long id) {
        return DtoMapper.toDto(findReservation(id));
    }

    @Override
    @Transactional
    public ReservationDto update(ReservationDto dto) {
        if (dto.getIdReservation() == null) {
            throw new IllegalArgumentException("idReservation est obligatoire pour la mise à jour");
        }
        Reservation existing = findReservation(dto.getIdReservation());
        DtoMapper.copyFields(dto, existing);
        if (dto.getVehiculeId() != null) {
            existing.setVehicule(findVehicule(dto.getVehiculeId()));
        }
        if (dto.getClientId() != null) {
            existing.setClient(findClient(dto.getClientId()));
        }
        return DtoMapper.toDto(reservationRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto> getByClientEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'email du client est obligatoire");
        }
        return reservationRepository.findByClient_Email(email).stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    private Reservation findReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Vehicule findVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
