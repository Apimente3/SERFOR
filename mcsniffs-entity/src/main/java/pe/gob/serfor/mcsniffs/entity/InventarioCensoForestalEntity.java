package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class InventarioCensoForestalEntity implements Serializable{
    private Integer idUsuarioRegistro;
    private String codigoGeneral;
    private String subCodigoGeneral;
	private Integer idPlanManejo;
	private Integer idInvenCensoForestal;
	private BigDecimal intenCosecha;
	private BigDecimal porceSemill;
	private BigDecimal porceAprove;
	private BigDecimal dcmPromedio;
	private BigDecimal ticIncremento;
	private Character codigoMetodocarga;
	private Integer idArchivo;
	private String nombreArchivo;
	private String observacion;
	private List<InventarioCensoForestalDetalleEntity>lista;
}
