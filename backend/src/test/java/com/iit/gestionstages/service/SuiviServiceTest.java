package com.iit.gestionstages.service;

import com.iit.gestionstages.dto.SuiviRequest;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.TypeSuivi;
import com.iit.gestionstages.repository.SuiviRepository;
import com.iit.gestionstages.security.Access;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuiviServiceTest {
    @Mock
    private SuiviRepository repository;
    @Mock
    private StageService stageService;
    @InjectMocks
    private SuiviService suiviService;

    @Test
    void studentCannotCreateTeacherEntry() {
        assertThrows(AccessDeniedException.class, () -> suiviService.create(
                1L, request(TypeSuivi.REUNION), new Access.Me("STUDENT", 1L, "Etudiant")));

        verify(stageService, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    void teacherCannotCreateStudentEntry() {
        assertThrows(AccessDeniedException.class, () -> suiviService.create(
                1L, request(TypeSuivi.LIVRABLE), new Access.Me("TEACHER", 1L, "Enseignant")));

        verify(stageService, never()).findById(any());
        verify(repository, never()).save(any());
    }

    @Test
    void studentCanCreateProgressEntry() {
        when(stageService.findById(1L)).thenReturn(Optional.of(new Stage()));

        suiviService.create(1L, request(TypeSuivi.AVANCEMENT),
                new Access.Me("STUDENT", 1L, "Etudiant"));

        verify(repository).save(any());
    }

    private SuiviRequest request(TypeSuivi type) {
        return new SuiviRequest(type, "Titre", null, null, LocalDate.now());
    }
}
