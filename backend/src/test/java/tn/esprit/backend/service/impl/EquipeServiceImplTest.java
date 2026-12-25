package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    @Test
    void crudAndQueryOperationsDelegateToRepository() {
        Equipe equipe = Equipe.builder().id(1L).nom("DevOps").specialite("Cloud").projets(new ArrayList<>()).build();
        when(equipeRepository.save(equipe)).thenReturn(equipe);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(equipeRepository.findAll()).thenReturn(List.of(equipe));
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(List.of(equipe));

        assertThat(equipeService.addEquipe(equipe)).isEqualTo(equipe);
        assertThat(equipeService.updateEquipe(equipe)).isEqualTo(equipe);
        assertThat(equipeService.getEquipeById(1L)).isEqualTo(equipe);
        assertThat(equipeService.getAllEquipes()).containsExactly(equipe);
        assertThat(equipeService.getEquipesByEntreprise(10L)).containsExactly(equipe);

        equipeService.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void assignEquipeToEntrepriseAndProjet() {
        Equipe equipe = Equipe.builder().id(1L).nom("Platform").specialite("K8s").projets(new ArrayList<>()).build();
        Entreprise entreprise = Entreprise.builder().id(2L).nom("Esprit").build();
        Projet projet = Projet.builder().id(3L).sujet("CI/CD").build();

        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe assignedEntreprise = equipeService.assignEquipeToEntreprise(1L, 2L);
        assertThat(assignedEntreprise.getEntreprise()).isEqualTo(entreprise);

        Equipe assignedProjet = equipeService.assignEquipeToProjet(1L, 3L);
        assertThat(assignedProjet.getProjets()).containsExactly(projet);
    }

    @Test
    void assignReturnsNullWhenEntityMissing() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.empty());
        when(projetRepository.findById(3L)).thenReturn(Optional.empty());

        assertThat(equipeService.assignEquipeToEntreprise(99L, 2L)).isNull();
        assertThat(equipeService.assignEquipeToProjet(99L, 3L)).isNull();
    }
}
