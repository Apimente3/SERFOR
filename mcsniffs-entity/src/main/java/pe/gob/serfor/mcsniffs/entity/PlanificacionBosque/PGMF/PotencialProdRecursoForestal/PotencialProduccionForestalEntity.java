package pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal;

import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class PotencialProduccionForestalEntity extends AuditoriaEntity {
    private PlanManejoEntity planManejo;
    private Integer idPotProdForestal;
    private String codigoTipoPotProdForestal;
    private String especie;
    private String variable;
    private String anexo;
    private String disenio;
    private Double diametroMinimoInventariadaCM;
    private Double tamanioParcela;
    private Integer nroParcela;
    private Double distanciaParcela;
    private Double totalAreaInventariada;
    private String rangoDiametroCM;
    private Double areaMuestreada;
    private String metodoMuestreo;
    private Double intensidadMuestreoPorcentaje;
    private Double errorMuestreoPorcentaje;
    private ResultArchivoEntity archivo;
    private Integer idTipoBosque;
    private String tipoBosque;
    private String codigoSubTipoPotencialProdForestal;
    private Integer idPlanManejo;
    private BigDecimal errorMuestreo;
    private List<PotencialProduccionForestalDto> listPotencialProduccion;
    private String codEstadoArbol;
    
}   
