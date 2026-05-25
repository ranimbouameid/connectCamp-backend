package tn.esprit.projetpidev.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.projetpidev.domain.Groupe;
import tn.esprit.projetpidev.domain.User;
import tn.esprit.projetpidev.dto.groupe.GroupeRequest;
import tn.esprit.projetpidev.dto.groupe.GroupeResponse;
import tn.esprit.projetpidev.repositories.GroupeRepository;
import tn.esprit.projetpidev.repositories.UserRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("IGroupeServiceImpl – Unit Tests")
class IGroupeServiceImplTest {

    @Mock private GroupeRepository groupeRepository;
    @Mock private UserRepository userRepo;

    @InjectMocks
    private IGroupeServiceImpl groupeService;

    private GroupeRequest request;
    private Groupe groupe;
    private User user;

    @BeforeEach
    void setUp() {
        request = new GroupeRequest();
        request.setName("Campers Tunis");
        request.setPrivate(false);

        groupe = Groupe.builder()
                .groupeId(1L)
                .name("Campers Tunis")
                .isPrivate(false)
                .createAt(new Date())
                .users(new ArrayList<>())
                .build();

        user = new User();
        user.setId(10L);
    }

    // ── createGroupe ──────────────────────────────────────────

    @Test
    @DisplayName("createGroupe – success when name is unique")
    void createGroupe_success() {
        when(groupeRepository.existsByName("Campers Tunis")).thenReturn(false);
        when(groupeRepository.save(any(Groupe.class))).thenReturn(groupe);

        GroupeResponse response = groupeService.createGroupe(request);

        assertNotNull(response);
        assertEquals(1L, response.getGroupeId());
        assertEquals("Campers Tunis", response.getName());
        assertFalse(response.isPrivate());
        assertEquals(0, response.getTotalMembers());
        verify(groupeRepository).save(any(Groupe.class));
    }

    @Test
    @DisplayName("createGroupe – throws when name already exists")
    void createGroupe_duplicateName() {
        when(groupeRepository.existsByName("Campers Tunis")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> groupeService.createGroupe(request));

        assertTrue(ex.getMessage().contains("already exists"));
        verify(groupeRepository, never()).save(any());
    }

    @Test
    @DisplayName("createGroupe – private group is saved correctly")
    void createGroupe_privateGroup() {
        request.setPrivate(true);
        Groupe privateGroupe = Groupe.builder()
                .groupeId(2L).name("Campers Tunis").isPrivate(true)
                .createAt(new Date()).users(List.of()).build();

        when(groupeRepository.existsByName("Campers Tunis")).thenReturn(false);
        when(groupeRepository.save(any(Groupe.class))).thenReturn(privateGroupe);

        GroupeResponse response = groupeService.createGroupe(request);

        assertTrue(response.isPrivate());
    }

    // ── getGroupeById ─────────────────────────────────────────

