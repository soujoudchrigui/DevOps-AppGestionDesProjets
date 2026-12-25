package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository projetDetailleRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl projetDetailleService;

    @Test
    void crudAndAssignOperationsDelegateToRepository() {
        ProjetDetaille detail = ProjetDetaille.builder()
                .id(1L)
                .description("Cluster Minikube")
                .technologie("Kubernetes")
                .coutProvisoire(1500.0)
                .dateDebut(LocalDate.of(2026, 1, 10))
                .build();
        Projet projet = Projet.builder().id(5L).sujet("Orchestration").build();

        when(projetDetailleRepository.save(detail)).thenReturn(detail);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail));
        when(projetDetailleRepository.findByProjetId(5L)).thenReturn(List.of(detail));
        when(projetRepository.findById(5L)).thenReturn(Optional.of(projet));

        assertThat(projetDetailleService.addProjetDetaille(detail)).isEqualTo(detail);
        assertThat(projetDetailleService.updateProjetDetaille(detail)).isEqualTo(detail);
        assertThat(projetDetailleService.getProjetDetailleById(1L)).isEqualTo(detail);
        assertThat(projetDetailleService.getAllProjetsDetailles()).containsExactly(detail);
        assertThat(projetDetailleService.getProjetDetaillesByProjet(5L)).containsExactly(detail);

        ProjetDetaille assigned = projetDetailleService.assignProjetDetailleToProjet(1L, 5L);
        assertThat(assigned.getProjet()).isEqualTo(projet);

        projetDetailleService.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void assignReturnsNullWhenMissing() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        when(projetRepository.findById(5L)).thenReturn(Optional.empty());

        assertThat(projetDetailleService.assignProjetDetailleToProjet(99L, 5L)).isNull();
    }
}
