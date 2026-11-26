package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.CategorieVehicule;
import esprit.tn.benoyunesilyes4cce10.domain.StatutVehicule;
import esprit.tn.benoyunesilyes4cce10.web.dto.NbVehiculesAgenceDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeRequestDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeResponseDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeResumeDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    // K1 à K10
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleContaining(String motCle);

    List<VehiculeResumeDTO> findByCategorieIn(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3MoinsChers();

    List<VehiculeResumeDTO> findByAgenceId(Long agenceId);

    List<VehiculeResumeDTO> findSansAgence();

    // J1 à J8
    List<VehiculeResumeDTO> findByVilleAgence(String ville);

    List<VehiculeResumeDTO> findByEquipement(String libelle);

    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);

    List<VehiculeResumeDTO> findReservesParClient(Long clientId);

    List<VehiculeResumeDTO> findJamaisReserves();

    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);

    VehiculeResponseDTO findByIdAvecEquipements(Long id);

    List<NbVehiculesAgenceDTO> compterParAgence();
}
