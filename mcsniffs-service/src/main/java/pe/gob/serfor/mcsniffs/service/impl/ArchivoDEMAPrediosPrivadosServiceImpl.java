package pe.gob.serfor.mcsniffs.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalQueryRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.TituloHabilitanteArea2Response;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.repository.*;
import pe.gob.serfor.mcsniffs.service.ArchivoDEMAPrediosPrivadosService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;

import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service("ArchivoDEMAPrediosPrivadosService")
public class ArchivoDEMAPrediosPrivadosServiceImpl implements ArchivoDEMAPrediosPrivadosService {
    private static final org.apache.logging.log4j.Logger log = LogManager
            .getLogger(ArchivoDEMAPrediosPrivadosServiceImpl.class);

    @Autowired
    TituloHabilitantePersonaRepository tituloHabilitantePersonaRepository;

    @Autowired
    InformacionGeneralDemaRepository informacionGeneralDemaRepository;

    @Autowired
    InformacionGeneralRepository infoGeneralRepo;

    @Autowired
    ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Autowired
    ImpactoAmbientalRepository impactoAmbientalRepository;

    @Autowired
    InformacionBasicaRepository informacionBasicaRepository;

    @Autowired
    OrdenamientoProteccionRepository ordenamientoProteccionRepository;

    @Autowired
    CensoForestalRepository censoForestalRepository;

    @Autowired
    SistemaManejoForestalRepository sistemaManejoForestalRepository;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    private CronogramaActividesRepository cronogramaActividadesRepository;

    @Autowired
    private InventarioCensoForestalService inventarioCensoForestalService;

    @Autowired
    private ArchivoRepository archivoRepository;

    @Autowired
    private PlanManejoRepository planManejoRepository;

