package com.iit.gestionstages.service;

import com.iit.gestionstages.security.Access;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SuiviServiceTest {
    @InjectMocks
    private SuiviService service;

    @Test
    void onlyAStepCanBeValidated() {
        assertThrows(IllegalArgumentException.class, () -> service.valider(11L)); // 11 is a meeting
    }
}
