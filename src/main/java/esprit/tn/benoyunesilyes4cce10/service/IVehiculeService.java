package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeDto;
import java.util.List;

public interface IVehiculeService {
    VehiculeDto add(VehiculeDto vehicule);
    List<VehiculeDto> getAll();
    VehiculeDto getById(Long id);
    VehiculeDto update(VehiculeDto vehicule);
    void delete(Long id);

    VehiculeDto assignAgence(Long idVehicule, Long idAgence);
    VehiculeDto assignEquipement(Long idVehicule, Long idEquipement);
    VehiculeDto unassignEquipement(Long idVehicule, Long idEquipement);
    VehiculeDto addAndAssignAgence(VehiculeDto vehicule, Long idAgence);
}
