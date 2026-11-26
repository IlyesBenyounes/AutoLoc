package esprit.tn.benoyunesilyes4cce10.web.controller;

import esprit.tn.benoyunesilyes4cce10.domain.CategorieVehicule;
import esprit.tn.benoyunesilyes4cce10.domain.StatutVehicule;
import esprit.tn.benoyunesilyes4cce10.service.IVehiculeService;
import esprit.tn.benoyunesilyes4cce10.web.dto.NbVehiculesAgenceDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeRequestDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeResponseDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeResumeDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "TP DTO Vehicule avec MapStruct, Keywords, jointures et validation")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    @Operation(summary = "Lister les véhicules (format résumé)")
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un véhicule détaillé par ID")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Créer un véhicule (avec validation)")
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.create(dto));
    }

    // ---- Étape 6 : Keywords (K1 à K10) ----

    @GetMapping("/recherche/marque/{marque}")
    @Operation(summary = "K1 — Véhicules d'une marque")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeService.findByMarque(marque);
    }

    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    @Operation(summary = "K2 — Véhicules d'une catégorie et d'un statut")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(
            @PathVariable CategorieVehicule categorie,
            @PathVariable StatutVehicule statut) {
        return vehiculeService.findByCategorieAndStatut(categorie, statut);
    }

    @GetMapping("/recherche/tarif/{min}/{max}")
    @Operation(summary = "K3 — Véhicules par tarif entre min et max, triés croissant")
    public List<VehiculeResumeDTO> findByTarifBetween(
            @PathVariable BigDecimal min,
            @PathVariable BigDecimal max) {
        return vehiculeService.findByTarifBetween(min, max);
    }

    @GetMapping("/recherche/modele/{motCle}")
    @Operation(summary = "K4 — Modèle contenant un mot-clé (insensible à la casse)")
    public List<VehiculeResumeDTO> findByModeleContaining(@PathVariable String motCle) {
        return vehiculeService.findByModeleContaining(motCle);
    }

    @GetMapping("/recherche/categories/{categories}")
    @Operation(summary = "K5 — Véhicules appartenant à une liste de catégories")
    public List<VehiculeResumeDTO> findByCategorieIn(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeService.findByCategorieIn(categories);
    }

    @GetMapping("/recherche/existe/{immatriculation}")
    @Operation(summary = "K6 — Vérifier si une immatriculation existe déjà")
    public boolean existsByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeService.existsByImmatriculation(immatriculation);
    }

    @GetMapping("/recherche/statut/{statut}/count")
    @Operation(summary = "K7 — Nombre de véhicules dans un statut")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return vehiculeService.countByStatut(statut);
    }

    @GetMapping("/recherche/moins-chers")
    @Operation(summary = "K8 — Les 3 véhicules les moins chers")
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeService.findTop3MoinsChers();
    }

    @GetMapping("/recherche/agence/{agenceId}")
    @Operation(summary = "K9 — Véhicules d'une agence")
    public List<VehiculeResumeDTO> findByAgenceId(@PathVariable Long agenceId) {
        return vehiculeService.findByAgenceId(agenceId);
    }

    @GetMapping("/recherche/sans-agence")
    @Operation(summary = "K10 — Véhicules sans agence")
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeService.findSansAgence();
    }

    // ---- Étape 7 : Jointures JPQL (J1 à J8) ----

    @GetMapping("/ville/{ville}")
    @Operation(summary = "J1 — Véhicules des agences d'une ville")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return vehiculeService.findByVilleAgence(ville);
    }

    @GetMapping("/equipement/{libelle}")
    @Operation(summary = "J2 — Véhicules possédant un équipement donné")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeService.findByEquipement(libelle);
    }

    @GetMapping("/equipements/min/{n}")
    @Operation(summary = "J3 — Véhicules possédant au moins N équipements")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return vehiculeService.findAvecAuMoinsNEquipements(n);
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "J4 — Véhicules déjà réservés par un client")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return vehiculeService.findReservesParClient(clientId);
    }

    @GetMapping("/jamais-reserves")
    @Operation(summary = "J5 — Véhicules jamais réservés")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeService.findJamaisReserves();
    }

    @GetMapping("/maintenance/{date}")
    @Operation(summary = "J6 — Véhicules en maintenance à une date")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(@PathVariable LocalDate date) {
        return vehiculeService.findEnMaintenanceLe(date);
    }

    @GetMapping("/{id}/avec-equipements")
    @Operation(summary = "J7 — Véhicule avec son agence et ses équipements en une seule requête")
    public VehiculeResponseDTO findByIdAvecEquipements(@PathVariable Long id) {
        return vehiculeService.findByIdAvecEquipements(id);
    }

    @GetMapping("/stats/par-agence")
    @Operation(summary = "J8 — Nombre de véhicules par agence")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return vehiculeService.compterParAgence();
    }
}
