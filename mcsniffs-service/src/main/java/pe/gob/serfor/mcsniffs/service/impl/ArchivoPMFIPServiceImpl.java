package pe.gob.serfor.mcsniffs.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.TituloHabilitanteArea2Response;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultaInfractorDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultarRegenteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.DescargarPGMF.DescargarPGMFDto;
import pe.gob.serfor.mcsniffs.entity.Dto.ImpactoAmbientalPmfi.ImpactoAmbientalPmfiDto;
import pe.gob.serfor.mcsniffs.entity.Dto.ImpactoAmbientalPmfi.MedidasPmfiDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo2Dto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.repository.*;
import pe.gob.serfor.mcsniffs.service.ArchivoPMFIPService;
import pe.gob.serfor.mcsniffs.service.InformacionGeneralService;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;

import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service("ArchivoPMFIPService")
public class ArchivoPMFIPServiceImpl implements ArchivoPMFIPService{
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoPGMFServiceImpl.class);

    @Autowired
    TituloHabilitantePersonaRepository tituloHabilitantePersonaRepository;

    @Autowired
    InformacionGeneralDemaRepository informacionGeneralDemaRepository;

    @Autowired
    ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Autowired
    ImpactoAmbientalRepository impactoAmbientalRepository;

    @Autowired
    private InformacionGeneralDemaRepository infoGeneralDemaRepo;

    @Autowired
    InformacionGeneralRepository infoGeneralRepo;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    private FeignPideApi feignPideApi;

    @Autowired
    private CronogramaActividesRepository cronogramaActividadesRepository;

    @Autowired
    private PlanManejoRepository planManejoRepository;

    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
    Font titulo = new Font(Font.HELVETICA, 12f, Font.BOLD);
    Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
    static Font contenido3= new Font(Font.HELVETICA, 7f, Font.COURIER);
    static Font contenido5f = new Font(Font.HELVETICA, 5f, Font.COURIER);
    Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);

    Font normal = new Font(Font.HELVETICA, 10f);

    @Override
    public ByteArrayResource archivoConsolidadoPMFIP(DescargarPGMFDto obj, String token) throws Exception {
        try {
            File archivo = File.createTempFile("ConsolidadoPMFIP", ".pdf");
            FileOutputStream os = new FileOutputStream(archivo);

            return createPDFSolPanFor(os, obj, token,archivo);
        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - archivoConsolidadoPGMF"+e.getMessage());
            return null;
        }
    }

    public ByteArrayResource createPDFSolPanFor(FileOutputStream os, DescargarPGMFDto obj, String token, File archivo) throws Exception {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 40, 40);

        Rectangle rectangle = new Rectangle(842.0F,595.0F);
        rectangle = new Rectangle(842.0F,595.0F);

        Document documentSec14 = new Document(PageSize.A4,40,40,40,40);
        documentSec14.setMargins(60, 60, 40, 40);
        documentSec14.setPageSize(rectangle);

        Document document2 = new Document(PageSize.A4,40,40,40,40);
        document2.setMargins(60, 60, 40, 40);
        document2.setPageSize(rectangle);

        Document document3 = new Document(PageSize.A4,40,40,40,40);
        document3.setMargins(60, 60, 40, 40);
        document3.setPageSize(rectangle);

        try {
            Integer idPlanManejo = obj.getIdPlanManejo();
            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoProceso("PMFIP");
            ResultClassEntity planManejoPdf = planManejoRepository.ListarPlanManejoPdfs(param);
            if (planManejoPdf!=null && planManejoPdf.getData()!=null) {
                List<PlanManejoEntity> resultDet = (List<PlanManejoEntity>) planManejoPdf.getData();
                if (resultDet!=null && !resultDet.isEmpty()) {
                    for(PlanManejoEntity resultPlan: resultDet ){
                        cabeceraPagina = resultPlan.getTxCabeceraPdf();
                        piePagina = resultPlan.getTxPiePaginaPf();
                    }
                }
            }
            List<InputStream> list = new ArrayList<InputStream>();

            InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "PMFIPCONSCAR");
            if (inputStreamCaratula!=null) { list.add(inputStreamCaratula); }

            BaseFont bf_courier = BaseFont.createFont(BaseFont.COURIER, "Cp1252", false);

            HeaderFooter header = new HeaderFooter(
                    new Phrase(cabeceraPagina, subTitulo), false);
            header.setBorder(Rectangle.BOTTOM);
            header.setAlignment(Element.ALIGN_LEFT);
            document.setHeader(header);

            //Para agregar el Logo
            /*
            InputStream inputStreamLogo = archivo(obj.getIdPlanManejo(), "PGMFCONSLOGO");
            if (inputStreamLogo!=null) {
                Image imageLogo = Image.getInstance(inputStreamLogo.readAllBytes());
            }*/
            //

            HeaderFooter footer = new HeaderFooter(
                    new Phrase(  piePagina+"\n", new Font(bf_courier)), true);
            footer.setBorder(Rectangle.TOP);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.setFooter(footer);

            archivo = File.createTempFile("ConsolidadoPMFI_PP", ".pdf");
            os = new FileOutputStream(archivo);

            PdfWriter writer = PdfWriter.getInstance(document, os);
            PdfPTable tableGlobal = null;
            Paragraph preface = new Paragraph();
            document.setHeader(header);
            document.setFooter(footer);
            document.open();

            // SUB TITULO
            preface.add(new Paragraph(
                    "Anexo: \n Plan de Manejo Forestal Intermedio para Permiso de Aprovechamiento Forestal en Predios Privados",
                    subTitulo));

            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(obj.getIdPlanManejo());
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }

            // 1. INFORMACION GENERAL
            //log.info("ArchivoPMFIPServiceImpl - 1. INFORMACION GENERAL");
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("I.   INFORMACIÓN GENERAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableinfoGeneral = informacionGeneral( writer, obj, token, info.getNroTituloPropiedad(), info);
            document.add(tableinfoGeneral);
            PdfPTable tableinfoColindante = informacionGeneralColindante( writer, obj, token, info);
            document.add(tableinfoColindante);


            // 2. INFORMACION UNIDAD FORESTAL
            //log.info("ArchivoPMFIPServiceImpl - Informacion de la unidad Forestal");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("II.   INFORMACIÓN DE LA UNIDAD FORESTAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableInfoUnidadForestal = informacionUnidadForestal(writer, obj, token);
            document.add(tableInfoUnidadForestal);

            // 3. ORDENAMIENTO DE LA UNIDAD FORESTAL
            log.info("ArchivoPMFIPServiceImpl - Ordenamiento de la unidad Forestal");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("III.   ORDENAMIENTO DE LA UNIDAD FORESTAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableOrdenamientoUnidadForestal = ordenamientoUnidadForestal(writer, obj, token);
            document.add(tableOrdenamientoUnidadForestal);

            // 4. APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES
            log.info("ArchivoPMFIPServiceImpl - Aprovechamiento Maderables");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("IV.   APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable aprovechamientoForestalMaderable = aprovechamientoForestalMaderable(writer, obj, token);
            document.add(aprovechamientoForestalMaderable);

            // 5. APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES
            log.info("ArchivoPMFIPServiceImpl - Aprovechamiento Maderables");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("V.   APROVECHAMIENTO DE RECURSOS FORESTALES DIFERENTES A LA MADERA", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable aprovechamientoForestalNoMaderable = aprovechamientoForestalNoMaderable(writer, obj, token);
            document.add(aprovechamientoForestalNoMaderable);

            // 6. SISTEMA DE MANEJO Y LABORES SELVICULTURALES
            log.info("ArchivoPMFIPServiceImpl - sistema labores selviculturales");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("VI.   SISTEMA DE MANEJO Y LABORES SELVICULTURALES", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable sistemaManejoLaboresSelviculturales = sistemaManejoLaboresSelviculturales(writer, obj, token);
            document.add(sistemaManejoLaboresSelviculturales);

            // 7. MEDIDAS DE PROTECCION DEL LA UNIDAD MANEJO FORESTAL
            log.info("ArchivoPMFIPServiceImpl - Medidas proteccion unidad manejo forestal");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("VII.   MEDIDAS DE PROTECCIÓN DE LA UNIDAD MANEJO FORESTAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable medidasProteccionUnidadManejoForestal = medidasProteccionUnidadManejoForestal(writer, obj, token);
            document.add(medidasProteccionUnidadManejoForestal);

            // 8. DESCRIPCION DE LAS ACTIVIDADES DE APROVECHAMIENTO(equipos e insumos a utilizar)
            log.info("ArchivoPMFIPServiceImpl - Descripcion de las actividades de aprovechamiento");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("VIII.   DESCRIPCION DE LAS ACTIVIDADES DE APROVECHAMIENTO(equipos e insumos a utilizar)", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable actividadesAprovechamiento = actividadesAprovechamiento(writer, obj, token);
            document.add(actividadesAprovechamiento);

            // 9. IDENTIFICACION DE IMPACTOS AMBIENTALES NEGATIVOS Y ESTABLECIMIENTO DE MEDIDAS DE PREVENCION Y MITIGACION
            log.info("ArchivoPMFIPServiceImpl - Identificacion ambientales negativos, prevencion y mitigacion");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("IX.   IDENTIFICACION DE IMPACTOS AMBIENTALES NEGATIVOS Y ESTABLECIMIENTO DE MEDIDAS DE PREVENCION Y MITIGACION", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable impactoAmbientalMedidasPrevencion = impactoAmbientalMedidasPrevencion(writer, obj, token);
            document.add(impactoAmbientalMedidasPrevencion);

            // 10. CRONOGRAMA DE ACTIVIDADES
            preface = new Paragraph();
            Rectangle two = new Rectangle(1300.0F, 595.0F);
            document.setPageSize(two);
            document.setMargins(40, 40, 40, 40);
            document.newPage();
            log.info("ArchivoPGMFServiceImpl - X.   Cronograma de actividades");
            //preface.add(new Paragraph("X.   CRONOGRAMA DE ACTIVIDADES", subTitulo));
            //addEmptyLine(preface, 1);
            //document.add(preface);
            createTitulo(document, "X.", "CRONOGRAMA DE ACTIVIDADES");
            createSubTitulo(document, "", "Se indicaran en forma mensual un cronograma de las actividades para la ejecucion del PMFI");
            cronogramaActividades(document, obj);

            // ANEXOS
            document.newPage();
            preface = new Paragraph();
            preface.add(new Paragraph("Anexo A: \n Mapa de ubicacion de la UMF", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            createSubTitulo(document, "", "Se debe elaborar un mapa señalando como minimo los limites y vértices, rutas de acceso" +
                    "y la ubicación de la unidad de manejo para el aprovechamiento forestal maderable y de productos forestales diferentes a la madera, en coordenadatas UTM");

            document.close();
            os.flush();
            os.close();

            /*se  convierte el pdf generado para unir con otros pdf */
            byte[] fileContent = Files.readAllBytes(archivo.toPath());
            InputStream is = new ByteArrayInputStream(fileContent);
            //List<InputStream> list = new ArrayList<InputStream>();
            list.add(is);

            InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "PMFIPMapa1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }


            /*Segunda parte*/
            File sec15_2 = File.createTempFile("sec15_2", ".pdf");
            FileOutputStream os15_2 = new FileOutputStream(sec15_2);

            PdfWriter writerSec15_2 = PdfWriter.getInstance(document2, os15_2);
            document2.open();

            preface = new Paragraph();
            preface.add(new Paragraph("Anexo B: \n Detalle del resultado del censo forestal (inventario al 100%) de las especies maderables de interés", subTitulo));
            addEmptyLine(preface, 1);
            document2.add(preface);
            PdfPTable anexoB = anexoB(writer, obj);
            document2.add(anexoB);

            preface = new Paragraph();
            preface.add(new Paragraph("Anexo C: \n Detalle de volumenes comerciales diferentes a la madera (Resultados del mateo por anexo o secto)", subTitulo));
            addEmptyLine(preface, 1);
            document2.add(preface);
            PdfPTable anexoC = anexoC(writer, obj);
            document2.add(anexoC);

            document2.close();
            os.flush();
            os.close();

            byte[] fileContent2 = Files.readAllBytes(sec15_2.toPath());
            InputStream is2 = new ByteArrayInputStream(fileContent2);
            //List<InputStream> list = new ArrayList<InputStream>();
            list.add(is2);

            //Tercera parte
            File sec15_3_9 = File.createTempFile("sec15_3_9", ".pdf");
            FileOutputStream os15_3_9 = new FileOutputStream(sec15_3_9);

            PdfWriter writerSec15_3_9 = PdfWriter.getInstance(document3, os15_3_9);
            document3.open();

            createSubSubTitulo(document3, "", "Anexo D");
            createSubSubTitulo(document3, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

            pintarTablaAnexoComplementario(document3, idPlanManejo,"PMFIP","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

            document3.close();
            os15_3_9.flush();
            os15_3_9.close();

            // Leer el contenido del archivo PDF generado
            byte[] fileContentSec16 = Files.readAllBytes(sec15_3_9.toPath());
            InputStream isSec16 = new ByteArrayInputStream(fileContentSec16);
            list.add(isSec16);

            /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"PMFIP","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

            if (inputStreamDocComplement!=null) {
                for (PlanManejoArchivoEntity obj2 : inputStreamDocComplement) {
                    InputStream isSec14_3 = obtenerArchivoxIdArchivo(idPlanManejo,obj2.getIdArchivo());
                    list.add(isSec14_3);
                }
            }
            /**/
            // Documentos del regente
            InputStream inputStreamContratoTitular = obtenerArchivoporCodigo(idPlanManejo, "PGMF01C");
            if (inputStreamContratoTitular!=null) { list.add(inputStreamContratoTitular); }

            InputStream inputStreamCertificadoHabilidad = obtenerArchivoporCodigo(idPlanManejo, "PGMF01CR");
            if (inputStreamCertificadoHabilidad!=null) { list.add(inputStreamCertificadoHabilidad); }

            InputStream inputStreamRegistroRegente = obtenerArchivoporCodigo(idPlanManejo, "PGMFREGREGTR");
            if (inputStreamRegistroRegente!=null) { list.add(inputStreamRegistroRegente); }

            /*Se crea un nuevo documento para unir todos los pdfs*/
            File consolidadoPMFIP = File.createTempFile("consolidado", ".pdf");
            OutputStream outputStream =  new FileOutputStream(consolidadoPMFIP);

            mergePdf(list, outputStream);
            byte[] fileContent3 = Files.readAllBytes(consolidadoPMFIP.toPath());


            return new ByteArrayResource(fileContent3);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createPDFSolPanFor"+e.getMessage());
            e.printStackTrace();
        } finally {
            document.close();
        }

        return new ByteArrayResource(null);
    }


    private InputStream obtenerArchivoporCodigo(Integer idPlanManejo, String tipoDocumento) throws Exception {
        InputStream inputStream = null;
        try {
            List<PlanManejoArchivoDto> items = this.planManejoRepository.listarPlanManejoArchivoTipoDocumentoListar(idPlanManejo, null, null,tipoDocumento,null);
            if(!items.isEmpty()){
                PlanManejoArchivoDto item = items.get(0);
                inputStream = new ByteArrayInputStream(item.getDocumento());
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }
        return inputStream;
    }
    private InputStream obtenerArchivoxIdArchivo(Integer idPlanManejo,Integer idArchivo) throws Exception {
        InputStream inputStream = null;
        try {
            List<PlanManejoArchivoDto> items_ = this.planManejoRepository.listarPlanManejoArchivoTipoDocumentoListar(idPlanManejo, idArchivo,null,null,null);
            if(!items_.isEmpty()){
                PlanManejoArchivoDto item = items_.get(0);
                inputStream = new ByteArrayInputStream(item.getDocumento());
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }
        return inputStream;
    }
    private  List<PlanManejoArchivoEntity> obtenerArchivosAnexoComplementario(Integer idPlanManejo,String tipoProceso,String tipoDocumentos) throws Exception {
        List<PlanManejoArchivoEntity> items = new ArrayList<PlanManejoArchivoEntity>();

        try {

            String tipoDocumento = tipoDocumentos;

            PlanManejoArchivoEntity planManejoArchivoEntity = new PlanManejoArchivoEntity();
            planManejoArchivoEntity.setIdPlanManejo(idPlanManejo);
            planManejoArchivoEntity.setCodigoTipo(tipoProceso);
            planManejoArchivoEntity.setTipoDocumento(tipoDocumento);
            items = (List<PlanManejoArchivoEntity>) planManejoRepository.listarPlanManejoAnexoArchivo(planManejoArchivoEntity).getData();


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }

        return items;

    }
    private void pintarTablaAnexoComplementario(Document document, Integer idPlanManejo, String tipoProceso, String tipoDocumentos){
        try {
            PlanManejoArchivoEntity planManejoArchivoEntity = new PlanManejoArchivoEntity();
            planManejoArchivoEntity.setIdPlanManejo(idPlanManejo);
            planManejoArchivoEntity.setCodigoTipo(tipoProceso);
            planManejoArchivoEntity.setTipoDocumento(tipoDocumentos);
            ResultClassEntity result = planManejoRepository.listarPlanManejoAnexoArchivo(planManejoArchivoEntity);

            List<PlanManejoArchivoEntity> lista = new ArrayList<>();
            if (result!=null && result.getSuccess()) {

                lista = (List<PlanManejoArchivoEntity>) result.getData();
            }
            PdfPTable table = new PdfPTable(4);
            float[] medidaCeldas = {1.20f, 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Item", 1, table);
            setearBodyStatic("Justificación", 1, table);
            setearBodyStatic("Asunto", 1, table);
            setearBodyStatic("Acápite", 1, table);

            if (lista!=null && !lista.isEmpty()) {
                for (PlanManejoArchivoEntity e : lista) {
                    setearBodyData(e.getItem() == null ? "" : e.getItem(), 1, table);
                    setearBodyData(e.getDescripcion()== null ? "" : e.getDescripcion(), 1, table);
                    setearBodyData(e.getAsunto() == null ? "" : e.getAsunto(), 1, table);
                    setearBodyData(e.getAcapite() == null ? "" : e.getAcapite(), 1, table);
                }
            }
            document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - pintarTablaAnexoComplementario"+e.getMessage());
            e.printStackTrace();
        }
    }


    public PdfPTable informacionGeneral( PdfWriter writer, DescargarPGMFDto obj, String token, String sector, InformacionGeneralDto infoGeneral) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(5);
        String namePredio = null;

        try {
            TituloHabilitantePersona info = new TituloHabilitantePersona();
            List<TituloHabilitantePersona> listInfo = new ArrayList<>();
            TituloHabilitantePersona regenteData = new TituloHabilitantePersona();

            TituloHabilitantePersonaInput titHabilitante = new TituloHabilitantePersonaInput();
            titHabilitante.setIdPlanManejo(obj.getIdPlanManejo());
            ResultClassEntity result =  tituloHabilitantePersonaRepository.listarTituloHabilitantePersona(titHabilitante);

            if (result != null && result.getSuccess() && result.getData() != null) {
                listInfo = (List<TituloHabilitantePersona>) result.getData();
                if(listInfo!=null && !listInfo.isEmpty()){
                    for(TituloHabilitantePersona habilitante: listInfo){
                        if(habilitante.getCodigo().equalsIgnoreCase("PERTIRETIT")){
                            if(habilitante.getTipoPersona().equalsIgnoreCase("TPERNATU")){
                                namePredio = habilitante.getNombres() + ' ' + habilitante.getApellidoPaterno() +' '+ habilitante.getApellidoMaterno();
                            } else {
                                namePredio = habilitante.getRazonSocial();
                            }
                            info.setDepartamento(habilitante.getDepartamento());
                            info.setProvincia(habilitante.getProvincia());
                            info.setDistrito(habilitante.getDistrito());
                            //info.setDepartamento(habilitante.getDepartamento());
                        }
                    }
                    //Setear data de Regente
                    regenteData = listInfo.stream().filter(x->x.getCodigo().equals("PERTIREREG")).findFirst().get();
                }
            }

            //Obtener licencia del regente
            String licenciaRegente = "";
            if (infoGeneral.getIdRegenteForestal() != null) {
                try {
                    ConsultaInfractorDto dto = new ConsultaInfractorDto();
                    ConsultarRegenteDto consulregente = feignPideApi.consultarRegente(token, dto);

                    if (consulregente != null && consulregente.getDataService() != null) {
                        for (ConsultarRegenteDto.Regente i : consulregente.getDataService()) {
                            if (i.getId().equals(infoGeneral.getIdRegenteForestal())) {
                                licenciaRegente = i.getNumeroLicencia();
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("ArchivoPMFIPServiceImpl - informacionGeneral - consultarRegente " + e.getMessage());
                }
            }

            System.out.println("informacionGeneral");
            setearBodyStatic("1.1. Nombre del Titular del Predio Privado", 2, table);
            setearBodyData(namePredio == null ? "":namePredio,3,table);

            setearSubTitle("1.2. Ubicación del predio privado", 5, table);
            float[] medidaCeldasMorfologica = { 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasMorfologica);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStaticLight("Departamento", 1, table);
            setearBodyStaticLight("Provincia", 1, table);
            setearBodyStaticLight("Distrito", 1, table);
            setearBodyStaticLight("Caserio, centro poblado o sector", 2, table);

            if(info.getDepartamento() != null){
                setearBodyData(info.getDepartamento() == null ? "" : info.getDepartamento(), 1, table);
                setearBodyData(info.getProvincia() == null ? "" : info.getProvincia(), 1, table);
                setearBodyData(info.getDistrito() == null ? "" : info.getDistrito(), 1, table);
                setearBodyData(sector, 2, table);
            }

            setearSubTitle("1.2.1. Del Regente Forestal del PMFI", 5, table);
            float[] medidaCeldasRegente = { 01.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasRegente);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStaticLight("Número de DNI", 2, table);
            setearBodyData(regenteData.getNumeroDocumento() == null ? "" : regenteData.getNumeroDocumento(), 3, table);

            setearBodyStaticLight("Nombre del Regente Forestal del PMFI", 2, table);
            String nombreRegente = Objects.equals(regenteData.getNombres(), null) ? "" : regenteData.getNombres() + ' ' + regenteData.getApellidoPaterno() +' '+ regenteData.getApellidoMaterno();
            setearBodyData(nombreRegente, 3, table);

            setearBodyStaticLight("Número de Inscripción", 2, table);
            setearBodyData(licenciaRegente == null ? "" : licenciaRegente, 3, table);

            setearBodyStaticLight("Contrato Suscrito por el Titular", 2, table);
            setearBodyData(infoGeneral.getContratoSuscritoTitularTituloHabilitante() == null ? "" : infoGeneral.getContratoSuscritoTitularTituloHabilitante(), 3, table);

            setearBodyStaticLight("Certificado de Habilitación Profesional", 2, table);
            setearBodyData(infoGeneral.getCertificadoHabilitacionRegente() == null ? "" : infoGeneral.getCertificadoHabilitacionRegente(), 3, table);

            setearBodyStaticLight("Domicilio Legal", 2, table);
            setearBodyData(infoGeneral.getDomicilioLegalRegente() == null ? "" : infoGeneral.getDomicilioLegalRegente(), 3, table);



            setearSubTitle("1.3. Puntos de ubicación en coordenadas UTM del predio privado (Zona..., Datum...,Horizontal...)", 5, table);
            float[] medidaCeldasGeography = { 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasGeography);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);
            setearBodyStaticLight("Titular (es)", 1, table);
            setearBodyStaticLight("Punto", 1, table);
            setearBodyStaticLight("Este(E)", 1, table);
            setearBodyStaticLight("Norte(N)", 1, table);
            setearBodyStaticLight("Referencia", 1, table);

            Map<Object, Object> dtos = new HashMap<>();
            ResultClassEntity resultadoVertice = planManejoGeometriaService.encontrarGeometriasTH(obj.getIdPlanManejo(), false);

            if (resultadoVertice.getData() != null) {
                dtos = (Map<Object, Object>) resultadoVertice.getData();
                TituloHabilitanteArea2Response respuesta = (TituloHabilitanteArea2Response) dtos.get("TPVERTCOMUNIDAD");

                Integer point = 1;

                if (respuesta.getFeatures() != null) {
                    respuesta.getFeatures().sort((a, b) -> {
                        // Obtener el valor de 'vertice' o 'ID' de 'a' y 'b'
                        String verticeA = (String) (a.getProperties().get("vertice") != null ? a.getProperties().get("vertice") : a.getProperties().get("ID"));
                        String verticeB = (String) (b.getProperties().get("vertice") != null ? b.getProperties().get("vertice") : b.getProperties().get("ID"));
                        return Integer.compare(Integer.parseInt(verticeA), Integer.parseInt(verticeB));
                    });
                    for (Object feature : respuesta.getFeatures()) {
                        String este = "";
                        String norte = "";
                        if (feature instanceof TituloHabilitanteArea2Response.Detalle) {
                            TituloHabilitanteArea2Response.Detalle detalle = (TituloHabilitanteArea2Response.Detalle) feature;
                            Map<String, Object> propertiesGeoDto = (Map<String, Object>) detalle.getProperties();
                            Geometry geometry = (Geometry) detalle.getGeometry();

                            Coordinate[] listaCoordinates = (Coordinate[]) geometry.getCoordinates();
                            String valorVertice = "";
                            String valorReferencia = "";
                            String vertice = propertiesGeoDto.get("vertice") != null
                                    ? propertiesGeoDto.get("vertice").toString()
                                    : "";
                            if (vertice.equals(""))
                                valorVertice = propertiesGeoDto.get("ID") != null
                                        ? propertiesGeoDto.get("ID").toString()
                                        : "";
                            else
                                valorVertice = vertice;

                            String observacion = propertiesGeoDto.get("referencia") != null
                                    ? propertiesGeoDto.get("referencia").toString()
                                    : "";

                            if (observacion.equals(""))
                                valorReferencia = propertiesGeoDto.get("observacion") != null
                                        ? propertiesGeoDto.get("observacion").toString()
                                        : "";
                            else
                                valorReferencia = observacion;

                            Double d = DocUtil.convertirObjectToDouble(listaCoordinates[0].getX());
                            este = DocUtil.convertDoubleToFourDecimals(d);
                            d = DocUtil.convertirObjectToDouble(listaCoordinates[0].getY());
                            norte = DocUtil.convertDoubleToFourDecimals(d);
                            setearRowsColspanData(detalle.getNombreTitular(), 1, 1, table);
                            setearRowsColspanData(valorVertice, 1, 1, table);
                            setearRowsColspanData(este, 1, 1, table);
                            setearRowsColspanData(norte, 1, 1, table);
                            setearRowsColspanData(valorReferencia, 1, 1, table);
                        }

                        point++;
                    }
                }
            }

            System.out.println("informacionGeneral");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - informacionGeneral"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable informacionGeneralColindante(PdfWriter writer, DescargarPGMFDto obj, String token, InformacionGeneralDto infoGeneral){
        PdfPTable tableLimites = new PdfPTable(3);
        try{
                float[] medidaCeldasLimites = { 1.00f, 1.20f, 1.20f };
                try {
                    tableLimites.setWidths(medidaCeldasLimites);
                } catch (DocumentException e) {
                }
                tableLimites.setWidthPercentage(95);

                setearSubTitle("1.4. Colindancia y limites del predio privado", 3, tableLimites);

                setearBodyStaticLight(" ", 1, tableLimites);
                setearBodyStaticLight("Colindantes (precisar el nombre de las personas propietarias de predios con las que colinda)", 1, tableLimites);
                setearBodyStaticLight("Limites (precisar el nombre del rio, quebrada, camino u otros con los que limita)", 1, tableLimites);

                if(!infoGeneral.getLstUmf().isEmpty()){
                    for(InformacionGeneralDetalle infoDetalle: infoGeneral.getLstUmf()){
                        setearBodyData(infoDetalle.getCodigo() == null ? "" : infoDetalle.getCodigo(), 1, tableLimites);
                        setearBodyData(infoDetalle.getDescripcion() == null ? "" : infoDetalle.getDescripcion().toString(), 1, tableLimites);
                        setearBodyData(infoDetalle.getDetalle() == null ? "" : infoDetalle.getDetalle().toString(), 1, tableLimites);
                    }
                }
            } catch (Exception e) {
                log.error("ArchivoPMFIPServiceImpl - informacionUnidadForestal"+e.getMessage());
                e.printStackTrace();
            }

        return tableLimites;
    }

    public PdfPTable informacionUnidadForestal(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(4);

        try {
            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(obj.getIdPlanManejo());
            request.setTipoGeometria("TPAREAUMF");
            ResultClassEntity resultGeom = planManejoGeometriaService.encontrarGeometrias(request);
            Double areaTotal = 0.00;
            if (resultGeom.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) resultGeom.getData();
                if (data.containsKey("TPAREAUMF")) {
                    Object tpAreaUmfObject = data.get("TPAREAUMF");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        for (PlanManejoGeometriaResponse.Detalle detalle : features) {
                            Double areaToSum = detalle.getArea();
                            areaTotal+= areaToSum;
                        }
                    }
                }
                areaTotal = areaTotal/10000;
            }

            System.out.println("informacionUnidadForestal");
            setearBodyStatic("1. Area total de la UMF (ha)", 2, table);
            setearBodyData(convertDoubleToFourDecimals(areaTotal),2,table);

            setearSubTitle("2. Puntos de ubicacion en coordenadas UTM de la UMF (Zona..., Datum..., Horizontal...)", 4, table);
            float[] medidaCeldasMorfologica = { 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasMorfologica);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStaticLight("Punto", 1, table);
            setearBodyStaticLight("Este (E)", 1, table);
            setearBodyStaticLight("Norte (N)", 1, table);
            setearBodyStaticLight("Referencia", 1, table);

            //Listar vertices
            List<VerticeResponse> lista = new ArrayList<>();
            ResultClassEntity resultadoVertice = planManejoGeometriaService.encontrarVerticesPor(obj.getIdPlanManejo(), "TPVERUMF");
            if (resultadoVertice.getData() != null) {
                lista = (List<VerticeResponse>) resultadoVertice.getData();
                Integer point = 1;
                for (VerticeResponse e : lista) {
                    String este = "";
                    String norte = "";
                    if (e.getVertices() != null) {
                        // Iterar sobre las propiedades de cada vértice
                        for (Object vertex : e.getVertices()) {
                            if (vertex instanceof Map) {
                                Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                                Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap
                                        .get("properties");
                                Map<String, Object> geometry = (Map<String, Object>) vertexMap.get("geometry");

                                List<Object> listaCoordinates = (List<Object>) geometry.get("coordinates");

                                String valorVertice = "";
                                String valorReferencia = "";
                                String vertice = propertiesGeoDto.get("vertice") != null
                                        ? propertiesGeoDto.get("vertice").toString()
                                        : "";
                                if (vertice.equals(""))
                                    valorVertice = propertiesGeoDto.get("ID") != null
                                            ? propertiesGeoDto.get("ID").toString()
                                            : "";
                                else
                                    valorVertice = vertice;

                                String observacion = propertiesGeoDto.get("referencia") != null
                                        ? propertiesGeoDto.get("referencia").toString()
                                        : "";

                                if (observacion.equals(""))
                                    valorReferencia = propertiesGeoDto.get("observacion") != null
                                            ? propertiesGeoDto.get("observacion").toString()
                                            : "";
                                else
                                    valorReferencia = observacion;

                                if (listaCoordinates != null && listaCoordinates.size() > 0) {
                                    Double d = DocUtil.convertirObjectToDouble(listaCoordinates.get(0));
                                    este = DocUtil.convertDoubleToFourDecimals(d);
                                }
                                if (listaCoordinates != null && listaCoordinates.size() > 1) {
                                    Double d = DocUtil.convertirObjectToDouble(listaCoordinates.get(1));
                                    norte = DocUtil.convertDoubleToFourDecimals(d);
                                }
                                setearRowsColspanData(point.toString(), 1, 1, table);
                                setearRowsColspanData(este, 1, 1, table);
                                setearRowsColspanData(norte, 1, 1, table);
                                setearRowsColspanData(valorReferencia, 1, 1, table);
                            }
                            point++;
                        }
                    }
                }
            }

            System.out.println("informacionUnidadForestal");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - informacionUnidadForestal"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable ordenamientoUnidadForestal(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(3);

        try {
            System.out.println("ordenamientoUnidadForestal");
            float[] medidaCeldasMorfologica = { 0.3f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasMorfologica);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("N°", 1, table);
            setearBodyStatic("Unidades de Ordenamiento de la UMF", 1, table);
            setearBodyStatic("Superficie (ha)", 1, table);

            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(obj.getIdPlanManejo());
            request.setTipoGeometria("TPORD");
            ResultClassEntity result = planManejoGeometriaService.encontrarGeometrias(request);

            if (result.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result.getData();
                Double total = 0.00;
                if (data.containsKey("TPORD")) {
                    Object tpAreaUmfObject = data.get("TPORD");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        Integer index = 1;
                        for (PlanManejoGeometriaResponse.Detalle detalle : features) {
                            String categoria = "";
                            Map<String, Object> properties = detalle.getProperties();
                            categoria = properties.containsKey("denomina") ? properties.get("denomina").toString() : "";
                            Double area = detalle.getArea()/10000;
                            setearRowsColspanData(index.toString(), 1, 1, table);
                            setearRowsColspanData(categoria, 1, 1, table);
                            setearRowsColspanData(convertDoubleToFourDecimals(area), 1, 1, table);
                            total += detalle.getArea();
                            index++;
                        }
                    }

                    total = total/10000;
                    setearRowsColspanData("Total ", 1, 2, table);
                    setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(total)), 1, 1, table);
                }
            }
            System.out.println("ordenamientoUnidadForestal");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - ordenamientoUnidadForestal"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable aprovechamientoForestalMaderable(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(6);

        try {
            System.out.println("aprovechamientoForestalMaderable");
            float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.20f, 1.00f, 0.80f, 1.20f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Especie", 1, 2, table);
            setearRowsColspanStatic("N° de árboles censados", 2, 1, table);
            setearRowsColspanStatic("Árboles aprovechables", 1, 2, table);
            setearRowsColspanStatic("N° de árboles semilleros", 2, 1, table);

            setearRowsColspanStatic("Nombre Común", 1, 1, table);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table);

            setearRowsColspanStatic("N° de árboles", 1, 1, table);
            setearRowsColspanStatic("Volumen comercial m3(r)", 1, 1, table);
            /*
            List<Anexo2Dto> listaAnexo = censoForestalRepository.resumenRecursoForestalMaderableDEMA(
                    idPlanManejo,
                    "DEMA", 3, "TCENCEN");

            if (lstInfraServicio != null && !lstInfraServicio.isEmpty()) {
                for (InfBasicaAereaDetalleDto element : lstInfraServicio) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableInfraServicio);
                    setearBodyData(element.getNombre() == null ? "" : element.getNombre(), 1, tableInfraServicio);
                    setearBodyData(element.getObservaciones() == null ? "" : element.getObservaciones(), 1, tableInfraServicio);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getAcceso() == null ? "" : element.getAcceso(), 1, tableInfraServicio);
                }
            }*/
            setearBodyStatic("Total", 2, table);
            setearBodyData("", 1, table);
            System.out.println("aprovechamientoForestalMaderable");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - aprovechamientoForestalMaderable"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable aprovechamientoForestalNoMaderable(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(6);

        try {
            System.out.println("aprovechamientoForestalNoMaderable");
            float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.20f, 1.00f, 0.80f, 1.20f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Especie", 1, 2, table);
            setearRowsColspanStatic("N° de individuos / Área productiva (m2)", 2, 1, table);
            setearRowsColspanStatic("Productos a extraer (Nombre)", 2, 1, table);
            setearRowsColspanStatic("Producto Aprovechabble", 1, 2, table);

            setearRowsColspanStatic("Nombre Común", 1, 1, table);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table);

            setearRowsColspanStatic("Unidad de medida", 1, 1, table);
            setearRowsColspanStatic("Cantidad de producto", 1, 1, table);

            /*if (lstInfraServicio != null && !lstInfraServicio.isEmpty()) {
                for (InfBasicaAereaDetalleDto element : lstInfraServicio) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableInfraServicio);
                    setearBodyData(element.getNombre() == null ? "" : element.getNombre(), 1, tableInfraServicio);
                    setearBodyData(element.getObservaciones() == null ? "" : element.getObservaciones(), 1, tableInfraServicio);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getAcceso() == null ? "" : element.getAcceso(), 1, tableInfraServicio);
                }
            }*/
            setearBodyStatic("Total", 1, table);
            setearBodyData("", 1, table);
            System.out.println("aprovechamientoForestalNoMaderable");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - aprovechamientoForestalNoMaderable"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable sistemaManejoLaboresSelviculturales(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(6);

        try {
            System.out.println("sistemaManejoLaboresSelviculturales");
            float[] medidaCeldasInfraServicion = { 1.40f, 1.20f, 1.00f, 1.00f, 1.00f, 1.00f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Labores Selviculturales", 1, 6, table);

            setearRowsColspanStatic("Actividades", 1, 1, table);
            setearRowsColspanStatic("Descripción", 1, 1, table);
            setearRowsColspanStatic("Equipos", 1, 1, table);
            setearRowsColspanStatic("Insumos", 1, 1, table);
            setearRowsColspanStatic("Personal", 1, 1, table);
            setearRowsColspanStatic("Observaciones", 1, 1, table);

            List<ActividadSilviculturalDetalleDto> infoGeneralList = new ArrayList<>();
            ResultClassEntity<ActividadSilviculturalDto> resultInfo =  actividadSilviculturalRepository.ListarActividadSilviculturalFiltroTipo(obj.getIdPlanManejo(), "12");

            if (resultInfo != null && resultInfo.getData() !=null && resultInfo.getData().getListaDetalle() != null) {
               infoGeneralList = resultInfo.getData().getListaDetalle();
                if(infoGeneralList!=null && !infoGeneralList.isEmpty()){
                            for(ActividadSilviculturalDetalleDto infoDetalle: infoGeneralList) {
                                setearBodyData(infoDetalle.getActividad() == null ? "" : infoDetalle.getActividad(), 1, table);
                                setearBodyData(infoDetalle.getDescripcionDetalle() == null ? "" : infoDetalle.getDescripcionDetalle().toString(), 1,table);
                                setearBodyData(infoDetalle.getEquipo() == null ? "" : infoDetalle.getEquipo().toString(), 1,table);
                                setearBodyData(infoDetalle.getInsumo() == null ? "" : infoDetalle.getInsumo().toString(), 1,table);
                                setearBodyData(infoDetalle.getPersonal() == null ? "" : infoDetalle.getPersonal().toString(), 1,table);
                                setearBodyData(infoDetalle.getObservacionDetalle() == null ? "" : infoDetalle.getObservacionDetalle().toString(), 1,table);
                            }
                    }
            }
            System.out.println("sistemaManejoLaboresSelviculturales");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - aprovechamientoForestalNoMaderable"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable medidasProteccionUnidadManejoForestal(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(2);

        try {
            System.out.println("medidasProteccionUnidadManejoForestal");
            float[] medidaCeldasMorfologica = { 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasMorfologica);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Medidas", 1, table);
            setearBodyStatic("Descripción", 1, table);

            ImpactoAmbientalPmfiDto listInfo = new ImpactoAmbientalPmfiDto();

            MedidasPmfiDto medidasPmfiDto = new MedidasPmfiDto();
            medidasPmfiDto.setCodigoImpactoAmbiental("PMFIMP");
            medidasPmfiDto.setCodigoImpactoAmbientalDet("PMFIMPPRO");
            medidasPmfiDto.setIdPlanManejo(obj.getIdPlanManejo());
            ResultClassEntity resultInfoAmbiental =  impactoAmbientalRepository.ListarImpactoAmbientalPmfi(medidasPmfiDto);

            if (resultInfoAmbiental != null && resultInfoAmbiental.getSuccess() && resultInfoAmbiental.getData() != null) {
                listInfo = (ImpactoAmbientalPmfiDto) resultInfoAmbiental.getData();
                if(listInfo!=null && !listInfo.getDetalle().isEmpty()){
                    for(ImpactoAmbientalDetalleEntity listDetalle: listInfo.getDetalle()){
                        setearBodyData(listDetalle.getMedidasProteccion() == null ? "" : listDetalle.getMedidasProteccion(), 1, table);
                        setearBodyData(listDetalle.getDescripcion() == null ? "" : listDetalle.getDescripcion().toString(), 1,table);
                    }
                }
            }
            System.out.println("medidasProteccionUnidadManejoForestal");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - medidasProteccionUnidadManejoForestal"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable actividadesAprovechamiento(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(5);

        try {
            System.out.println("actividadesAprovechamiento");
            float[] medidaCeldasInfraServicion = { 1.20f, 1.00f, 1.00f, 1.00f, 1.00f};
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            List<ActividadSilviculturalDetalleDto> infoGeneralList = new ArrayList<>();
            List<ActividadSilviculturalDetalleDto> infoGeneralListMad = null;
            List<ActividadSilviculturalDetalleDto> infoGeneralListNoMad = null;
            ResultClassEntity<ActividadSilviculturalDto> resultInfo =  actividadSilviculturalRepository.ListarActividadSilviculturalFiltroTipo(obj.getIdPlanManejo(), "13");

            //Carga Tipos Modalidad
            if (resultInfo != null && resultInfo.getData() !=null && resultInfo.getData().getListaDetalle() != null) {
                infoGeneralList = resultInfo.getData().getListaDetalle();
                if(infoGeneralList!=null && !infoGeneralList.isEmpty()){
                    infoGeneralListMad = infoGeneralList.stream().filter(i -> i.getIdTipoTratamiento().equalsIgnoreCase("AAEAM")).collect(Collectors.toList());
                    infoGeneralListNoMad = infoGeneralList.stream().filter(i -> i.getIdTipoTratamiento().equalsIgnoreCase("AAEANM")).collect(Collectors.toList());
                }
            }

            setearRowsColspanStatic("Actividades", 1, 1, table);
            setearRowsColspanStatic("Descripcion del sistema a utilizar", 1, 1, table);
            setearRowsColspanStatic("Equipos e insumos a utilizar", 1, 1, table);
            setearRowsColspanStatic("Personal requerido", 1, 1, table);
            setearRowsColspanStatic("Observaciones", 1, 1, table);

            setearBodyDataBold("Aprovechamiento Maderable", 5, table);

            if(infoGeneralListMad!=null && !infoGeneralListMad.isEmpty()){
                for(ActividadSilviculturalDetalleDto infoGeneralMad: infoGeneralListMad) {
                    setearBodyData(infoGeneralMad.getActividad() == null ? "" : infoGeneralMad.getActividad(), 1, table);
                    setearBodyData(infoGeneralMad.getDescripcionDetalle() == null ? "" : infoGeneralMad.getDescripcionDetalle().toString(), 1,table);
                    setearBodyData(infoGeneralMad.getEquipo() == null ? "" : infoGeneralMad.getEquipo().toString(), 1,table);
                    setearBodyData(infoGeneralMad.getPersonal() == null ? "" : infoGeneralMad.getPersonal().toString(), 1,table);
                    setearBodyData(infoGeneralMad.getObservacionDetalle() == null ? "" : infoGeneralMad.getObservacionDetalle().toString(), 1,table);
                }
            }

            setearBodyDataBold("Aprovechamiento de productos forestales diferentes a la madera", 6, table);

            if(infoGeneralListNoMad!=null && !infoGeneralListNoMad.isEmpty()){
                for(ActividadSilviculturalDetalleDto infoGeneralNoMad: infoGeneralListNoMad) {
                    setearBodyData(infoGeneralNoMad.getActividad() == null ? "" : infoGeneralNoMad.getActividad(), 1, table);
                    setearBodyData(infoGeneralNoMad.getDescripcionDetalle() == null ? "" : infoGeneralNoMad.getDescripcionDetalle().toString(), 1,table);
                    setearBodyData(infoGeneralNoMad.getEquipo() == null ? "" : infoGeneralNoMad.getEquipo().toString(), 1,table);
                    setearBodyData(infoGeneralNoMad.getPersonal() == null ? "" : infoGeneralNoMad.getPersonal().toString(), 1,table);
                    setearBodyData(infoGeneralNoMad.getObservacionDetalle() == null ? "" : infoGeneralNoMad.getObservacionDetalle().toString(), 1,table);
                }
            }
            System.out.println("actividadesAprovechamiento");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - actividadesAprovechamiento"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable impactoAmbientalMedidasPrevencion(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(3);

        try {
            System.out.println("impactoAmbientalMedidasPrevencion");
            float[] medidaCeldasMorfologica = { 1.20f, 1.20f, 1.40f };
            try {
                table.setWidths(medidaCeldasMorfologica);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Actividades que generan impacto", 1, table);
            setearBodyStatic("Descripción del impacto", 1, table);
            setearBodyStatic("Medidas de Prevencion y/o mitigacion, incluido el manejo de residuos solidos", 1, table);

            ImpactoAmbientalPmfiDto listInfo = new ImpactoAmbientalPmfiDto();

            MedidasPmfiDto medidasPmfiDto = new MedidasPmfiDto();
            medidasPmfiDto.setCodigoImpactoAmbiental("PMFIIA");
            medidasPmfiDto.setCodigoImpactoAmbientalDet("PMFIIAMIT");
            medidasPmfiDto.setIdPlanManejo(obj.getIdPlanManejo());
            ResultClassEntity resultInfoAmbiental =  impactoAmbientalRepository.ListarImpactoAmbientalPmfi(medidasPmfiDto);

            if (resultInfoAmbiental != null && resultInfoAmbiental.getSuccess() && resultInfoAmbiental.getData() != null) {
                listInfo = (ImpactoAmbientalPmfiDto) resultInfoAmbiental.getData();
                if(listInfo!=null && !listInfo.getDetalle().isEmpty()){
                    for(ImpactoAmbientalDetalleEntity listDetalle: listInfo.getDetalle()){
                        setearBodyData(listDetalle.getActividad() == null ? "" : listDetalle.getActividad(), 1, table);
                        setearBodyData(listDetalle.getDescripcion() == null ? "" : listDetalle.getDescripcion(), 1, table);
                        setearBodyData(listDetalle.getMedidasProteccion() == null ? "" : listDetalle.getMedidasProteccion(), 1,table);
                    }
                }
            }

            System.out.println("impactoAmbientalMedidasPrevencion");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - impactoAmbientalMedidasPrevencion"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public void cronogramaActividades(Document document, DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(4);

        try {
            // ------DATA-------//
            CronogramaActividadEntity request = new CronogramaActividadEntity();
            request.setIdPlanManejo(obj.getIdPlanManejo());
            request.setCodigoProceso("PMFIP");
            ResultEntity<CronogramaActividadEntity> resultCronograma = cronogramaActividadesRepository
                    .listarCronogramaActividad(request);
            List<CronogramaActividadEntity> listaCronogramaPlan = new ArrayList<>();
            List<CronogramaActividadEntity> listaCronogramaAprov = new ArrayList<>();

            if (resultCronograma != null && resultCronograma.getIsSuccess()) {

                List<CronogramaActividadEntity> listaCronograma = resultCronograma.getData();

                System.out.println(listaCronograma);

                listaCronogramaPlan = listaCronograma.stream()
                        .filter(c -> c.getCodigoActividad().equals("APMADE"))
                        .collect(Collectors.toList());

                listaCronogramaAprov = listaCronograma.stream()
                        .filter(c -> c.getCodigoActividad().equals("APNMAD"))
                        .collect(Collectors.toList());
            }

            // ----------------//
            Integer meses = 12;
            Integer añoMax = 20;

            table = new PdfPTable(37);
            float[] medidaCeldas = new float[37];
            medidaCeldas[0] =5f;
            for (int i = 1; i < 37; i++) {
                medidaCeldas[i] = 0.75f;
            }
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }

            table.setWidthPercentage(100);

            setearRowsColspanStatic("Actividad", 3, 1, table);
            setearRowsColspanStatic("AÑO 1", 1, meses, table);
            setearRowsColspanStatic("AÑO 2", 1, meses, table);
            setearRowsColspanStatic("AÑO 3", 1, meses, table);
            setearRowsColspanStatic("Meses", 1, meses, table);
            setearRowsColspanStatic("Meses", 1, meses, table);
            setearRowsColspanStatic("Meses", 1, meses, table);

/*         for (int i = 2; i <= añoMax; i++) {
            setearRowsColspanStatic(("" + i), 2, 1, table);
        } */
            for (int i = 1; i <= meses; i++) {
                setearRowsColspanStatic(("" + i), 1, 1, table);
            }

            for (int i = 1; i <= meses; i++) {
                setearRowsColspanStatic(("" + i), 1, 1, table);
            }

            for (int i = 1; i <= meses; i++) {
                setearRowsColspanStatic(("" + i), 1, 1, table);
            }
            setearRowsColspanStatic("Aprovechamiento Forestal Maderable", 1, 37, table);

            for (CronogramaActividadEntity e : listaCronogramaPlan) {
                setearBodyData2(e.getActividad() == null ? "" : e.getActividad(), 1, table);


                for (int i = 1; i <= 3; i++) {

                    /*año 1 */
                    if (i == 1) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j && f.getMarcado()==1) {
                                    setearBodyData2("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData2(" ", 1, table);
                        }
                    }

                    /*año 2 */
                    if (i == 2) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 2 && f.getMes() == j && f.getMarcado()==1) {
                                    setearBodyData2("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData2(" ", 1, table);
                        }
                    }

                    /*año 3 */
                    if (i == 3) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 3 && f.getMes() == j && f.getMarcado()==1) {
                                    setearBodyData2("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData2(" ", 1, table);
                        }
                    }
                }
            }


            setearRowsColspanStatic("Aprovechamiento Forestal No Maderable", 1, 37, table);

            for (CronogramaActividadEntity e : listaCronogramaAprov) {
                setearBodyData2(e.getActividad() == null ? "" : e.getActividad(), 1, table);


                for (int i = 1; i <= 3; i++) {

                    /*año 1 */
                    if (i == 1) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j && f.getMarcado()==1) {
                                    setearBodyData2("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData2(" ", 1, table);
                        }
                    }

                    /*año 2 */
                    if (i == 2) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 2 && f.getMes() == j && f.getMarcado()==1) {
                                    setearBodyData2("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData2(" ", 1, table);
                        }
                    }

                    /*año 3 */
                    if (i == 3) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 3 && f.getMes() == j && f.getMarcado()==1) {
                                    setearBodyData2("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData2(" ", 1, table);
                        }
                    }
                }
            }
            document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createCronogramaActividades12_0 "+e.getMessage());
            e.printStackTrace();
        }
    }

    public PdfPTable anexoB(PdfWriter writer, DescargarPGMFDto obj) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(8);

        try {
            System.out.println("anexoB");
            float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.20f, 1.00f, 1.00f, 1.20f,1.00f,1.00f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Especie", 2, 1, table);
            setearRowsColspanStatic("N° de árbol", 2, 1, table);
            setearRowsColspanStatic("DAP (cm)", 2, 1, table);
            setearRowsColspanStatic("Altura Comercial (m)", 2, 1, table);
            setearRowsColspanStatic("Volumen (m3)", 2, 1, table);
            setearRowsColspanStatic("Tipo de árbol (A/S)", 2, 1, table);
            setearRowsColspanStatic("Ubicacion en coodenadas UTM", 1, 2, table);

            setearRowsColspanStatic("Este", 1, 1, table);
            setearRowsColspanStatic("Norte", 1, 1, table);

            /*if (lstInfraServicio != null && !lstInfraServicio.isEmpty()) {
                for (InfBasicaAereaDetalleDto element : lstInfraServicio) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableInfraServicio);
                    setearBodyData(element.getNombre() == null ? "" : element.getNombre(), 1, tableInfraServicio);
                    setearBodyData(element.getObservaciones() == null ? "" : element.getObservaciones(), 1, tableInfraServicio);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getAcceso() == null ? "" : element.getAcceso(), 1, tableInfraServicio);
                }
            }*/
            System.out.println("anexoB");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - anexoB"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable anexoC(PdfWriter writer, DescargarPGMFDto obj) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(9);

        try {
            System.out.println("anexoC");
            float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.00f, 0.60f, 0.60f, 1.00f, 1.00f,1.00f,1.20f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("N° Individuo (codigo)", 2, 1, table);
            setearRowsColspanStatic("Nombre comun", 2, 1, table);
            setearRowsColspanStatic("Nombre Cientifico", 2, 1, table);
            setearRowsColspanStatic("Coordenadas UTM", 1, 2, table);
            setearRowsColspanStatic("N° árboles/area productiva (m2)", 2, 1, table);
            setearRowsColspanStatic("Producto", 2, 1, table);
            setearRowsColspanStatic("Produc. Aprovec. litro/árbol kg/m2", 2, 1, table);
            setearRowsColspanStatic("Observaciones", 2, 1, table);

            setearRowsColspanStatic("Este", 1, 1, table);
            setearRowsColspanStatic("Norte", 1, 1, table);

            /*if (lstInfraServicio != null && !lstInfraServicio.isEmpty()) {
                for (InfBasicaAereaDetalleDto element : lstInfraServicio) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableInfraServicio);
                    setearBodyData(element.getNombre() == null ? "" : element.getNombre(), 1, tableInfraServicio);
                    setearBodyData(element.getObservaciones() == null ? "" : element.getObservaciones(), 1, tableInfraServicio);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getAcceso() == null ? "" : element.getAcceso(), 1, tableInfraServicio);
                }
            }*/
            System.out.println("anexoC");

        } catch (Exception e) {
            log.error("ArchivoPMFIPServiceImpl - anexoC"+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }

    private String buscarCodigoParametro(List<ParametroEntity> lista, String valorSecundario){

        String data = "";
        try {

            lista = lista.stream()
                    .filter(c -> c.getValorSecundario()!=null && c.getValorSecundario().equals(valorSecundario))
                    .collect(Collectors.toList());

            if (lista!=null && !lista.isEmpty()) {
                data = lista.get(0).getValorPrimario();
            }

        } catch (Exception e) {
            data = "";
        }
        return data;
    }
    private void createSubTitulo(Document document, String numeroSubSubSeccion, String descripcion){

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }
    private void createSubTitulo2(Document document, String numeroSubSubSeccion, String descripcion){

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.10f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
        }
    }
    private void createTitulo(Document document, String numeroSubSubSeccion, String descripcion){

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.07f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(98);

            setearBodyDataTitle2(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle2(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
        }
    }
    private void createSubTituloAlign(Document document, String numeroSubSubSeccion, String descripcion){

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborderAlign(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
        }
    }
    private void createSubSubTitulo(Document document, String numeroSubSubSeccion, String descripcion){

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            float[] medidaCeldasTitulo= {  0.12f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }


    private static void setearBodyDataSborder(String dato, Integer row, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearBodyDataTitleborder(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        table.addCell(c);
    }
    private static void setearBodyDataTitle2(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 12f, Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        table.addCell(c);
    }
    private static void setearBodyDataTitleborderAlign(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        c.setHorizontalAlignment(Element.ALIGN_JUSTIFIED);
        c.setVerticalAlignment(Element.ALIGN_JUSTIFIED);
        table.addCell(c);
    }
    private static void mergePdf(List<InputStream> list, OutputStream outputStream) throws DocumentException, IOException {
        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, outputStream);
        document.open();
        PdfReader reader;
        int n;
        for (InputStream inputStream : list) {
            reader = new PdfReader(inputStream);;
            n = reader.getNumberOfPages();
            for (int page = 0; page < n; ) {
                copy.addPage(copy.getImportedPage(reader, ++page));
            }
            copy.freeReader(reader);
            reader.close();
        }

        outputStream.flush();
        document.close();
        outputStream.close();
    }
    private static void setearSubTitle(String dato, Integer colum, PdfPTable table) {
        Font subTitle = new Font(Font.HELVETICA, 9, Font.BOLD);
        Color colorSubTitle = new Color(242, 242, 242);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTitle));
        c.setColspan(colum);
        c.setBackgroundColor(colorSubTitle);
        c.setPadding(5);
        table.addCell(c);
        c.setMinimumHeight(20);
        table.setHeaderRows(1);
    }
    private static void setearBodyStatic(String dato, Integer colum, PdfPTable table) {
        Font subTitle = new Font(Font.HELVETICA, 9, Font.BOLD);
        Color colorBody = new Color(242, 242, 242);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTitle));
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearBodyStaticLight(String dato, Integer colum, PdfPTable table) {
        Color colorBody = new Color(242, 242, 242);
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearBodyStaticRight(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
    }
    private static void setearBodyStaticAnio(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido5f));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearBodyData(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearBodyDataBold(String dato, Integer colum, PdfPTable table) {
        Font subTitle = new Font(Font.HELVETICA, 9, Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTitle));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearBodyDataAnio(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido5f));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);

        table.addCell(c);
    }
    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyData2(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido3));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanDataRight(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
    private static void setearRowsColspanDataLeft(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private String convertDoubleNoDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.0f", d).toString();
        }
        return data;
    }
    private String convertBigDecimalNoDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(0, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }
    private String convertDoubleToTwoDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.2f", d).toString();
        }
        return data;
    }
    private String convertBigDecimalToTwoDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(2, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }
    private String convertDoubleToFourDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.4f", d).toString();
        }
        return data;
    }
    private String convertDoubleToFourDecimalsSm(Double d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            data = formatter.format(d);
        }
        return data;
    }
    private String convertDoubleToThreeDecimalsSm(Double d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");
            data = formatter.format(d);
        }
        return data;
    }
    private String convertBigDecimalToFourDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }
    private String convertBigDecimalToFourDecimalsSm(BigDecimal d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    }
    private String convertBigDecimalToThreeDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }
    private String convertBigDecimalToThreeDecimalsSm(BigDecimal d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    }

}
