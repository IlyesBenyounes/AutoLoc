package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.web.dto.ReservationDto;
import java.util.List;

public interface IReservationService {
    ReservationDto add(ReservationDto reservation);
    List<ReservationDto> getAll();
    ReservationDto getById(Long id);
    ReservationDto update(ReservationDto reservation);
    void delete(Long id);
    List<ReservationDto> getByClientEmail(String email);
}
