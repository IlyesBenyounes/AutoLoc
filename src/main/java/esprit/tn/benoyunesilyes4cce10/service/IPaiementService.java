package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.web.dto.PaiementDto;
import java.util.List;

public interface IPaiementService {
    PaiementDto add(PaiementDto paiement);
    List<PaiementDto> getAll();
    PaiementDto getById(Long id);
    PaiementDto update(PaiementDto paiement);
    void delete(Long id);
}
