package esprit.tn.benoyunesilyes4cce10;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import esprit.tn.benoyunesilyes4cce10.domain.*;
import esprit.tn.benoyunesilyes4cce10.exception.GlobalExceptionHandler;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.*;
import esprit.tn.benoyunesilyes4cce10.service.*;
import esprit.tn.benoyunesilyes4cce10.web.controller.AgenceController;
import esprit.tn.benoyunesilyes4cce10.web.controller.VehiculeController;
import esprit.tn.benoyunesilyes4cce10.web.dto.*;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class DtoAndServiceTests {

    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    @InjectMocks
    private ContratServiceImpl contratService;

    @Test
    void dtoMapperMapsAllEntitiesWithoutCycles() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Tunis Centre");

        Equipement gps = new Equipement();
        gps.setIdEquipement(10L);
        gps.setLibelle("GPS");

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(2L);
        vehicule.setImmatriculation("123 TUN 4567");
        vehicule.setMarque("Peugeot");
        vehicule.setModele("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("85.50"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        vehicule.addEquipement(gps);

        VehiculeDto vehiculeDto = DtoMapper.toDto(vehicule);
        assertEquals(2L, vehiculeDto.getIdVehicule());
        assertEquals(1L, vehiculeDto.getAgenceId());
        assertEquals(Set.of(10L), vehiculeDto.getEquipementIds());

        Client client = new Client();
        client.setIdClient(3L);
        client.setNom("Ben Younes");

        Reservation reservation = new Reservation();
        reservation.setIdReservation(4L);
        reservation.setVehicule(vehicule);
        reservation.setClient(client);
        reservation.setStatut(StatutReservation.CONFIRMEE);

        ReservationDto reservationDto = DtoMapper.toDto(reservation);
        assertEquals(2L, reservationDto.getVehiculeId());
        assertEquals(3L, reservationDto.getClientId());

        Contrat contrat = new Contrat();
        contrat.setIdContrat(5L);
        contrat.setMontantTotal(new BigDecimal("200.00"));
        contrat.setValide(true);
        contrat.setReservation(reservation);

        Paiement paiement = new Paiement();
        paiement.setIdPaiement(6L);
        paiement.setMontant(new BigDecimal("200.00"));
        paiement.setModePaiement(ModePaiement.CARTE);
        contrat.addPaiement(paiement);

        ContratDto contratDto = DtoMapper.toDto(contrat);
        assertEquals(4L, contratDto.getReservationId());
        assertEquals(1, contratDto.getPaiements().size());
        assertEquals(5L, contratDto.getPaiements().iterator().next().getContratId());
    }

    @Test
    void addVehiculeResolvesAgenceAndEquipements() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        Equipement eq = new Equipement();
        eq.setIdEquipement(1L);

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> {
            Vehicule saved = inv.getArgument(0);
            saved.setIdVehicule(99L);
            return saved;
        });

        VehiculeDto input = new VehiculeDto(
                null, "123 TUN 4567", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("85.5"), StatutVehicule.DISPONIBLE,
                1L, Set.of(1L)
        );

        VehiculeDto result = vehiculeService.add(input);

        assertEquals(99L, result.getIdVehicule());
        assertEquals(1L, result.getAgenceId());
        assertEquals(Set.of(1L), result.getEquipementIds());
    }

    @Test
    void addWithPaymentsRejectsMismatchedTotal() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));

        PaiementDto p1 = new PaiementDto(null, new BigDecimal("50.00"), LocalDate.now(), ModePaiement.CARTE, null);
        ContratDto contratDto = new ContratDto(null, LocalDate.now(), new BigDecimal("100.00"), true, 1L, Set.of(p1));

        assertThrows(IllegalStateException.class, () -> contratService.addWithPayments(contratDto));
    }

    @Test
    void vehiculeControllerReturnsJsonDtoAndHandlesNotFound() throws Exception {
        IVehiculeService mockService = mock(IVehiculeService.class);
        VehiculeDto dto = new VehiculeDto(
                1L, "123 TUN 4567", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("85.5"), StatutVehicule.DISPONIBLE,
                1L, Set.of(1L)
        );
        when(mockService.add(any(VehiculeDto.class))).thenReturn(dto);
        when(mockService.getById(999L)).thenThrow(new ResourceNotFoundException("Vehicule", 999L));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new VehiculeController(mockService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(post("/api/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"immatriculation\":\"123 TUN 4567\",\"marque\":\"Peugeot\",\"modele\":\"208\",\"categorie\":\"CITADINE\",\"tarifJournalier\":85.5,\"statut\":\"DISPONIBLE\",\"agenceId\":1,\"equipementIds\":[1]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehicule").value(1))
                .andExpect(jsonPath("$.agenceId").value(1))
                .andExpect(jsonPath("$.equipementIds[0]").value(1));

        mockMvc.perform(get("/api/vehicules/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void agenceControllerSearchEndpointsWork() throws Exception {
        IAgenceService mockAgenceService = mock(IAgenceService.class);
        AgenceDto agenceDto = new AgenceDto(1L, "Tunis Centre", "Tunis", "Av Habib Bourguiba", "71000000");
        when(mockAgenceService.getByNom("Tunis Centre")).thenReturn(agenceDto);
        when(mockAgenceService.getByVilleAndAdresse("tunis", "Av Habib Bourguiba"))
                .thenReturn(java.util.List.of(agenceDto));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new AgenceController(mockAgenceService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/agences/nom/Tunis Centre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Tunis Centre"));

        mockMvc.perform(get("/api/agences/recherche")
                        .param("ville", "tunis")
                        .param("adresse", "Av Habib Bourguiba"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ville").value("Tunis"));
    }
}

