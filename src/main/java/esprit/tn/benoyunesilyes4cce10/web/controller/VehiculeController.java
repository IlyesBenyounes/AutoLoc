package esprit.tn.benoyunesilyes4cce10.web.controller;

import esprit.tn.benoyunesilyes4cce10.service.IVehiculeService;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion du parc de véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un vehicule")
    public VehiculeDto add(@RequestBody VehiculeDto vehicule) {
        return vehiculeService.add(vehicule);
    }

    @GetMapping
    @Operation(summary = "Lister les vehicules")
    public List<VehiculeDto> getAll() {
        return vehiculeService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un vehicule")
    public VehiculeDto getById(@PathVariable Long id) {
        return vehiculeService.getById(id);
    }

    @PutMapping
    @Operation(summary = "Modifier un vehicule")
    public VehiculeDto update(@RequestBody VehiculeDto vehicule) {
        return vehiculeService.update(vehicule);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un vehicule par identifiant")
    public VehiculeDto updateById(@PathVariable Long id, @RequestBody VehiculeDto vehicule) {
        vehicule.setIdVehicule(id);
        return vehiculeService.update(vehicule);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un vehicule")
    public void delete(@PathVariable Long id) {
        vehiculeService.delete(id);
    }

    @PutMapping("/{idVehicule}/agence/{idAgence}")
    @Operation(summary = "Affecter un vehicule à une agence")
    public VehiculeDto assignAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return vehiculeService.assignAgence(idVehicule, idAgence);
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    @Operation(summary = "Affecter un equipement à un vehicule")
    public VehiculeDto assignEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.assignEquipement(idVehicule, idEquipement);
    }

    @DeleteMapping("/{idVehicule}/equipements/{idEquipement}")
    @Operation(summary = "Retirer un equipement d'un vehicule")
    public VehiculeDto unassignEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeService.unassignEquipement(idVehicule, idEquipement);
    }

    @PostMapping("/agence/{idAgence}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un vehicule avec ses equipements et l'affecter à une agence")
    public VehiculeDto addAndAssignAgence(@RequestBody VehiculeDto vehicule, @PathVariable Long idAgence) {
        return vehiculeService.addAndAssignAgence(vehicule, idAgence);
    }
}
