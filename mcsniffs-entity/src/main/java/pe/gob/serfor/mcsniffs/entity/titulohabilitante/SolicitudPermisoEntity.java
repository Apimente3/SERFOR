package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.util.Date;
import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class SolicitudPermisoEntity extends BaseEntity {
	Integer id;

	String tipoActor;
	String tipoComunidadNativa;
	String ubigeo;
	String comunidadNativa;	
	String tipo;
	String codigoTH;
	String estadoTH;
	String codigoSituacion;
	String codigoProcedencia;
	String codigoModalidad;
	
	String numeroTituloPropiedad;
	String numeroPartidaTituloPropiedad;
	String numeroVigenciaPoder;
	String numeroComprobantePago;
	String tipoAprovechamiento;
	String escalaAprovechamiento;	

	Integer idAutoridadForestal;
	Integer idAutoridadForestalDependencia;

	Double superficieTotal;
	Boolean variosTitulares;
	

	List<DocumentoEntity> documentos;
	List<AreaEntity> areas;
	List<PersonaEntity> personas;
	
	

}
