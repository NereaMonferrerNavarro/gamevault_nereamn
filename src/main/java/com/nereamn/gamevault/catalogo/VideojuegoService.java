package com.nereamn.gamevault.catalogo;

import com.nereamn.gamevault.catalogo.dto.VideojuegoCreateDTO;
import com.nereamn.gamevault.catalogo.dto.VideojuegoFiltroDTO;
import com.nereamn.gamevault.catalogo.dto.VideojuegoResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static javax.management.Query.and;

@Service
@RequiredArgsConstructor
public class VideojuegoService {
    private final VideojuegoRepository videojuegoRepository;
    private final EstudioRepository estudioRepository;

    @Transactional(readOnly = true)
    public VideojuegoResponseDTO findById(Long id) {

        return videojuegoRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado"));

    }

    private VideojuegoResponseDTO mapToDTO(Videojuego v) {
        return new VideojuegoResponseDTO(
                v.getId(), v.getTitulo(), v.getPrecio(), v.getFechaLanzamiento(), v.getEstudio().getNombre(), v.getDetallesPlataforma()
        );
    }


    @Transactional
    public VideojuegoResponseDTO create(VideojuegoCreateDTO dto){
        Estudio estudio = estudioRepository
                .findById(dto.estudioId())
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Estudio no encontrado"));
        Videojuego videojuego= new Videojuego();
        videojuego.setTitulo(dto.titulo());
        videojuego.setPrecio(dto.precio());
        videojuego.setFechaLanzamiento(dto.fechaLanzamiento());
        videojuego.setEstudio(estudio);
        videojuego.setDetallesPlataforma(dto.detallesPlataforma());
        return mapToDTO(videojuegoRepository.save(videojuego));
    }

    @Transactional
    public VideojuegoResponseDTO update(Long id, VideojuegoCreateDTO dto){
        Videojuego videojuego= videojuegoRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Videojuego no encontrado"));
        Estudio estudio = estudioRepository
                .findById(dto.estudioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudio no encontrado"));
        videojuego.setTitulo(dto.titulo());
        videojuego.setPrecio(dto.precio());
        videojuego.setFechaLanzamiento(dto.fechaLanzamiento());
        videojuego.setEstudio(estudio);
        videojuego.setDetallesPlataforma(dto.detallesPlataforma());
        return mapToDTO(videojuegoRepository.save(videojuego));
    }


    @Transactional
    public void delete(Long id) {
        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Videojuego no encontrado"
                ));

        videojuegoRepository.delete(videojuego);
    }

    public List<VideojuegoResponseDTO> findByEstudioIdOrderByPrecioDesc(Long estudioId) {
        return videojuegoRepository.findByEstudioIdOrderByPrecioDesc(estudioId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<VideojuegoResponseDTO> findByTituloContainingIgnoreCase(String fragmento) {
        return videojuegoRepository.findByTituloContainingIgnoreCase(fragmento)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> getTopNovedades(){

        return videojuegoRepository.findTop5ByOrderByFechaLanzamientoDesc()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

   @Transactional(readOnly = true)
   public Page<VideojuegoResponseDTO> findAllPaginated(VideojuegoFiltroDTO filtro,Pageable pageable) {

        Specification<Videojuego> spec = Specification
                .where(VideojuegoSpecifications.tituloContiene(filtro.titulo()))
                .and(VideojuegoSpecifications.precioMayorOIgualA(filtro.precioMin()))
                .and(VideojuegoSpecifications.precioMenorOIgualA(filtro.precioMax()))
                .and(VideojuegoSpecifications.perteneceAlEstudio(filtro.estudioId()))
                .and(VideojuegoSpecifications.disponibleEnPlataforma(filtro.plataforma()))
                .and(VideojuegoSpecifications.conIdAppSwitch(filtro.idAppSwitch()))
                ;


        return videojuegoRepository.findAll(spec,pageable)
                .map(this::mapToDTO);
   }

    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorEstudio(String nombreEstudio) {
        return videojuegoRepository.findByNombreEstudio(nombreEstudio).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public int aplicarDescuento(Long estudioId) {
        return videojuegoRepository.aplicarDescuento(estudioId);
    }

    
    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorPlataformaNativo(String plataforma) {
        return videojuegoRepository.buscarPorPlataformaNativo(plataforma).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorIdAppSwitchNativo(String idApp) {
        return videojuegoRepository.buscarPorIdAppSwitchNativo(idApp).stream()
                .map(this::mapToDTO)
                .toList();
    }

}



