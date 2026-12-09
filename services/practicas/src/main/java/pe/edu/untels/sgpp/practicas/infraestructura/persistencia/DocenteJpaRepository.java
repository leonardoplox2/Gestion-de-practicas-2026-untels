package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

interface DocenteJpaRepository extends JpaRepository<DocenteEntidad, String> {
}
