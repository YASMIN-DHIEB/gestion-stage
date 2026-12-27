package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.EtapeSuivi;
import com.iit.gestionstages.repository.EtapeSuiviRepository;
import com.iit.gestionstages.service.EtapeSuiviService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EtapeSuiviServiceImpl implements EtapeSuiviService {

    private final EtapeSuiviRepository etapeSuiviRepository;

    public EtapeSuiviServiceImpl(EtapeSuiviRepository etapeSuiviRepository) {
        this.etapeSuiviRepository = etapeSuiviRepository;
    }

    @Override
    public List<EtapeSuivi> findAll() {
        return etapeSuiviRepository.findAll();
    }

    @Override
    public Optional<EtapeSuivi> findById(Long id) {
        return etapeSuiviRepository.findById(id);
    }

    @Override
    public List<EtapeSuivi> findByStageId(Long stageId) {
        return etapeSuiviRepository.findByStageIdOrderByDateDebutAsc(stageId);
    }

    @Override
    public EtapeSuivi save(EtapeSuivi etapeSuivi) {
        return etapeSuiviRepository.save(etapeSuivi);
    }

    @Override
    public void deleteById(Long id) {
        etapeSuiviRepository.deleteById(id);
    }
}