    @Autowired
    private PlanManejoService planManejoService;

    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
    Font titulo = new Font(Font.HELVETICA, 12f, Font.BOLD);
    Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
    static Font contenido5f = new Font(Font.HELVETICA, 5f, Font.COURIER);
    static Font contenido3 = new Font(Font.HELVETICA, 7f, Font.COURIER);
    Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);

    Font normal = new Font(Font.HELVETICA, 10f);

    @Override
    public ByteArrayResource archivoConsolidadoDEMA_PP(Integer idPlanManejo, String token) throws Exception {
        try {
            File archivo = File.createTempFile("ConsolidadoDEMA", ".pdf");
            FileOutputStream os = new FileOutputStream(archivo);
            return createPDFDema(os, idPlanManejo, token, archivo);
        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - archivoConsolidadoPGMF" + e.getMessage());
            return null;
        }
    }

    public ByteArrayResource createPDFDema(FileOutputStream os, Integer idPlanManejo, String token, File archivo)
            throws Exception {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 40, 40);
        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
        rectangle = new Rectangle(842.0F, 595.0F);

        Document documentAnexoBC = new Document(PageSize.A4, 40, 40, 40, 40);
        documentAnexoBC.setMargins(60, 60, 40, 40);
        documentAnexoBC.setPageSize(rectangle);

        Document document3 = new Document(PageSize.A4, 40, 40, 40, 40);
        document3.setMargins(60, 60, 40, 40);
        document3.setPageSize(rectangle);

        try {
            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoProceso("DEMAC");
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

            InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "DEMACCONSCAR");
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

            archivo = File.createTempFile("ConsolidadoDEMA_PP", ".pdf");
            os = new FileOutputStream(archivo);

            PdfWriter writer = PdfWriter.getInstance(document, os);
            PdfPTable tableGlobal = null;
            Paragraph preface = new Paragraph();
            document.setHeader(header);
            document.setFooter(footer);
            document.open();

            // SUB TITULO
            preface.add(new Paragraph(
                    "Anexo: \n Formato de declaración de manejo para permiso de aprovechamiento forestal en predios privados",
                    subTitulo));

            // 1. INFORMACION GENERAL
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - 1. INFORMACION GENERAL");
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("1.   INFORMACIÓN GENERAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableinfoGeneral = setearInformacionGeneral(writer, idPlanManejo, token);
            document.add(tableinfoGeneral);
            PdfPTable tableinfoColindante = setearInformacionGeneralColindante(writer, idPlanManejo, token);
            document.add(tableinfoColindante);

            // 2. INFORMACION UNIDAD FORESTAL
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - Informacion de la unidad Forestal");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("2.   INFORMACIÓN DE UNIDAD DE MANEJO", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableInfoUnidadForestal = setearInformacionUnidadManejo(writer, idPlanManejo, token);
            document.add(tableInfoUnidadForestal);

            // 3. ORDENAMIENTO DE LA UNIDAD FORESTAL
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - Ordenamiento de la unidad Forestal");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("3.   ORDENAMIENTO DE UNIDAD DE MANEJO FORESTAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableOrdenamientoUnidadForestal = setearOrdenamientoUnidadManejoForestal(writer, idPlanManejo,
                    token);
            document.add(tableOrdenamientoUnidadForestal);

            // 4. APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - Aprovechamiento Maderables");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("4.   APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            /*PdfPTable aprovechamientoForestalMaderable = setearAprovechamientoForestalMaderable(writer, idPlanManejo,
                    token);
            document.add(aprovechamientoForestalMaderable);*/
            PdfPTable aprovechamientoForestalMaderableResumen = setearAprovechamientoForestalMaderableResumen(writer,
                    idPlanManejo,
                    token);
            document.add(aprovechamientoForestalMaderableResumen);
            // 5. APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - Aprovechamiento Maderables");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(
                    new Paragraph("5.   APROVECHAMIENTO DE RECURSOS FORESTALES DIFERENTES A LA MADERA(*)", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable aprovechamientoForestalNoMaderable = aprovechamientoForestalNoMaderable(writer, idPlanManejo,
                    token);
            document.add(aprovechamientoForestalNoMaderable);

            // 6. SISTEMA DE MANEJO Y LABORES SELVICULTURALES
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - sistema labores selviculturales");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("6.   SISTEMA DE MANEJO Y LABORES SELVICULTURALES", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable sistemaManejoLaboresSelviculturales = sistemaManejoLaboresSelviculturales(writer, idPlanManejo,
                    token);
            document.add(sistemaManejoLaboresSelviculturales);

            // 7. MEDIDAS DE PROTECCION DEL LA UNIDAD MANEJO FORESTAL
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - Medidas proteccion unidad manejo forestal");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("7.   MEDIDAS DE PROTECCIÓN DE LA UNIDAD MANEJO FORESTAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable medidasProteccionUnidadManejoForestal = medidasProteccionUnidadManejoForestal(writer,
                    idPlanManejo, token);
            document.add(medidasProteccionUnidadManejoForestal);

            // 8. DESCRIPCION DE LAS ACTIVIDADES DE APROVECHAMIENTO(equipos e insumos a
            // utilizar)
            log.info("ArchivoDEMAPrediosPrivadosServiceImpl - Descripcion de las actividades de aprovechamiento");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("8.   DESCRIPCION DE LAS ACTIVIDADES DE APROVECHAMIENTO", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubTitulo(document, "8.1", "Aprovechamiento forestal maderable");
            PdfPTable actividadesAprovechamiento = actividadesAprovechamiento(writer, idPlanManejo, token, "PREAAEAM");
            document.add(actividadesAprovechamiento);

            createSubTitulo(document, "8.2", "Aprovechamiento forestal no maderable");
            actividadesAprovechamiento = actividadesAprovechamiento(writer, idPlanManejo, token, "PREAAEANM");
            document.add(actividadesAprovechamiento);

            // 9. IDENTIFICACION DE IMPACTOS AMBIENTALES NEGATIVOS Y ESTABLECIMIENTO DE
            // MEDIDAS DE PREVENCION Y MITIGACION
            log.info(
                    "ArchivoDEMAPrediosPrivadosServiceImpl - Identificacion ambientales negativos, prevencion y mitigacion");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "9.",
                    "IDENTIFICACION DE IMPACTOS AMBIENTALES NEGATIVOS Y ESTABLECIMIENTO DE MEDIDAS DE PREVENCION Y MITIGACION");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            PdfPTable impactoAmbientalMedidasPrevencion = impactoAmbientalMedidasPrevencion(writer, idPlanManejo,
                    token);
            document.add(impactoAmbientalMedidasPrevencion);

            // 10. CRONOGRAMA DE ACTIVIDADES
            preface = new Paragraph();
            Rectangle two = new Rectangle(842.0F, 595.0F);
            document.setPageSize(two);
            document.setMargins(40, 40, 40, 40);
            document.newPage();

            createTitulo(document, "10.", "CRONOGRAMA DE ACTIVIDADES");
            cronogramaActividades(document, idPlanManejo);

            // ANEXOS
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("11.   ANEXO", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            createSubTitulo(document, "Anexo A", "Mapa de Ubicación de la UMF");
            document.close();
            os.flush();
            os.close();
            /* se convierte el pdf generado para unir con otros pdf */
            byte[] fileContent = Files.readAllBytes(archivo.toPath());
            InputStream is = new ByteArrayInputStream(fileContent);
            //List<InputStream> list = new ArrayList<InputStream>();
            list.add(is);
            /* se obtiene .pdf de mapa 1 */

            // mapa anexo 1
            InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "DEMACMapa1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            File otrosAnexo = File.createTempFile("anexobc", ".pdf");
            FileOutputStream osAnexobc = new FileOutputStream(otrosAnexo);

            PdfWriter writerAnexobc = PdfWriter.getInstance(documentAnexoBC, osAnexobc);
            documentAnexoBC.open();
            createSubSubTitulo(documentAnexoBC, "Anexo B", "Detalle del resultado del censo forestal");
            PdfPTable anexoB = anexoB(writerAnexobc, idPlanManejo);
            documentAnexoBC.add(anexoB);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            documentAnexoBC.add(preface);
            createSubSubTitulo(documentAnexoBC, "Anexo C", "Detalle de volúmenes diferente a madera");
            PdfPTable anexoC = anexoC(writer, idPlanManejo);
            documentAnexoBC.add(anexoC);
            documentAnexoBC.close();

            osAnexobc.flush();
            osAnexobc.close();
            /* se convierte el pdf generado para unir con otros pdf */
            byte[] fileContentAnexos = Files.readAllBytes(otrosAnexo.toPath());
            InputStream isOtrosAnexo = new ByteArrayInputStream(fileContentAnexos);
            list.add(isOtrosAnexo);

            //Tercera parte
            File sec15_3_9 = File.createTempFile("sec15_3_9", ".pdf");
            FileOutputStream os15_3_9 = new FileOutputStream(sec15_3_9);

            PdfWriter writerSec15_3_9 = PdfWriter.getInstance(document3, os15_3_9);
            document3.open();

            createSubSubTitulo(document3, "", "Anexo D");
            createSubSubTitulo(document3, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

            pintarTablaAnexoComplementario(document3, idPlanManejo,"DEMAC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

            document3.close();
            os15_3_9.flush();
            os15_3_9.close();

            // Leer el contenido del archivo PDF generado
            byte[] fileContentSec16 = Files.readAllBytes(sec15_3_9.toPath());
            InputStream isSec16 = new ByteArrayInputStream(fileContentSec16);
            list.add(isSec16);

            /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"DEMAC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

            if (inputStreamDocComplement!=null) {
                for (PlanManejoArchivoEntity obj2 : inputStreamDocComplement) {
                    InputStream isSec14_3 = obtenerArchivoxIdArchivo(idPlanManejo,obj2.getIdArchivo());
                    list.add(isSec14_3);
                }
            }

            /* Se crea un nuevo documento para unir todos los pdfs */
            File consolidadoDEMAC = File.createTempFile("consolidado", ".pdf");
            OutputStream outputStream = new FileOutputStream(consolidadoDEMAC);

            mergePdf(list, outputStream);
            byte[] fileContent2 = Files.readAllBytes(consolidadoDEMAC.toPath());

            return new ByteArrayResource(fileContent2);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createPDFDema" + e.getMessage());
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

    public PdfPTable setearInformacionGeneral(PdfWriter writer, Integer idPlanManejo, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(5);
        String namePredio = null;

        try {
            //TituloHabilitantePersona info = new TituloHabilitantePersona();
            //List<TituloHabilitantePersona> listInfo = new ArrayList<>();

            TituloHabilitantePersonaInput titHabilitante = new TituloHabilitantePersonaInput();
            titHabilitante.setIdPlanManejo(idPlanManejo);
            ResultClassEntity result = tituloHabilitantePersonaRepository
                    .listarTituloHabilitantePersona(titHabilitante);

            //List<InformacionGeneralDEMAEntity> infoGeneralList = new ArrayList<>();
            //InformacionGeneralDEMAEntity infoGeneralDto = new InformacionGeneralDEMAEntity();
            //infoGeneralDto.setCodigoProceso("DEMA");
            //infoGeneralDto.setIdPlanManejo(idPlanManejo);
            //ResultEntity<InformacionGeneralDEMAEntity> resultInfo = informacionGeneralDemaRepository
            //        .listarInformacionGeneralDema(infoGeneralDto);
            //if (resultInfo != null && resultInfo.getData() != null) {
            //    infoGeneralList = resultInfo.getData();
            //    if (infoGeneralList != null && !infoGeneralList.isEmpty() && infoGeneralList.get(0) != null) {
            //        infoGeneralDto = infoGeneralList.get(0);
            //    }
            //}


            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }


            //if (result != null && result.getSuccess() && result.getData() != null) {
            //    listInfo = (List<TituloHabilitantePersona>) result.getData();
            //    if (listInfo != null && !listInfo.isEmpty()) {
            //        for (TituloHabilitantePersona habilitante : listInfo) {
            //            if (habilitante.getCodigo().equalsIgnoreCase("PERTIRETIT")) {
            //                if (habilitante.getTipoPersona().equalsIgnoreCase("TPERNATU")) {
            //                    namePredio = habilitante.getNombres() + ' ' + habilitante.getApellidoPaterno() + ' '
            //                            + habilitante.getApellidoMaterno();
            //                } else {
            //                    namePredio = habilitante.getRazonSocial();
            //                }
            //                info.setDepartamento(habilitante.getDepartamento());
            //                info.setProvincia(habilitante.getProvincia());
            //                info.setDistrito(habilitante.getDistrito());
            //                // info.setDepartamento(habilitante.getDepartamento());
            //            }
            //        }
            //    }
            //}

            //System.out.println("informacionGeneral");
            setearBodyStatic("1.1. Nombre del Titular del Predio Privado", 2, table);
            if(info.getDescTipoDocumentoTitular().equals("RUC")){
                setearBodyData(info.getNombreTitular(), 3, table);
            }
            else{
                setearBodyData(info.getNombreTitular()+" "+info.getApellidoPaternoTitular()+" "+info.getApellidoMaternoTitular(), 3, table);

            }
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

            if (info.getDepartamentoTH() != null) {
                setearBodyData(info.getDepartamentoTH() == null ? "" : info.getDepartamentoTH(), 1, table);
                setearBodyData(info.getProvinciaTH() == null ? "" : info.getProvinciaTH(), 1, table);
                setearBodyData(info.getDistritoTH() == null ? "" : info.getDistritoTH(), 1, table);
                setearBodyData(info.getDetalle(), 2, table);
            }
            setearSubTitle(
                    "1.3. Puntos de ubicación en coordenadas UTM del predio privado (Zona..., Datum...,Horizontal...)",
                    5, table);
            float[] medidaCeldasGeography = { 1.20f, 1.20f, 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldasGeography);
            } catch (DocumentException e) {
            }
            //table = new PdfPTable(5);
            table.setWidthPercentage(95);
            setearRowsColspanStatic("Titular (es)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_LEFT);

            /*
             * List<InfBasicaAereaDetalleDto> listaInfBasicaAerea =
             * informacionBasicaRepository
             * .listarInfBasicaAerea("DEMA", idPlanManejo, "DEMAIGDRPAAF");
             * listaInfBasicaAerea = listaInfBasicaAerea.stream().filter(i ->
             * i.getCodInfBasicaDet() != null)
             * .collect(Collectors.toList());
             */
            Map<Object, Object> dtos = new HashMap<>();
            ResultClassEntity resultadoVertice = planManejoGeometriaService.encontrarGeometriasTH(idPlanManejo, false);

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
                            setearRowsColspanData(detalle.getNombreTitular(), 1, 1, table,
                                    Element.ALIGN_CENTER);
                            setearRowsColspanData(valorVertice, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(este, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(norte, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(valorReferencia, 1, 1, table, Element.ALIGN_LEFT);
                        }

                        point++;
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - setearInformacionGeneral" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable setearInformacionGeneralColindante(PdfWriter writer, Integer idPlanManejo, String token) {
        PdfPTable tableLimites = new PdfPTable(3);
        tableLimites.setWidthPercentage(95);
        try {

            setearSubTitle("1.4. Colindancia y limites del predio privado", 3, tableLimites);

            setearRowsColspanStatic("", 1, 1, tableLimites, Element.ALIGN_CENTER);
            setearRowsColspanStatic(
                    "Colindantes (precisar el nombre de las personas propietarias de predios con las que colinda)", 1,
                    1, tableLimites, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Limites (precisar el nombre del rio, quebrada, camino u otros con los que limita)",
                    1, 1, tableLimites, Element.ALIGN_CENTER);

            //List<InformacionGeneralDEMAEntity> infoGeneralList = new ArrayList<>();
            //InformacionGeneralDEMAEntity infoGeneralDema = new InformacionGeneralDEMAEntity();

            //InformacionGeneralDEMAEntity infoGeneralDto = new InformacionGeneralDEMAEntity();
            //infoGeneralDto.setCodigoProceso("DEMA");
            //infoGeneralDto.setIdPlanManejo(idPlanManejo);
            //ResultEntity<InformacionGeneralDEMAEntity> resultInfo = informacionGeneralDemaRepository
            //        .listarInformacionGeneralDema(infoGeneralDto);


            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }

            //if (resultInfo != null && resultInfo.getData() != null) {
            //    infoGeneralList = resultInfo.getData();
            //    if (infoGeneralList != null && !infoGeneralList.isEmpty() && infoGeneralList.get(0) != null) {
            //        infoGeneralDema = infoGeneralList.get(0);
            //        if (infoGeneralDema.getLstUmf() != null && !infoGeneralDema.getLstUmf().isEmpty()) {
                        for (InformacionGeneralDetalle infoDetalle : info.getLstUmf()) {

                            setearRowsColspanData(infoDetalle.getCodigo(), 1, 1, tableLimites, Element.ALIGN_LEFT);
                            setearRowsColspanData(infoDetalle.getDescripcion(), 1, 1, tableLimites, Element.ALIGN_LEFT);
                            setearRowsColspanData(infoDetalle.getDetalle(), 1, 1, tableLimites, Element.ALIGN_LEFT);

                        }
            //        }
            //    }
            //}
        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - setearInformacionGeneralColindante" + e.getMessage());
            e.printStackTrace();
        }

        return tableLimites;
    }

    public PdfPTable setearInformacionUnidadManejo(PdfWriter writer, Integer idPlanManejo, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(95);
        try {
            System.out.println("informacionUnidadForestal");
            setearBodyStatic("1. Area total de la UMF (ha)", 2, table);
            GeometriaEspacialRequest requestGeometria = new GeometriaEspacialRequest();
            requestGeometria.setIdPlanManejo(idPlanManejo);
            requestGeometria.setTipoGeometria("TPAREAUMF");
            ResultClassEntity resultadoGeometriaUMF = planManejoGeometriaService.encontrarGeometrias(requestGeometria);

            Map<String, Object> dtos = new HashMap<>();
            if (resultadoGeometriaUMF.getData() != null) {
                dtos = (Map<String, Object>) resultadoGeometriaUMF.getData();
                PlanManejoGeometriaResponse json = (PlanManejoGeometriaResponse) dtos.get("TPAREAUMF");
                double areaTotalUMF = json.getCabecera().getAreaTotal() / 10000;
                setearBodyData(DocUtil.convertDoubleToFourDecimals(areaTotalUMF), 2, table);
            }

            setearSubTitle("2. Puntos de ubicacion en coordenadas UTM de la UMF (Zona..., Datum..., Horizontal...)", 4,
                    table);

            setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Este (E)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Norte (N)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_CENTER);

            List<VerticeResponse> lista = new ArrayList<>();
            ResultClassEntity resultadoVertice = planManejoGeometriaService.encontrarVerticesPor(idPlanManejo,
                    "TPVERUMF");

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
                                setearRowsColspanData(valorVertice, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(este, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(norte, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(valorReferencia, 1, 1, table, Element.ALIGN_LEFT);
                            }
                            point++;
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - setearInformacionUnidadManejo" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable setearOrdenamientoUnidadManejoForestal(PdfWriter writer, Integer idPlanManejo, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);
        try {

            setearRowsColspanStatic("N°", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Denominación o Espacios", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Superficie Aproximada (ha)", 1, 1, table, Element.ALIGN_CENTER);

            GeometriaEspacialRequest requestGeometria = new GeometriaEspacialRequest();
            requestGeometria.setIdPlanManejo(idPlanManejo);
            requestGeometria.setTipoGeometria("TPORD");
            ResultClassEntity resultadoGeometriaOrdeneamiento = planManejoGeometriaService
                    .encontrarGeometrias(requestGeometria);

            Map<String, Object> dtos = new HashMap<>();
            if (resultadoGeometriaOrdeneamiento.getData() != null) {
                dtos = (Map<String, Object>) resultadoGeometriaOrdeneamiento.getData();
                PlanManejoGeometriaResponse json = (PlanManejoGeometriaResponse) dtos.get("TPORD");
                double areaTotalOrdenamiento = json.getCabecera().getAreaTotal() / 10000;
                AtomicInteger index = new AtomicInteger(0);
                json.getFeatures().forEach((t) -> {
                    int currentIndex = index.getAndIncrement();
                    Map<String, Object> propertiesGeoDto = (Map<String, Object>) t.getProperties();
                    String denonima = propertiesGeoDto.get("denomina") != null
                            ? propertiesGeoDto.get("denomina").toString()
                            : "";
                    setearRowsColspanData("" + (currentIndex + 1), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(denonima, 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(DocUtil.convertDoubleToFourDecimals(t.getArea() / 10000), 1, 1, table,
                            Element.ALIGN_LEFT);
                });
                setearRowsColspanStatic("Total", 1, 2, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic(DocUtil.convertDoubleToFourDecimals(areaTotalOrdenamiento), 1, 1, table,
                        Element.ALIGN_CENTER);
            }

        } catch (Exception e) {
            log.error(
                    "ArchivoDEMAPrediosPrivadosServiceImpl - setearOrdenamientoUnidadManejoForestal" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable setearAprovechamientoForestalMaderable(PdfWriter writer, Integer idPlanManejo, String token) {
        PdfPTable table = new PdfPTable(8);
        float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.20f, 1.00f, 0.80f, 1.20f };
        try {
            table.setWidths(medidaCeldasInfraServicion);
        } catch (DocumentException e) {
        }
        table.setWidthPercentage(95);
        try {
            setearSubTitle("4.0 Detalle del Censo Maderable", 8, table);
            setearRowsColspanStatic("Especie", 1, 2, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Coordenadas UTM", 1, 2, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("N° de árboles aprovechables", 2, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Volumen comercial m3(r)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N° de árboles semilleros", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N° Total de árboles", 2, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Nombre Común", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_CENTER);

            List<Anexo2Dto> listaAnexo = censoForestalRepository.resumenRecursoForestalMaderableDEMA(idPlanManejo,
                    "DEMAC", 3, "TCENCEN");

            Integer totalArbol = 0;
            Integer totalArbolAprovechable = 0;
            Integer totalArbolSemillero = 0;
            BigDecimal totalVolumen = new BigDecimal("0");

            if (listaAnexo != null && !listaAnexo.isEmpty()) {
                for (Anexo2Dto e : listaAnexo) {
                    setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getEste(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getNorte(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(
                            e.getnArbolesAprovechables() != null ? e.getnArbolesAprovechables().toString() : "0", 1, 1,
                            table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(new BigDecimal(e.getVolumen())), 1, 1,
                            table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(
                            e.getnArbolesSemilleros() != null ? e.getnArbolesSemilleros().toString() : "0", 1, 1, table,
                            Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getnTotalArboles() != null ? e.getnTotalArboles().toString() : "0", 1, 1,
                            table, Element.ALIGN_RIGHT);
                    totalArbol += e.getnTotalArboles();
                    if (e.getCondicion().equals("A")) {
                        totalVolumen = totalVolumen.add(new BigDecimal(e.getVolumen()));
                    }
                    totalArbolAprovechable += e.getnArbolesAprovechables();
                    totalArbolSemillero += e.getnArbolesSemilleros();
                }
            }
            setearRowsColspanStatic("Total", 1, 4, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic(totalArbolAprovechable.toString(), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(totalVolumen), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic(totalArbolSemillero.toString(), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic(totalArbol.toString(), 1, 1, table, Element.ALIGN_RIGHT);

        } catch (Exception e) {
            log.error(
                    "ArchivoDEMAPrediosPrivadosServiceImpl - setearAprovechamientoForestalMaderable" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable setearAprovechamientoForestalMaderableResumen(PdfWriter writer, Integer idPlanManejo,
            String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(5);
        float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.20f, 1.00f, 0.80f, 1.20f };
        try {
            table.setWidths(medidaCeldasInfraServicion);
        } catch (DocumentException e) {
        }
        table.setWidthPercentage(95);
        try {
            setearSubTitle("4.1 Resumen del Censo Maderable", 5, table);
            setearRowsColspanStatic("Especie", 2, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("N° de árboles aprovechables", 2, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Volumen comercial m3(r)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N° de árboles semilleros", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N° Total de árboles", 2, 1, table, Element.ALIGN_CENTER);
            List<Anexo2Dto> listaAnexo = censoForestalRepository.resumenRecursoForestalMaderableDEMA(idPlanManejo,
                    "DEMAC", 3, "TCENCEN");

            Integer totalArbol = 0;
            Integer totalArbolAprovechable = 0;
            Integer totalArbolSemillero = 0;
            BigDecimal totalVolumen = new BigDecimal("0");

            if (listaAnexo != null && !listaAnexo.isEmpty()) {

                Map<Object, List<Anexo2Dto>> grupos = listaAnexo.stream()
                        .collect(Collectors.groupingBy(Anexo2Dto::getNombreEspecies));
                List<Anexo2Dto> resumen = grupos.entrySet().stream()
                        .map(entry -> {
                            Anexo2Dto item = new Anexo2Dto();
                            String especie = entry.getKey().equals("null") ? "" : entry.getKey().toString();

                            List<Anexo2Dto> listaArboles = entry.getValue();

                            int nArbolesAprovechables = listaArboles.stream()
                                    .mapToInt(t -> t.getnArbolesAprovechables()).sum();
                            double volumen = listaArboles.stream()
                                    .filter(t -> t.getCondicion().equals("A"))
                                    .mapToDouble(t -> DocUtil.convertirObjectToDouble(t.getVolumen()))
                                    .sum();
                            int nArbolesSemilleros = listaArboles.stream().mapToInt(t -> t.getnArbolesSemilleros())
                                    .sum();
                            int nTotalArboles = listaArboles.stream().mapToInt(Anexo2Dto::getnTotalArboles).sum();
                            item.setNombreEspecies(especie);
                            item.setnArbolesAprovechables(nArbolesAprovechables);
                            item.setVolumen("" + volumen);
                            item.setnArbolesSemilleros(nArbolesSemilleros);
                            item.setnTotalArboles(nTotalArboles);
                            return item;
                        }).collect(Collectors.toList());

                for (Anexo2Dto e : resumen) {
                    setearRowsColspanData(e.getNombreEspecies(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(
                            e.getnArbolesAprovechables() != null ? e.getnArbolesAprovechables().toString() : "0", 1, 1,
                            table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(
                            convertBigDecimalToThreeDecimalsSm(
                                    new BigDecimal(DocUtil.convertirObjectToDouble(e.getVolumen()))),
                            1, 1,
                            table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(
                            e.getnArbolesSemilleros() != null ? e.getnArbolesSemilleros().toString() : "0", 1, 1, table,
                            Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getnTotalArboles() != null ? e.getnTotalArboles().toString() : "0", 1, 1,
                            table, Element.ALIGN_RIGHT);
                    totalArbol += e.getnTotalArboles();
                    totalVolumen = totalVolumen.add(new BigDecimal(e.getVolumen()));
                    totalArbolAprovechable += e.getnArbolesAprovechables();
                    totalArbolSemillero += e.getnArbolesSemilleros();
                }
            }
            setearRowsColspanStatic("Total", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic(totalArbolAprovechable.toString(), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(totalVolumen), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic(totalArbolSemillero.toString(), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic(totalArbol.toString(), 1, 1, table, Element.ALIGN_RIGHT);

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - setearAprovechamientoForestalMaderableResumen"
                    + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable aprovechamientoForestalNoMaderable(PdfWriter writer, Integer idPlanManejo, String token) {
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

            setearRowsColspanStatic("Especie", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N° de individuos / Área productiva (m2)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Productos a extraer (Nombre)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Producto Aprovechabble", 1, 2, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Nombre Común", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Unidad de medida", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Cantidad de producto", 1, 1, table, Element.ALIGN_CENTER);

            List<Anexo2Dto> listaAnexo = censoForestalRepository.ResultadosPOConcesionesAnexos2Dema(idPlanManejo,
                    "DEMAC", 4, null);

            double cantidadTotal = 0;

            if (listaAnexo != null && !listaAnexo.isEmpty()) {
                for (Anexo2Dto e : listaAnexo) {
                    setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getCantidadProducto(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getUnidadMedida(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getCantidadProducto(), 1, 1, table, Element.ALIGN_CENTER);
                    cantidadTotal += e.getCantidadProducto() == null ? 0 : Double.parseDouble(e.getCantidadProducto());
                }
            }
            setearRowsColspanStatic("Total", 1, 5, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("" + cantidadTotal, 1, 1, table, Element.ALIGN_CENTER);
            System.out.println("aprovechamientoForestalNoMaderable");

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - aprovechamientoForestalNoMaderable" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable sistemaManejoLaboresSelviculturales(PdfWriter writer, Integer idPlanManejo, String token) {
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

            setearRowsColspanStatic("Labores Selviculturales", 1, 6, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Descripción", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Equipos", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Insumos", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Personal", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

            List<ActividadSilviculturalDetalleDto> infoGeneralList = new ArrayList<>();
            ResultClassEntity<ActividadSilviculturalDto> resultInfo = actividadSilviculturalRepository
                    .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "4");

            if (resultInfo != null && resultInfo.getData() != null && resultInfo.getData().getListaDetalle() != null) {
                infoGeneralList = resultInfo.getData().getListaDetalle();
                if (infoGeneralList != null && !infoGeneralList.isEmpty()) {
                    for (ActividadSilviculturalDetalleDto infoDetalle : infoGeneralList) {
                        setearBodyData(infoDetalle.getActividad() == null ? "" : infoDetalle.getActividad(), 1, table);
                        setearBodyData(infoDetalle.getDescripcionDetalle() == null ? ""
                                : infoDetalle.getDescripcionDetalle().toString(), 1, table);
                        setearBodyData(infoDetalle.getEquipo() == null ? "" : infoDetalle.getEquipo().toString(), 1,
                                table);
                        setearBodyData(infoDetalle.getInsumo() == null ? "" : infoDetalle.getInsumo().toString(), 1,
                                table);
                        setearBodyData(infoDetalle.getPersonal() == null ? "" : infoDetalle.getPersonal().toString(), 1,
                                table);
                        setearBodyData(infoDetalle.getObservacionDetalle() == null ? ""
                                : infoDetalle.getObservacionDetalle().toString(), 1, table);
                    }
                }
            }
            System.out.println("sistemaManejoLaboresSelviculturales");

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - aprovechamientoForestalNoMaderable" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable medidasProteccionUnidadManejoForestal(PdfWriter writer, Integer idPlanManejo, String token) {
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

            SistemaManejoForestalDto data = new SistemaManejoForestalDto();

            ResultClassEntity<SistemaManejoForestalDto> resultInfoAmbiental = new ResultClassEntity<>();
            resultInfoAmbiental = sistemaManejoForestalRepository.obtener(idPlanManejo, "PREDEMAAAE");

            if (resultInfoAmbiental != null && resultInfoAmbiental.getSuccess()
                    && resultInfoAmbiental.getData() != null) {
                data = (SistemaManejoForestalDto) resultInfoAmbiental.getData();
                if (data != null && !data.getDetalle().isEmpty()) {
                    for (SistemaManejoForestalDetalleEntity listDetalle : data.getDetalle()) {
                        setearBodyData(listDetalle.getActividades() == null ? "" : listDetalle.getActividades(), 1,
                                table);
                        setearBodyData(
                                listDetalle.getDescripcionSistema() == null ? "" : listDetalle.getDescripcionSistema(),
                                1, table);
                    }
                }
            }
            System.out.println("medidasProteccionUnidadManejoForestal");

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - medidasProteccionUnidadManejoForestal" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable actividadesAprovechamiento(PdfWriter writer, Integer idPlanManejo, String token, String tipo) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(5);

        try {
            System.out.println("actividadesAprovechamiento");
            float[] medidaCeldasInfraServicion = { 1.20f, 1.00f, 1.00f, 1.00f, 1.00f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            ResultClassEntity<SistemaManejoForestalDto> resultInfoAmbiental = new ResultClassEntity<>();
            resultInfoAmbiental = sistemaManejoForestalRepository.obtener(idPlanManejo, "PREAAEA");
            SistemaManejoForestalDto data = new SistemaManejoForestalDto();
            List<SistemaManejoForestalDetalleEntity> detalle = new ArrayList<>();

            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Descripcion del sistema a utilizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Equipos e insumos a utilizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Personal requerido", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

            if (resultInfoAmbiental != null && resultInfoAmbiental.getSuccess()
                    && resultInfoAmbiental.getData() != null) {
                data = (SistemaManejoForestalDto) resultInfoAmbiental.getData();
                if (data != null && !data.getDetalle().isEmpty()) {
                    detalle = data.getDetalle().stream()
                            .filter(c -> c.getCodigoTipoDetalle() != null && c.getCodigoTipoDetalle().equals(tipo))
                            .collect(Collectors.toList());
                }
            }

            if (detalle != null && !detalle.isEmpty()) {

                for (SistemaManejoForestalDetalleEntity e : detalle) {
                    setearRowsColspanData(e.getActividades(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getDescripcionSistema(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMaquinariasInsumos(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getPersonalRequerido(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getObservacion(), 1, 1, table, Element.ALIGN_LEFT);
                }

            }
        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - actividadesAprovechamiento" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable impactoAmbientalMedidasPrevencion(PdfWriter writer, Integer idPlanManejo, String token) {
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

            setearRowsColspanStatic("Actividades que generan impacto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Descripción del impacto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Medidas de Prevencion y/o mitigacion, incluido el manejo de residuos solidos", 1,
                    1, table, Element.ALIGN_CENTER);

            List<ImpactoAmbientalEntity> impactoAmbientalEntityList = new ArrayList<>();

            ImpactoAmbientalEntity impactoAmbientalEntity = new ImpactoAmbientalEntity();
            impactoAmbientalEntity.setIdPlanManejo(idPlanManejo);

            ResultClassEntity resultInfoAmbiental = impactoAmbientalRepository
                    .ListarImpactoAmbiental(impactoAmbientalEntity);

            if (resultInfoAmbiental != null && resultInfoAmbiental.getSuccess()
                    && resultInfoAmbiental.getData() != null) {
                impactoAmbientalEntityList = (List<ImpactoAmbientalEntity>) resultInfoAmbiental.getData();
                if (impactoAmbientalEntityList != null && !impactoAmbientalEntityList.isEmpty()) {
                    for (ImpactoAmbientalEntity e : impactoAmbientalEntityList) {
                        setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(e.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(e.getMedidasPrevencion(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

            System.out.println("impactoAmbientalMedidasPrevencion");

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - impactoAmbientalMedidasPrevencion" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable cronogramaActividades(Document document, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);

        try {

            CronogramaActividadEntity request = new CronogramaActividadEntity();
            request.setIdPlanManejo(idPlanManejo);
            request.setCodigoProceso("DEMAC");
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

            table = new PdfPTable(13);
            float[] medidaCeldas = new float[13];
            medidaCeldas[0] = 5f;
            for (int i = 1; i < 13; i++) {
                medidaCeldas[i] = 0.75f;
            }
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }

            table.setWidthPercentage(100);

            setearRowsColspanStatic("Actividad", 3, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("AÑO 1", 1, meses, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Meses", 1, meses, table, Element.ALIGN_CENTER);

            for (int i = 1; i <= meses; i++) {
                setearRowsColspanStatic(("" + i), 1, 1, table, Element.ALIGN_CENTER);
            }
            setearRowsColspanStatic("Aprovechamiento Forestal Maderable", 1, 13, table, Element.ALIGN_CENTER);

            for (CronogramaActividadEntity e : listaCronogramaPlan) {
                setearBodyData2(e.getActividad() == null ? "" : e.getActividad(), 1, table);

                for (int i = 1; i <= 3; i++) {

                    /* año 1 */
                    if (i == 1) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j
                                        && f.getMarcado().equals(1)) {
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

            setearRowsColspanStatic("Aprovechamiento Forestal No Maderable", 1, 13, table, Element.ALIGN_CENTER);

            for (CronogramaActividadEntity e : listaCronogramaAprov) {
                setearBodyData2(e.getActividad() == null ? "" : e.getActividad(), 1, table);

                for (int i = 1; i <= 3; i++) {

                    /* año 1 */
                    if (i == 1) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j
                                        && f.getMarcado().equals(1)) {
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
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - cronogramaActividades " + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable anexoB(PdfWriter writer, Integer idPlanManejo) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(8);

        try {
            float[] medidaCeldasInfraServicion = { 1.20f, 1.00f, 1.00f, 1.00f, 1.00f };
            try {
                table.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            InventarioCensoForestalQueryRequest request = new InventarioCensoForestalQueryRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipo("TCENCEN");
            ResultClassEntity result = inventarioCensoForestalService.encontrarPor(request);

            Map<String, Object> dtos = new HashMap<>();
            dtos = (Map<String, Object>) result.getData();

            InventarioForestalResponse esp = (InventarioForestalResponse) dtos.get("TPUESPECIE");
            List<pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse.Detalle> lista = esp.getFeatures();

            setearRowsColspanStatic("Especie", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N° de árbol", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("DAP (cm)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Altura Comercial (m)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Volumen (m3)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Tipo de árbol (A/S)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Ubicacion en coodenadas UTM", 1, 2, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_CENTER);

            if (lista != null && !lista.isEmpty()) {
                int i = 1;
                for (pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse.Detalle e : lista) {
                    String este = "";
                    String norte = "";
                    Geometry geometry = e.getGeometry();

                    Coordinate[] listaCoordinates = geometry.getCoordinates();

                    if (listaCoordinates != null) {
                        Double d = DocUtil.convertirObjectToDouble(listaCoordinates[0].getX());
                        este = DocUtil.convertDoubleToFourDecimals(d);
                    }
                    if (listaCoordinates != null) {
                        Double d = DocUtil.convertirObjectToDouble(listaCoordinates[0].getY());
                        norte = DocUtil.convertDoubleToFourDecimals(d);
                    }
                    setearRowsColspanData(e.getEspecie(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getCodigo(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToTwoDecimals(e.getDap()), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToTwoDecimals(e.getAlturaComercial()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToThreeDecimalsSm(e.getVolumen()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getCategoria(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(este, 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(norte, 1, 1, table, Element.ALIGN_CENTER);
                    i++;
                }
            }

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - anexoB" + e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable anexoC(PdfWriter writer, Integer idPlanManejo) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(95);

        InventarioCensoForestalQueryRequest request = new InventarioCensoForestalQueryRequest();
        request.setIdPlanManejo(idPlanManejo);
        request.setTipo("TCENCENNM");
        ResultClassEntity result = inventarioCensoForestalService.encontrarDataPor(request);

        Map<String, Object> dtos = new HashMap<>();
        if (result != null) {
            dtos = (Map<String, Object>) result.getData();
        }
        try {
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Código de Árbol", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("DAP (cm)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Altura Comercial(m)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Volumen (m3)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Tipo de Árbol (A/S)", 1, 1, table, Element.ALIGN_CENTER);

            InventarioForestalResponse response = (InventarioForestalResponse) dtos.get("TPUESPECIE");
            if (response.getFeatures() != null) {
                List<InventarioForestalResponse.Detalle> detalles = (List<InventarioForestalResponse.Detalle>) response
                        .getFeatures();
                for (InventarioForestalResponse.Detalle detalle : detalles) {
                    setearRowsColspanData(detalle.getNombreCientifico(), 1, 1, table,
                            Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getCodigo(), 1, 1, table, Element.ALIGN_CENTER);

                    setearRowsColspanData(convertDoubleToTwoDecimals(detalle.getDap()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToTwoDecimals(detalle.getAlturaComercial()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToThreeDecimalsSm(detalle.getVolumen()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(detalle.getCategoria(), 1, 1, table,
                            Element.ALIGN_CENTER);
                }
            }
        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - anexo C " + e.getMessage());
        }

        return table;
    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }

    private String buscarCodigoParametro(List<ParametroEntity> lista, String valorSecundario) {

        String data = "";
        try {

            lista = lista.stream()
                    .filter(c -> c.getValorSecundario() != null && c.getValorSecundario().equals(valorSecundario))
                    .collect(Collectors.toList());

            if (lista != null && !lista.isEmpty()) {
                data = lista.get(0).getValorPrimario();
            }

        } catch (Exception e) {
            data = "";
        }
        return data;
    }

    private void createSubTitulo(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.12f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void setearBodyData2(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido3));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private void createSubTitulo2(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.10f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createTitulo(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.07f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(98);

            setearBodyDataTitle2(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle2(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createSubTituloAlign(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborderAlign(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createSubSubTitulo(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            float[] medidaCeldasTitulo = { 0.12f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubSubTitulo " + e.getMessage());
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

    private static void mergePdf(List<InputStream> list, OutputStream outputStream)
            throws DocumentException, IOException {
        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, outputStream);
        document.open();
        PdfReader reader;
        int n;
        for (InputStream inputStream : list) {
            reader = new PdfReader(inputStream);
            ;
            n = reader.getNumberOfPages();
            for (int page = 0; page < n;) {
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

    private static void setearRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        dato = dato != null ? dato : "";
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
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

    private String convertDoubleNoDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.0f", d).toString();
        }
        return data;
    }

    private String convertBigDecimalNoDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(0, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertDoubleToTwoDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.2f", d).toString();
        }
        return data;
    }

    private String convertBigDecimalToTwoDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(2, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertDoubleToFourDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.4f", d).toString();
        }
        return data;
    }

    private String convertDoubleToFourDecimalsSm(Double d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            data = formatter.format(d);
        }
        return data;
    }

    private String convertDoubleToThreeDecimalsSm(Double d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");
            data = formatter.format(d);
        }
        return data;
    }

    private String convertDoubleToTwoDecimalsSm(Double d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.00");
            data = formatter.format(d);
        }
        return data;
    }

    private String convertBigDecimalToFourDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertBigDecimalToFourDecimalsSm(BigDecimal d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = formatter.format(d);
        }
        return data;
    }

    private String convertBigDecimalToThreeDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertBigDecimalToThreeDecimalsSm(BigDecimal d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = formatter.format(d);
        }
        return data;
    }

    private void createDescripcionSubTitulo2(Document document, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(1);

            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder("", 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createDescripcionSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
    }

    private InputStream obtenerArchivo(Integer idPlanManejo, String idTipoDocumento) throws Exception {
        InputStream inputStream = null;
        Image imagen = null;
        PlanManejoArchivoEntity archivoAdjunto = new PlanManejoArchivoEntity();
        ArchivoEntity fileArchivoAdjunto = new ArchivoEntity();
        try {
            PlanManejoArchivoEntity e = new PlanManejoArchivoEntity();
            e.setIdPlanManejo(idPlanManejo);
            e.setSubCodigoProceso(null);
            ResultClassEntity result = this.planManejoRepository.ListarPorFiltroPlanManejoArchivo(e);

            List<PlanManejoArchivoEntity> items = new ArrayList<>();

            if (result != null && result.getSuccess() && result.getData() != null) {
                items = (List<PlanManejoArchivoEntity>) result.getData();

                for (PlanManejoArchivoEntity element : items) {
                    ResultClassEntity<ArchivoEntity> file = archivoRepository.obtenerArchivo(element.getIdArchivo());

                    if (file != null && file.getSuccess() && file.getData() != null
                            && file.getData().getFile() != null) {

                        if (element.getIdTipoDocumento().equals(idTipoDocumento)) {
                            fileArchivoAdjunto = file.getData();
                            archivoAdjunto = element;
                            if (!archivoAdjunto.getExtension().equals(".pdf")) {
                                imagen = Image.getInstance(file.getData().getFile());
                                imagen.scaleAbsolute(350f, 350f);
                                imagen.setAlignment(Image.MIDDLE);
                            }
                        }
                    }
                }

            }

            if (archivoAdjunto != null) {

                if (archivoAdjunto.getNombre() != null &&
                        archivoAdjunto.getExtension().equals(".pdf")) {

                    inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
                } else {

                    Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
                    documentSec14.setMargins(60, 60, 40, 40);
                    Rectangle rectangle = new Rectangle(842.0F, 595.0F);
                    rectangle = new Rectangle(842.0F, 595.0F);
                    documentSec14.setPageSize(rectangle);

                    File sec14 = File.createTempFile("anexoA", ".pdf");
                    FileOutputStream os14 = new FileOutputStream(sec14);

                    PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);

                    documentSec14.open();

                    imagen = Image.getInstance(fileArchivoAdjunto.getFile());
                    imagen.scaleAbsolute(350f, 350f);
                    imagen.setAlignment(Image.MIDDLE);
                    documentSec14.add(imagen);

                    documentSec14.close();

                    os14.flush();
                    os14.close();

                    byte[] fileContentAnexoA = Files.readAllBytes(sec14.toPath());
                    InputStream isA = new ByteArrayInputStream(fileContentAnexoA);

                    return isA;
                }

            }

        } catch (Exception e) {
            log.error("ArchivoDEMAPrediosPrivadosServiceImpl - obtenerArchivoMapa" + e.getMessage());
            e.printStackTrace();
        }

        return inputStream;

    }
}
