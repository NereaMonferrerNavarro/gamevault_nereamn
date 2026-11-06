package com.nereamn.gamevault.catalogo;

import com.nereamn.gamevault.catalogo.dto.EstudioCreateDTO;
import com.nereamn.gamevault.catalogo.dto.EstudioRankingConPosicionDTO;
import com.nereamn.gamevault.catalogo.dto.EstudioRankingDTO;
import com.nereamn.gamevault.catalogo.dto.EstudioResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EstudioService {

    private final EstudioRepository estudioRepository;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public List<EstudioResponseDTO> findAll() {
        return estudioRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EstudioResponseDTO findById(Long id) {
        return estudioRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"
                ));
    }

    @Transactional
    public EstudioResponseDTO create(EstudioCreateDTO dto) {
        Estudio estudio = new Estudio();

        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());

        Estudio guardado = estudioRepository.save(estudio);

        return mapToDTO(guardado);
    }

    @Transactional
    public EstudioResponseDTO update(Long id, EstudioCreateDTO dto) {
        Estudio estudio = estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"
                ));

        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());

        Estudio actualizado = estudioRepository.save(estudio);

        return mapToDTO(actualizado);
    }

    @Transactional
    public void delete(Long id) {
        Estudio estudio = estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"
                ));

        estudioRepository.delete(estudio);
    }

    private EstudioResponseDTO mapToDTO(Estudio e) {
        return new EstudioResponseDTO(
                e.getId(),
                e.getNombre(),
                e.getPais()
        );
    }

    @Transactional
    public void ajustarPrecio(Long id, BigDecimal porcentaje){
        if (!estudioRepository.existsById(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Estudio no encontrado"
            );
        }

        jdbcTemplate.update(
                "CALL ajustar_precio_estudio (?, ?)",
                id, porcentaje
        );
    }

    @Transactional(readOnly = true)
    public List<EstudioRankingDTO> obtenerRanking(){
        return estudioRepository.rankingPorNumeroDeVideojuegos()
                .stream()
                .map(e -> new EstudioRankingDTO(e.getNombre(), e.getVideojuegos().size()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EstudioRankingConPosicionDTO> obtenerRankingConPosicion() {
        return estudioRepository.rankingConPosicion()
                .stream()
                .map(
                        fila -> new EstudioRankingConPosicionDTO(
                                (String) fila[0],
                                ((Number) fila[1]).intValue(),
                                ((Number) fila[2]).intValue()
                        )
                )

                .toList();

    }
}