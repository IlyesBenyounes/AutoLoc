package esprit.tn.benoyunesilyes4cce10.web.dto;

import esprit.tn.benoyunesilyes4cce10.domain.CategorieVehicule;
import esprit.tn.benoyunesilyes4cce10.domain.StatutVehicule;
import java.math.BigDecimal;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDto {
    private Long idVehicule;
    private String immatriculation;
    private String marque;
    private String modele;
    private CategorieVehicule categorie;
    private BigDecimal tarifJournalier;
    private StatutVehicule statut;
    private Long agenceId;
    private Set<Long> equipementIds;
}
