package com.example.Forohub.controller;

import com.example.Forohub.domain.topico.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository repository;

   
    @PostMapping
    @Transactional
    public ResponseEntity<String> registrar(@RequestBody @Valid DatosRegistroTopico datos) {
        var existeDuplicado = repository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje());
        
        if (existeDuplicado) {
            return ResponseEntity.badRequest().body("Error: Ya existe un tópico con el mismo título y mensaje.");
        }

        var topico = new Topico(datos);
        repository.save(topico);
        
        return ResponseEntity.ok("Tópico registrado exitosamente en la base de datos.");
    }

    
    @GetMapping
    public ResponseEntity<Page<DatosListadoTopico>> listar(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.ASC) Pageable paginacion) {
        var pagina = repository.findAll(paginacion).map(DatosListadoTopico::new);
        return ResponseEntity.ok(pagina);
    }

   
    @GetMapping("/{id}")
    public ResponseEntity<DatosListadoTopico> detallar(@PathVariable Long id) {
        var optionalTopico = repository.findById(id);
        
        if (optionalTopico.isPresent()) {
            return ResponseEntity.ok(new DatosListadoTopico(optionalTopico.get()));
        }
        
        return ResponseEntity.notFound().build();
    }

    
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DatosListadoTopico> actualizar(@PathVariable Long id, @RequestBody @Valid DatosActualizacionTopico datos) {
        var optionalTopico = repository.findById(id);
        
        if (optionalTopico.isPresent()) {
            var topico = optionalTopico.get();
            topico.actualizarInformacion(datos);
            return ResponseEntity.ok(new DatosListadoTopico(topico));
        }
        
        return ResponseEntity.notFound().build();
    }

    
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        var optionalTopico = repository.findById(id);
        
        if (optionalTopico.isPresent()) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build(); 
        }
        
        return ResponseEntity.notFound().build(); 
    }
}