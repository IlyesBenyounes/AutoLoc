package esprit.tn.benoyunesilyes4cce10.web.mapper;

import esprit.tn.benoyunesilyes4cce10.domain.Equipement;
import esprit.tn.benoyunesilyes4cce10.domain.Vehicule;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeRequestDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeResponseDTO;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeResumeDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {


    @Mapping(source = "idVehicule", target = "id")
    @Mapping(source = "agence.nom", target = "agenceNom")
    @Mapping(source = "equipements", target = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);


    @Mapping(source = "idVehicule", target = "id")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);


    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);


    default String toLibelle(Equipement equipement) {
        return equipement.getLibelle();
    }
}

