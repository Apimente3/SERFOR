package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.sql.Date;

import lombok.Data;

@Data
public class InformacionTHEntity extends AuditoriaEntity implements Serializable {
    private Integer id;
    private Integer idContrato;
    private String tituloHabilitante;
    private Integer idUsuarioTitularTH;
    private String nombreTitular;
    private String direccion;
    private String ubigeo;
    private Integer idPlanManejo;
    private String nroResolucion;
    private String parcela;
    private Date fechaIniPlan;
    private Date fechaFinPlan;
    private String departamento;
    private String provincia;
    private String distrito;
    private String ruc;
    private String tipoPlan;
    private String nroRegistroLO;
    private String codigoRegente;
    private String nombreRegente;
    private Integer nroAsignado;
    private Integer idSincronizacion;
}
