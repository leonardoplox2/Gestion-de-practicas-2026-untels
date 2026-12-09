package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

interface ArchivoJpaRepository extends JpaRepository<ArchivoEntidad, Long> {
}
