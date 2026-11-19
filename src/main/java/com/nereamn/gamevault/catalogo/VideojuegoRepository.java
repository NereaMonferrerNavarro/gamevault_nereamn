package com.nereamn.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface VideojuegoRepository  extends JpaRepository<Videojuego, Long>, JpaSpecificationExecutor<Videojuego> {

    List<Videojuego> findByEstudioIdOrderByPrecioDesc(Long estudioId);
    List<Videojuego> findByTituloContainingIgnoreCase(String fragmento);
    List<Videojuego> findTop5ByOrderByFechaLanzamientoDesc();


    @Query("SELECT v FROM Videojuego v WHERE v.estudio.nombre = :nombreEstudio")
    List<Videojuego> findByNombreEstudio (
            @Param("nombreEstudio") String nombreEstudio
    );

    @Modifying
    @Transactional
    @Query("UPDATE Videojuego v SET v.precio = v.precio * 0.9" + " WHERE v.estudio.id = :estudioId")
    int aplicarDescuento(@Param("estudioId") Long estudioId);


    @Query(value = "SELECT * FROM Videojuego v WHERE jsonb_exists(v.detalles_plataforma, :plataforma)", nativeQuery = true)
    List<Videojuego> buscarPorPlataformaNativo(@Param("plataforma") String plataforma);


    @Query(value = "SELECT * FROM Videojuego  v WHERE v.detalles_plataforma -> 'switch' ->> 'idApp' = :idApp", nativeQuery = true)
    List<Videojuego> buscarPorIdAppSwitchNativo(@Param("idApp") String idApp);

}
