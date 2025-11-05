package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Setter
@Getter
public class ManejoBosqueEspecieEntity extends AuditoriaEntity implements Serializable {
    private Integer idManejoBosqueEspecie;
    private Integer idManejoBosque;
    private Integer idPlanManejo;
    private String idTipoEspecie;
    private String tipoEspecie;
    private short idEspecie;
    private short idNombreComun;
    private short idNombreCientifico;
    private String especie;
    private String justification;
    private String nombreComun;
    private String nombreCientifico;

    private String codigoAccion;
    private BigDecimal dmcPropuesto;
    private String codigoProductos;
    private String nombreProductos;
    private String grupoComercial;
    private BigDecimal dmc;
    private String categoria;
}
