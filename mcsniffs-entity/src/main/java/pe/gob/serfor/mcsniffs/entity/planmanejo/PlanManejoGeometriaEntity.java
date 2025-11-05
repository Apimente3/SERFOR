package pe.gob.serfor.mcsniffs.entity.planmanejo;

import java.util.ArrayList;
import java.util.List;


import lombok.Data;
import lombok.EqualsAndHashCode;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;


@Data
@EqualsAndHashCode(callSuper = false)
public class PlanManejoGeometriaEntity extends BaseEntity{
    Integer idPlanManejoGeometria;
    Integer idPlanManejo;
    Integer idArchivo;
    String tipoGeometria;
    String nombreCapa;
    String colorCapa;
    Double superficie;
    Double longitud;
    String codigoGeometria;
    String codigoSeccion;
    String codigoSubSeccion;
    String descripcion;
    String observacion;
    Boolean conforme;
    String detalle;
    String asunto;
    String acapite;
    String idsCatastro;
    Integer idPlanManejoGeometriaPadre;

    Integer idUsuario;	
    private GeometriaEntity geometria;
	List<DocumentoDetalleEntity> documentos;
	List<GeometriaEntity> geometrias;
	public PlanManejoGeometriaEntity() {
		this.documentos = new ArrayList<>();
	}
}
