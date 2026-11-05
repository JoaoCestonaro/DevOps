package br.com.fatecads.fatecads.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import br.com.fatecads.fatecads.entity.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Integer>{

    Optional<Aluno> findByEmailAluno(String emailAluno);

    
}
