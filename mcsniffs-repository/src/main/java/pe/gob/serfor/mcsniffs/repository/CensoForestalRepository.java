package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CensoForestal.CensoForestalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo2Dto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo2PGMFDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo3PGMFDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.AprovechamientoRFNMDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.CensoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ContratoTHDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.DatosTHDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ListaEspecieDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ListaEspeciePagoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.OrdenamientoPoligonoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PoligonosDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosAnexo3PGMF;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosAnexo6;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosArbolesAprovechablesMaderables;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosEspeciesMuestreoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosRFMTabla;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosRecursosForestalesMaderablesDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosVolumenDeCortaTabla;
import pe.gob.serfor.mcsniffs.entity.Parametro.TablaAnexo3PGMF;
import pe.gob.serfor.mcsniffs.entity.Parametro.VolumenCortaDto;

public interface CensoForestalRepository {
    Integer RegistrarCensoForestal(int idUsuario, String Correlativo,String tipoCenso) throws Exception;
    
    List<ParametroValorEntity> ListarTipoBosque() throws Exception;
    List<ParametroValorEntity> listarPorPlanManejoTipoBosque(Integer idPlanDeManejo)  throws Exception;
    List<ParametroValorEntity> listarPorPlanManejoParcelasMuestreo(Integer idPlanDeManejo)  throws Exception;
    List<BloqueQuinquenalMuestreoEntity> listarPorPlanManejoBloqueQuinquenalMuestreo(Integer idPlanDeManejo)  throws Exception;

    List<ParametroValorEntity> ListarEspecieNombreComun() throws Exception;
    List<ParametroValorEntity> ListarEspecieNombreCientifico() throws Exception;
    
    CensoForestalDto CensoForestalObtener(Integer idPlanDeManejo,String  tipoPlan) throws Exception;
    
    List<ContratoTHDto> ListaTHContratosObtener(ContratoTHDto data) throws Exception;
    
    List<PlanManejoAppEntity> ListaPlanManejoPorContratoObtener(Integer idContrato,String tipoPlanManejo,String tipoCensoForestal) throws Exception;

    DatosTHDto ContratoObtener(Integer idContrato) throws Exception;

    List<ListaEspecieDto> ListaTipoRecursoForestal(String tipoEspecie,String tipoCenso) throws Exception;

    List<ListaEspecieDto> ListaTipoRecursoForestalManejo(Integer idPlanManejo,String tipoCenso,String tipoEspecie) throws Exception;

    List<ListaEspecieDto> ListaResumenEspecies(Integer idPlanManejo,String tipoCenso,String tipoEspecie) throws Exception;

    List<ListaEspecieDto> ListaResumenEspeciesInventario(Integer idPlanManejo,String tipoRecurso,String tipoInventario) throws Exception;


    List<CensoForestalDetalleEntity> ListarCensoForestalDetalle(Integer idPlanManejo,String tipoCenso,String tipoRecurso) throws Exception;

    List<CensoForestalEntity> SincronizacionCenso (Integer idPlanManejo,String tipoCenso,String tipoRecurso) throws Exception;


    List<Anexo2CensoEntity> ListarCensoForestalAnexo2(Integer idPlanManejo, String tipoEspecie) throws Exception;

    ResultEntity<Anexo3CensoEntity> ListarCensoForestalAnexo2VolumenTotal(Integer idPlanManejo, String tipoEspecie);

    ResultEntity<Anexo3CensoEntity> ListarCensoForestalAnexo3(Integer idPlanManejo, String tipoEspecie);

    List<PoligonosDto> ContratolistaPoligono(Integer idPlanDeManejo) throws Exception;

    ResultEntity<CensoForestalDetalleDto> listarEspecieXCenso(CensoForestalDto censoForestalDto) throws Exception;

    List<ListaEspecieDto> ListaEspecieDto(Integer idPlanDeManejo, String tipoPlan) throws Exception;

    ResultadosRecursosForestalesMaderablesDto    ObtenerDatosCensoComercial(Integer idPlanDeManejo, String tipoPlan) throws Exception;

    List<ResultadosRFMTabla> ResultadosRecursosForestalesMaderablesDto(Integer idPlanDeManejo, String tipoPlan,String  areaPC) throws Exception;

    VolumenCortaDto    ObtenerDatosVolumenCorta(Integer idPlanDeManejo,String tipoPlan) throws Exception;

    List<ResultadosVolumenDeCortaTabla>  ResultadosVolumenDeCorta(Integer idPlanDeManejo, String tipoPlan,Integer numeroPc) throws Exception;

    List<Anexo2Dto>  ResultadosPOConcesionesAnexos2(Integer idPlanManejo, String tipoPlan,Integer tipoProceso,String unidadMedida) throws Exception;
    List<Anexo2Dto>  ResultadosPOConcesionesAnexos2Dema(Integer idPlanManejo, String tipoPlan,Integer tipoProceso,String unidadMedida) throws Exception;

    List<Anexo2PGMFDto>  ResultadosFormatoPGMFAnexo2(Integer idPlanManejo, String tipoPlan,String idTipoBosque,String  nombreBosque) throws Exception;

    List<Anexo3PGMFDto>  ResultadosFormatoPGMFAnexo3(Integer idPlanManejo, String tipoPlan,String idTipoBosque,String nombreBosque) throws Exception;

    List<Anexo3PGMFDto>  PGMFInventarioExploracionFustales(Integer idPlanManejo, String tipoPlan,String idTipoBosque) throws Exception;

    List<ResultadosEspeciesMuestreoDto>  ResultadosEspecieMuestreo(Integer idPlanManejo, String tipoPlan, String tipoRecurso) throws Exception;

