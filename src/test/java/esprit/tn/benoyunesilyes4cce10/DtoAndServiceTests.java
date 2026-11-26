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
import esprit.tn.benoyunesilyes4cce10.web.controller.ReservationController;
import esprit.tn.benoyunesilyes4cce10.web.controller.VehiculeController;
import esprit.tn.benoyunesilyes4cce10.web.dto.*;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import esprit.tn.benoyunesilyes4cce10.web.mapper.VehiculeMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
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
    private IContratRepository contratRepository;
    @Mock
    private IReservationRepository reservationRepository;

    private final VehiculeMapper vehiculeMapper = Mappers.getMapper(VehiculeMapper.class);

    @Test
    void vehiculeMapperMapsEntityAndRequestDtoCorrectly() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Tunis Centre");

        Equipement gps = new Equipement();
        gps.setIdEquipement(10L);
        gps.setLibelle("GPS");

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(2L);
        vehicule.setImmatriculation("120TU1001");
        vehicule.setMarque("Peugeot");
        vehicule.setModele("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("85.50"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        vehicule.addEquipement(gps);

        VehiculeResponseDTO responseDto = vehiculeMapper.toDto(vehicule);
        assertEquals(2L, responseDto.id());
        assertEquals("Tunis Centre", responseDto.agenceNom());
        assertEquals(List.of("GPS"), responseDto.equipements());

        VehiculeResumeDTO resumeDto = vehiculeMapper.toResumeDto(vehicule);
        assertEquals(2L, resumeDto.id());
        assertEquals("120TU1001", resumeDto.immatriculation());

        VehiculeRequestDTO requestDto = new VehiculeRequestDTO(
                "120TU1001", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("85.50"), 1L
        );
        Vehicule entity = vehiculeMapper.toEntity(requestDto);
        assertNull(entity.getIdVehicule());
        assertEquals(StatutVehicule.DISPONIBLE, entity.getStatut());
        assertNull(entity.getAgence());
    }

    @Test
    void createVehiculeChecksDuplicateAndResolvesAgence() {
        VehiculeServiceImpl vehiculeService = new VehiculeServiceImpl(vehiculeRepository, agenceRepository, vehiculeMapper);
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Tunis Centre");

        when(vehiculeRepository.existsByImmatriculation("120TU1001")).thenReturn(false);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> {
            Vehicule saved = inv.getArgument(0);
            saved.setIdVehicule(99L);
            return saved;
        });

        VehiculeRequestDTO input = new VehiculeRequestDTO(
                "120TU1001", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("85.5"), 1L
        );

        VehiculeResponseDTO result = vehiculeService.create(input);

        assertEquals(99L, result.id());
        assertEquals("Tunis Centre", result.agenceNom());
        assertEquals(StatutVehicule.DISPONIBLE, result.statut());

        when(vehiculeRepository.existsByImmatriculation("120TU1001")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> vehiculeService.create(input));
    }

    @Test
    void addWithPaymentsRejectsMismatchedTotal() {
        ContratServiceImpl contratService = new ContratServiceImpl(contratRepository, reservationRepository);
        Reservation reservation = new Reservation();
        reservation.setIdReservation(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(inv -> inv.getArgument(0));

        PaiementDto p1 = new PaiementDto(null, new BigDecimal("50.00"), LocalDate.now(), ModePaiement.CARTE, null);
        ContratDto contratDto = new ContratDto(null, LocalDate.now(), new BigDecimal("100.00"), true, 1L, Set.of(p1));

        assertThrows(IllegalStateException.class, () -> contratService.addWithPayments(contratDto));
    }

    @Test
    void vehiculeControllerValidationAndNotFoundWork() throws Exception {
        IVehiculeService mockService = mock(IVehiculeService.class);
        VehiculeResponseDTO dto = new VehiculeResponseDTO(
                1L, "120TU1001", "Peugeot", "208",
                CategorieVehicule.CITADINE, new BigDecimal("85.5"), StatutVehicule.DISPONIBLE,
                "Tunis Centre", List.of("GPS")
        );
        when(mockService.create(any(VehiculeRequestDTO.class))).thenReturn(dto);
        when(mockService.findById(999L)).thenThrow(new ResourceNotFoundException("Vehicule", 999L));

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new VehiculeController(mockService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(post("/api/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"immatriculation\":\"120TU1001\",\"marque\":\"Peugeot\",\"modele\":\"208\",\"categorie\":\"CITADINE\",\"tarifJournalier\":85.5,\"agenceId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.agenceNom").value("Tunis Centre"))
                .andExpect(jsonPath("$.equipements[0]").value("GPS"));

        mockMvc.perform(post("/api/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"immatriculation\":\"\",\"tarifJournalier\":-10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.immatriculation").exists())
                .andExpect(jsonPath("$.tarifJournalier").exists())
                .andExpect(jsonPath("$.categorie").exists())
                .andExpect(jsonPath("$.agenceId").exists());

        mockMvc.perform(get("/api/vehicules/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void agenceControllerSearchEndpointsWork() throws Exception {
        IAgenceService mockAgenceService = mock(IAgenceService.class);
        AgenceDto agenceDto = new AgenceDto(1L, "Tunis Centre", "Tunis", "Av Habib Bourguiba", "71000000");
        when(mockAgenceService.getByNom("Tunis Centre")).thenReturn(agenceDto);
        when(mockAgenceService.getByVilleAndAdresse("tunis", "Av Habib Bourguiba"))
                .thenReturn(List.of(agenceDto));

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

    @Test
    void reservationByClientEmailServiceAndControllerWork() throws Exception {
        IReservationRepository mockRepo = mock(IReservationRepository.class);
        IVehiculeRepository mockVehRepo = mock(IVehiculeRepository.class);
        IClientRepository mockClientRepo = mock(IClientRepository.class);
        ReservationServiceImpl service = new ReservationServiceImpl(mockRepo, mockVehRepo, mockClientRepo);

        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(2L);
        Client client = new Client();
        client.setIdClient(3L);
        client.setEmail("ilyes@esprit.tn");
        Reservation reservation = new Reservation();
        reservation.setIdReservation(10L);
        reservation.setVehicule(vehicule);
        reservation.setClient(client);
        reservation.setStatut(StatutReservation.CONFIRMEE);

        when(mockRepo.findByClient_Email("ilyes@esprit.tn")).thenReturn(List.of(reservation));

        var dtos = service.getByClientEmail("ilyes@esprit.tn");
        assertEquals(1, dtos.size());
        assertEquals(10L, dtos.get(0).getIdReservation());
        assertThrows(IllegalArgumentException.class, () -> service.getByClientEmail("  "));

        IReservationService mockService = mock(IReservationService.class);
        when(mockService.getByClientEmail("ilyes@esprit.tn")).thenReturn(dtos);
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ReservationController(mockService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mockMvc.perform(get("/api/reservations/client").param("email", "ilyes@esprit.tn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idReservation").value(10))
                .andExpect(jsonPath("$[0].clientId").value(3));
    }
}
