package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.util.Date;
import java.util.List;

import javax.persistence.Entity;


import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;

@Data
@Entity
public class AreaEntity {
	Integer id;
	Double superficieTotal;
	List<GeometriaEntity> geometrias;
	List<DocumentoEntity> documentos;
	String ubigeo;
	String estado;
	String departamento;
	String provincia;
	String distrito;
	Integer idUsuario;
	Date fechaActual;
}
