package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    @Test
    void crudOperationsDelegateToRepository() {
        Entreprise entreprise = Entreprise.builder().id(1L).nom("Esprit").adresse("Ariana").build();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise));

        assertThat(entrepriseService.addEntreprise(entreprise)).isEqualTo(entreprise);
        assertThat(entrepriseService.updateEntreprise(entreprise)).isEqualTo(entreprise);
        assertThat(entrepriseService.getEntrepriseById(1L)).isEqualTo(entreprise);
        assertThat(entrepriseService.getAllEntreprises()).containsExactly(entreprise);

        entrepriseService.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseByIdReturnsNullWhenMissing() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(entrepriseService.getEntrepriseById(99L)).isNull();
    }
}
