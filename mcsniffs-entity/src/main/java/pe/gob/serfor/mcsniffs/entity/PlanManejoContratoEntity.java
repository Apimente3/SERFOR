package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;


import lombok.Data;
@Data
public class PlanManejoContratoEntity extends AuditoriaEntity implements Serializable {

    private Integer idContrato;
    private Integer idUsuarioTitular;
    private String nombreTitular;
    private String dniTitular;
    private String rucTitular;
    private Integer distritoTitular;
    private Integer provinciaTitular;
    private Integer departamentoTitular;
    private String domicilioLegalTitular;
    private String dniRepresentanteLegal;
    private String nombreRepresentanteLegal;
    private String  tituloHabilitante;
    private String superficieUA;
    private String idUA;
    private Integer idPlanManejo;
    private Integer idPlanManejoContrato;
    private Boolean contratoPrincipal;
    private String codigoEstadoTH;
    private String numeroDocumentos;
    private PlanManejoEntity planManejo;
    private String numeroDocumentoTitular;
    private String ubigeo;
    private Integer nroPlanOperativo;
    private Integer idAutoridadDependencia;
   public PlanManejoContratoEntity() {
	   this.planManejo = new PlanManejoEntity(); 
   }
}
