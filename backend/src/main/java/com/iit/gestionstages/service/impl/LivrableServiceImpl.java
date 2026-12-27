package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Livrable;
import com.iit.gestionstages.repository.LivrableRepository;
import com.iit.gestionstages.service.LivrableService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;

    public LivrableServiceImpl(LivrableRepository livrableRepository) {
        this.livrableRepository = livrableRepository;
    }

    @Override
    public List<Livrable> findAll() {
        return livrableRepository.findAll();
    }

    @Override
    public Optional<Livrable> findById(Long id) {
        return livrableRepository.findById(id);
    }

    @Override
    public List<Livrable> findByStageId(Long stageId) {
        return livrableRepository.findByStageIdOrderByDateLimiteAsc(stageId);
    }

    @Override
    public Livrable save(Livrable livrable) {
        return livrableRepository.save(livrable);
    }

    @Override
    public void deleteById(Long id) {
        livrableRepository.deleteById(id);
    }
}
