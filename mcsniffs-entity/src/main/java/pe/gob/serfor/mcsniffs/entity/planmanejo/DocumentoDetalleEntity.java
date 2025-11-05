package pe.gob.serfor.mcsniffs.entity.planmanejo;

import java.util.Date;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class DocumentoDetalleEntity extends BaseEntity{
    Integer id;
	String codigo;
	String nombre;
	String descripcion;
    String codigoTipoPlan;
	String subCodigoTipoPlan;
	Integer idArchivo;
	
}
