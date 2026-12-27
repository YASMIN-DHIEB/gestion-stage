package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Reunion;
import com.iit.gestionstages.repository.ReunionRepository;
import com.iit.gestionstages.service.ReunionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReunionServiceImpl implements ReunionService {

    private final ReunionRepository reunionRepository;

    public ReunionServiceImpl(ReunionRepository reunionRepository) {
        this.reunionRepository = reunionRepository;
    }

    @Override
    public List<Reunion> findAll() {
        return reunionRepository.findAll();
    }

    @Override
    public Optional<Reunion> findById(Long id) {
        return reunionRepository.findById(id);
    }

    @Override
    public List<Reunion> findByStageId(Long stageId) {
        return reunionRepository.findByStageIdOrderByDateHeureAsc(stageId);
    }

    @Override
    public Reunion save(Reunion reunion) {
        return reunionRepository.save(reunion);
    }

    @Override
    public void deleteById(Long id) {
        reunionRepository.deleteById(id);
    }
}
