package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Agence;
import esprit.tn.benoyunesilyes4cce10.domain.Equipement;
import esprit.tn.benoyunesilyes4cce10.domain.Vehicule;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IAgenceRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IEquipementRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IVehiculeRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.VehiculeDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    @Override
    @Transactional
    public VehiculeDto add(VehiculeDto dto) {
        Vehicule vehicule = new Vehicule();
        DtoMapper.copyFields(dto, vehicule);
        if (dto.getAgenceId() != null) {
            vehicule.setAgence(findAgence(dto.getAgenceId()));
        }
        applyEquipements(dto.getEquipementIds(), vehicule);
        return DtoMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> getAll() {
        return vehiculeRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDto getById(Long id) {
        return DtoMapper.toDto(findVehicule(id));
    }

    @Override
    @Transactional
    public VehiculeDto update(VehiculeDto dto) {
        if (dto.getIdVehicule() == null) {
            throw new IllegalArgumentException("idVehicule est obligatoire pour la mise à jour");
        }
        Vehicule existing = findVehicule(dto.getIdVehicule());
        DtoMapper.copyFields(dto, existing);
        if (dto.getAgenceId() != null) {
            existing.setAgence(findAgence(dto.getAgenceId()));
        }
        if (dto.getEquipementIds() != null) {
            for (Equipement eq : new HashSet<>(existing.getEquipements())) {
                existing.removeEquipement(eq);
            }
            applyEquipements(dto.getEquipementIds(), existing);
        }
        return DtoMapper.toDto(vehiculeRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VehiculeDto assignAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = findVehicule(idVehicule);
        Agence agence = findAgence(idAgence);
        vehicule.setAgence(agence);
        return DtoMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDto assignEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findVehicule(idVehicule);
        Equipement equipement = findEquipement(idEquipement);
        vehicule.addEquipement(equipement);
        return DtoMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDto unassignEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findVehicule(idVehicule);
        Equipement equipement = findEquipement(idEquipement);
        vehicule.removeEquipement(equipement);
        return DtoMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDto addAndAssignAgence(VehiculeDto dto, Long idAgence) {
        Agence agence = findAgence(idAgence);
        Vehicule vehicule = new Vehicule();
        DtoMapper.copyFields(dto, vehicule);
        vehicule.setAgence(agence);
        applyEquipements(dto.getEquipementIds(), vehicule);
        return DtoMapper.toDto(vehiculeRepository.save(vehicule));
    }

    private void applyEquipements(Set<Long> equipementIds, Vehicule vehicule) {
        if (equipementIds == null) {
            return;
        }
        for (Long idEquipement : equipementIds) {
            vehicule.addEquipement(findEquipement(idEquipement));
        }
    }

    private Vehicule findVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence findAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private Equipement findEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
