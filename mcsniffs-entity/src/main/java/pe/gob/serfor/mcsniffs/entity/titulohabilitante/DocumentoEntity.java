package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.util.Date;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class DocumentoEntity  extends BaseEntity{
	Integer id;
	String codigo;
	String nombre;
	String descripcion;
	Integer idArchivo;
}
