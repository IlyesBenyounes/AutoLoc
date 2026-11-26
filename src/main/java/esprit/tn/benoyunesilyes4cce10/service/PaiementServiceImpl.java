package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Contrat;
import esprit.tn.benoyunesilyes4cce10.domain.Paiement;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IContratRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IPaiementRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.PaiementDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {

    private final IPaiementRepository paiementRepository;
    private final IContratRepository contratRepository;

    @Override
    @Transactional
    public PaiementDto add(PaiementDto dto) {
        if (dto.getContratId() == null) {
            throw new IllegalArgumentException("contratId est obligatoire");
        }
        Paiement paiement = new Paiement();
        DtoMapper.copyFields(dto, paiement);
        paiement.setContrat(findContrat(dto.getContratId()));
        return DtoMapper.toDto(paiementRepository.save(paiement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementDto> getAll() {
        return paiementRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaiementDto getById(Long id) {
        return DtoMapper.toDto(findPaiement(id));
    }

    @Override
    @Transactional
    public PaiementDto update(PaiementDto dto) {
        if (dto.getIdPaiement() == null) {
            throw new IllegalArgumentException("idPaiement est obligatoire pour la mise à jour");
        }
        Paiement existing = findPaiement(dto.getIdPaiement());
        DtoMapper.copyFields(dto, existing);
        if (dto.getContratId() != null) {
            existing.setContrat(findContrat(dto.getContratId()));
        }
        return DtoMapper.toDto(paiementRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!paiementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paiement", id);
        }
        paiementRepository.deleteById(id);
    }

    private Paiement findPaiement(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
    }

    private Contrat findContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }
}
