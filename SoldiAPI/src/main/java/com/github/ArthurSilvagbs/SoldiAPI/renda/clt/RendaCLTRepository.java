package com.github.ArthurSilvagbs.SoldiAPI.renda.clt;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RendaCLTRepository extends JpaRepository<RendaCLT, UUID> {

    Optional<RendaCLT> findByIdRendaAndIdUser(UUID idRenda, UUID idUser);
}
