package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetServiceImpl projetService;

    @Test
    void crudOperationsDelegateToRepository() {
        Projet projet = Projet.builder().id(1L).sujet("Pipeline DevOps").build();
        when(projetRepository.save(projet)).thenReturn(projet);
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        when(projetRepository.findAll()).thenReturn(List.of(projet));

        assertThat(projetService.addProjet(projet)).isEqualTo(projet);
        assertThat(projetService.updateProjet(projet)).isEqualTo(projet);
        assertThat(projetService.getProjetById(1L)).isEqualTo(projet);
        assertThat(projetService.getAllProjets()).containsExactly(projet);

        projetService.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }
}