    List<ResultadosEspeciesMuestreoDto>  ResultadosEspecieFrutales(Integer idPlanManejo, String tipoPlan) throws Exception;

    List<AprovechamientoRFNMDto> ResultadosAprovechamientoRFNM(Integer idPlanManejo, String tipoPlan) throws Exception;

    ResultClassEntity listarResultadosFustales(Integer idPlanManejo, String tipoPlan, String estadoArbol) throws Exception;

    Integer obtenerCensoForestalCabecera(Integer idPlanDeManejo)  throws Exception;

    List<ListaEspecieDto>  ListaEspeciesInventariadasMaderables(Integer idPlanDeManejo, String tipoPlan) throws Exception;

    List<Anexo2PGMFDto>  PGMFInventarioExploracionVolumenP(Integer idPlanManejo, String tipoPlan,String idTipoBosque,String bloqueQuinquenal) throws Exception;

    List<TablaAnexo3PGMF>   ObtenerTablaAnexo3PGMFVolumenPotencial(Integer idPlanManejo, String tipoPlan) throws Exception;

    List<ResultadosAnexo3PGMF>  ResultadosAnexo3PGMFVolumenPotencial(Integer idPlanManejo, String tipoPlan,String  bloque,Integer idTipoBosque,Double areaTipoBosque) throws Exception;

    List<TablaAnexo3PGMF>   ObtenerTablaAnexo3PGMFFustales(Integer idPlanManejo, String tipoPlan) throws Exception;
    List<Anexo2Dto>  ResultadosAnexo7NoMaderable(Integer idPlanManejo, String tipoPlan) throws Exception;
    ResultadosArbolesAprovechablesMaderables ResultadosArbolesAprovechables(Integer idPlanManejo, String tipoPlan) throws Exception;
    List<ResultadosAnexo3PGMF>  ResultadosAnexo3PGMFFustales(Integer idPlanManejo, String tipoPlan,String  bloque,Integer idTipoBosque,Double areaTipoBosque) throws Exception;
    List<ResultadosAnexo6> ResultadosAnexo6(Integer idPlanManejo, String tipoPlan, String codigoRecurso) throws Exception;
    ResultadosArbolesAprovechablesMaderables ResultadosArbolesAprovechablesFustales(Integer idPlanManejo, String tipoPlan) throws Exception;
    List<OrdenamientoPoligonoDto>  ListaOrdenamientoPoligonos(Integer idPlanDeManejo,Integer idArchivo) throws Exception;
    ResultadosArbolesAprovechablesMaderables ResultadosAprovechableForestalNoMaderable(Integer idPlanManejo, String tipoPlan) throws Exception;
    List<ResultadosRFMTabla>  ResultadosCensoComercialAprovechamientoNoMaderable(Integer idPlanDeManejo, String tipoPlan,String  areaPC) throws Exception;
    List<ContratoTHDto> ListarContratoTHMovilObtener(ContratoTHDto data) throws Exception;
    ResultClassEntity ListarProyeccionCosecha(Integer idPlanManejo, String codigoGeneral, String subCodigoGeneral);

    ResultClassEntity listarVolumenComercialPromedio(Integer idPlanManejo, String tipoPlan);

    ResultClassEntity listarEspecieVolumenComercialPromedio(Integer idPlanManejo, String tipoPlan);

    ResultClassEntity listarEspecieVolumenCortaAnualPermisible(Integer idPlanManejo, String tipoPlan);

    List<Anexo2Dto> ResultadosBuscarAnexo7NoMaderable(Integer idPlanDeManejo, String tipoPlan, Anexo2Dto data)throws Exception;

    List<List<Anexo2PGMFDto>> ResultadosPMFICAnexo3(Integer idPlanDeManejo, String tipoPlan, String codigoRecurso) throws Exception;

    List<List<Anexo3PGMFDto>> ResultadosPMFICAnexo4(Integer idPlanDeManejo, String tipoPlan)throws Exception;

    ResultClassEntity actualizarCensoForestal(CensoForestalEntity request) throws Exception;
    ResultClassEntity  AprovechamientoForestalNMResumen(Integer idPlanManejo, String tipoPlan,Integer tipoProceso) throws Exception;
    ResultClassEntity  ResultadoInventarioPorParcela(Integer idPlanManejo, String tipoPlan,Integer tipoProceso) throws Exception;
    List<Anexo2Dto>  ResultadoInventarioParcelaAgrupadoPorEspecie(Integer idPlanManejo, String tipoPlan,Integer tipoProceso,String nombreEspecie) throws Exception;
    ResultClassEntity actualizarPeriodoAprovechamiento(VolumenComercialPromedioDetalleDto request) throws Exception;
    List<ListaEspeciePagoDto>  listaEspeciePagoDto(Integer idPlanDeManejo, String tipoPlan,  Long pageSize ,Long offset) throws Exception;
    List<AprovechamientoRFNMDto> ResultadosAprovechamientoRFM(Integer idPlanManejo, String tipoPlan) throws Exception;
    //Stream<InfBasicaAereaDetalleDto> stream();
    List<ParametroValorEntity> listarPorPlanManejoParcelaCorta(Integer idPlanDeManejo)  throws Exception;
    List<ParametroValorEntity> listarPorPlanManejoFrenteCorta(Integer idPlanDeManejo)  throws Exception;

    List<Anexo2Dto>  resumenRecursoForestalMaderableDEMA(Integer idPlanManejo, String tipoPlan,Integer tipoProceso,String tipoRegistro) throws Exception;
}
