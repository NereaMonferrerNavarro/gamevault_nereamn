package com.nereamn.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideojuegoRepository  extends JpaRepository<Videojuego, Long> {

    List<Videojuego> findByEstudioIdOrderByPrecioDesc(Long estudioId);
    List<Videojuego> findByTituloContainingIgnoreCase(String fragmento);
    List<Videojuego> findTop5ByOrderByFechaLanzamientoDesc();

}
