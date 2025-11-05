package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class CronogramaActividadDetalleEntity extends AuditoriaEntity implements Serializable {

	private Integer idPlanManejo;
	private Integer idCronActividad;
	private String actividad;
	List<Boolean> Meses;
	List<Boolean> Anios;

	// agregado por Jaqueline
	private Integer anio;
	private Integer mes;
	private Integer idCronogramaActividadDetalle;
	private String descripcionDetalle;
	private Integer marcado;
	private String codigoTipo;
	private Integer idCronogramaActividad;
	private String codigoProceso;
}