    @Test
    @DisplayName("getGroupeById – returns response for existing group")
    void getGroupeById_found() {
        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));

        GroupeResponse response = groupeService.getGroupeById(1L);

        assertNotNull(response);
        assertEquals("Campers Tunis", response.getName());
    }

    @Test
    @DisplayName("getGroupeById – throws when not found")
    void getGroupeById_notFound() {
        when(groupeRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> groupeService.getGroupeById(99L));

        assertTrue(ex.getMessage().contains("Group not found"));
    }

    // ── getAllGroupes ─────────────────────────────────────────

    @Test
    @DisplayName("getAllGroupes – returns all groups")
    void getAllGroupes_returnsList() {
        Groupe g2 = Groupe.builder().groupeId(2L).name("Hikers").isPrivate(true)
                .createAt(new Date()).users(null).build();

        when(groupeRepository.findAll()).thenReturn(List.of(groupe, g2));

        List<GroupeResponse> responses = groupeService.getAllGroupes();

        assertEquals(2, responses.size());
        // null users branch → totalMembers = 0
        assertEquals(0, responses.get(1).getTotalMembers());
    }

    @Test
    @DisplayName("getAllGroupes – returns empty list when none exist")
    void getAllGroupes_empty() {
        when(groupeRepository.findAll()).thenReturn(List.of());

        assertTrue(groupeService.getAllGroupes().isEmpty());
    }

    // ── getPublicGroupes ──────────────────────────────────────

    @Test
    @DisplayName("getPublicGroupes – returns only public groups")
    void getPublicGroupes_returnsPublicOnly() {
        when(groupeRepository.findByIsPrivate(false)).thenReturn(List.of(groupe));

        List<GroupeResponse> responses = groupeService.getPublicGroupes();

        assertEquals(1, responses.size());
        assertFalse(responses.get(0).isPrivate());
    }

    // ── updateGroupe ──────────────────────────────────────────

    @Test
    @DisplayName("updateGroupe – updates name and privacy")
    void updateGroupe_success() {
        GroupeRequest updateReq = new GroupeRequest();
        updateReq.setName("Hikers Club");
        updateReq.setPrivate(true);

        Groupe updated = Groupe.builder().groupeId(1L).name("Hikers Club")
                .isPrivate(true).createAt(new Date()).users(List.of()).build();

        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));
        when(groupeRepository.save(any(Groupe.class))).thenReturn(updated);

        GroupeResponse response = groupeService.updateGroupe(1L, updateReq);

        assertEquals("Hikers Club", response.getName());
        assertTrue(response.isPrivate());
        verify(groupeRepository).save(any(Groupe.class));
    }

    @Test
    @DisplayName("updateGroupe – throws when group not found")
    void updateGroupe_notFound() {
        when(groupeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> groupeService.updateGroupe(99L, request));
        verify(groupeRepository, never()).save(any());
    }

    // ── deleteGroupe ──────────────────────────────────────────

    @Test
    @DisplayName("deleteGroupe – calls deleteById")
    void deleteGroupe_callsRepository() {
        doNothing().when(groupeRepository).deleteById(1L);

        groupeService.deleteGroupe(1L);

        verify(groupeRepository, times(1)).deleteById(1L);
    }

    // ── addUserToGroupe ───────────────────────────────────────

    @Test
    @DisplayName("addUserToGroupe – adds user to group when not already member")
    void addUserToGroupe_success() {
        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));
        when(userRepo.findById(10L)).thenReturn(Optional.of(user));
        when(groupeRepository.save(any(Groupe.class))).thenReturn(groupe);

        Groupe result = groupeService.addUserToGroupe(1L, 10L);

        assertNotNull(result);
        assertTrue(result.getUsers().contains(user));
        verify(groupeRepository).save(groupe);
    }

    @Test
    @DisplayName("addUserToGroupe – does not duplicate already-member user")
    void addUserToGroupe_alreadyMember() {
        groupe.getUsers().add(user); // user already in group

        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));
        when(userRepo.findById(10L)).thenReturn(Optional.of(user));
        when(groupeRepository.save(any(Groupe.class))).thenReturn(groupe);

        Groupe result = groupeService.addUserToGroupe(1L, 10L);

        assertEquals(1, result.getUsers().size()); // still 1, not 2
    }

    @Test
    @DisplayName("addUserToGroupe – returns null when group not found")
    void addUserToGroupe_groupNull() {
        when(groupeRepository.findById(99L)).thenReturn(Optional.empty());
        when(userRepo.findById(10L)).thenReturn(Optional.of(user));

        assertNull(groupeService.addUserToGroupe(99L, 10L));
        verify(groupeRepository, never()).save(any());
    }

    @Test
    @DisplayName("addUserToGroupe – returns null when user not found")
    void addUserToGroupe_userNull() {
        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));
        when(userRepo.findById(99L)).thenReturn(Optional.empty());

        assertNull(groupeService.addUserToGroupe(1L, 99L));
        verify(groupeRepository, never()).save(any());
    }

    // ── removeUserFromGroupe ──────────────────────────────────

    @Test
    @DisplayName("removeUserFromGroupe – removes user from group")
    void removeUserFromGroupe_success() {
        groupe.getUsers().add(user);

        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));
        when(userRepo.findById(10L)).thenReturn(Optional.of(user));
        when(groupeRepository.save(any(Groupe.class))).thenReturn(groupe);

        Groupe result = groupeService.removeUserFromGroupe(1L, 10L);

        assertNotNull(result);
        assertFalse(result.getUsers().contains(user));
    }

    @Test
    @DisplayName("removeUserFromGroupe – returns null when group not found")
    void removeUserFromGroupe_groupNull() {
        when(groupeRepository.findById(99L)).thenReturn(Optional.empty());
        when(userRepo.findById(10L)).thenReturn(Optional.of(user));

        assertNull(groupeService.removeUserFromGroupe(99L, 10L));
        verify(groupeRepository, never()).save(any());
    }

    @Test
    @DisplayName("removeUserFromGroupe – returns null when user not found")
    void removeUserFromGroupe_userNull() {
        when(groupeRepository.findById(1L)).thenReturn(Optional.of(groupe));
        when(userRepo.findById(99L)).thenReturn(Optional.empty());

        assertNull(groupeService.removeUserFromGroupe(1L, 99L));
        verify(groupeRepository, never()).save(any());
    }
}