package pe.gob.serfor.mcsniffs.service.impl.aprovechamiento;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;
import java.awt.Color;

import org.apache.logging.log4j.LogManager;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionCondicionDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionDetalleAprovechamientoDto;
import pe.gob.serfor.mcsniffs.repository.EvaluacionDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionRepository;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.EvaluacionCondicionRepository;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.EvaluacionCondicionService;

@Service("EvaluacionCondicionService")
public class EvaluacionCondicionServiceImpl implements EvaluacionCondicionService {

    private static final org.apache.logging.log4j.Logger log = LogManager
            .getLogger(EvaluacionCondicionServiceImpl.class);

    @Autowired
    private EvaluacionCondicionRepository repositorio;

    @Autowired
    private EvaluacionRepository repositorioEvaluacion;

    @Autowired
    private EvaluacionDetalleRepository evaluacionDetalleRepository;

    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
    NumberFormat nf = new DecimalFormat("##.####");
    Font titulo = new Font(Font.HELVETICA, 12f, Font.BOLD);
    Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
    Font cabecera = new Font(Font.HELVETICA, 9f, Font.BOLD);
    Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
    Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font letraPeque = new Font(Font.HELVETICA, 6f, Font.COURIER);
    Font normal = new Font(Font.HELVETICA, 10f);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrar(List<EvaluacionCondicionDto> dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        try {

            EvaluacionAprovechamientoDto requestEvaluacion = new EvaluacionAprovechamientoDto();
            ResultClassEntity r = repositorioEvaluacion.obtenerUltimaEvaluacion(dto.get(0).getIdPlanManejo());
            requestEvaluacion.setIdEvaluacion(r.getCodigo());
            requestEvaluacion.setIdPlanManejo(dto.get(0).getIdPlanManejo());
            requestEvaluacion.setIdUsuarioRegistro(dto.get(0).getIdUsuario());

            result = repositorioEvaluacion.registrarEvaluacionAprovechamiento(requestEvaluacion);
            requestEvaluacion = (EvaluacionAprovechamientoDto) result.getData();
            for (EvaluacionCondicionDto evaluacionCondicionDto : dto) {
                evaluacionCondicionDto.setIdEvaluacion(requestEvaluacion.getIdEvaluacion());
                repositorio.registrar(evaluacionCondicionDto);
            }
            result.setSuccess(true);

        } catch (Exception e) {
            result.setSuccess(false);
        }
        return result;
    }

    @Override
    public ResultClassEntity listar(Integer idPlanManejo) {
        return repositorio.listar(idPlanManejo);
    }

    @Override
    public ByteArrayResource generarReporteEvaluacionCondicion(Integer idPlanManejo) throws Exception {
        File archivo = File.createTempFile("reporteEvaluacionCondiciones", ".pdf");
        FileOutputStream os = new FileOutputStream(archivo);

        return createPdfCondicion(os, idPlanManejo, archivo);
    }

    @Override
    public ByteArrayResource generarReporteEvaluacionRequisito(Integer idPlanManejo) throws Exception {
        File archivo = File.createTempFile("reporteEvaluacionRequisitos", ".pdf");
        FileOutputStream os = new FileOutputStream(archivo);

        return createPdfRequisito(os, idPlanManejo, archivo);
    }
    public ByteArrayResource createPdfRequisito(FileOutputStream os, Integer idPlanManejo, File archivo) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 40, 40);

        Document document2 = new Document(PageSize.A4, 40, 40, 40, 40);
        document2.setMargins(60, 60, 40, 40);
        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
        rectangle = new Rectangle(842.0F, 595.0F);
        document2.setPageSize(rectangle);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, os);

            document.open();
            Paragraph titlePara1 = new Paragraph(
                    "REPORTES DE EVALUACION DE REQUISITOS",
                    titulo);
            titlePara1.setAlignment(Element.ALIGN_CENTER);
            document.add(new Paragraph(titlePara1));
            document.add(new Paragraph("\r\n\r\n"));
            PdfPTable table1 = generarDatosRequisitos(writer, idPlanManejo);
            document.add(table1);
            document.close();
            os.flush();
            os.close();

            /* se convierte el pdf generado */
            byte[] fileContent = Files.readAllBytes(archivo.toPath());

            return new ByteArrayResource(fileContent);

        } catch (Exception e) {
            e.printStackTrace();
            log.error("EvaluacionCondicionServiceImpl - createPdfDEMA" + e.getMessage());
        } finally {
            document.close();
        }

        return new ByteArrayResource(null);
    }


    public ByteArrayResource createPdfCondicion(FileOutputStream os, Integer idPlanManejo, File archivo) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 40, 40);

        Document document2 = new Document(PageSize.A4, 40, 40, 40, 40);
        document2.setMargins(60, 60, 40, 40);
        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
        rectangle = new Rectangle(842.0F, 595.0F);
        document2.setPageSize(rectangle);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, os);

            document.open();
            Paragraph titlePara1 = new Paragraph(
                    "REPORTES DE EVALUACION DE CONDICIONES",
                    titulo);
            titlePara1.setAlignment(Element.ALIGN_CENTER);
            document.add(new Paragraph(titlePara1));
            document.add(new Paragraph("\r\n\r\n"));

            PdfPTable table1 = generarDatos(writer, idPlanManejo);
            document.add(table1);
            document.close();
            os.flush();
            os.close();

            /* se convierte el pdf generado */
            byte[] fileContent = Files.readAllBytes(archivo.toPath());

            return new ByteArrayResource(fileContent);

        } catch (Exception e) {
            e.printStackTrace();
            log.error("EvaluacionCondicionServiceImpl - createPdfDEMA" + e.getMessage());
        } finally {
            document.close();
        }

        return new ByteArrayResource(null);
    }

    public PdfPTable generarDatosRequisitos(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);

        try {
            List<EvaluacionDetalleAprovechamientoDto> items = evaluacionDetalleRepository.listarEvaluacionRequisito(idPlanManejo);
            setearRowsColspanStatic("Requisito", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Evaluación", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observación", 1, 1, table, Element.ALIGN_CENTER);

            if (items != null && !items.isEmpty()) {
                for (EvaluacionDetalleAprovechamientoDto e : items) {
                    setearRowsColspanData(e.getNombreRequisito(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getDescripcionConforme(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getObservacion(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }

        } catch (Exception e) {
            log.error("EvaluacionCondicionServiceImpl - generarDatosRequisitos");
        }

        return table;
    }
    public PdfPTable generarDatos(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);

        try {
            ResultClassEntity resultado = this.repositorio.listar(idPlanManejo);
            List<EvaluacionCondicionDto> items = (List<EvaluacionCondicionDto>) resultado.getData();

            setearRowsColspanStatic("Condición", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Estado", 1, 1, table, Element.ALIGN_CENTER);

            if (items != null && !items.isEmpty()) {
                for (EvaluacionCondicionDto e : items) {
                    setearRowsColspanData(e.getCondicion(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getCumple(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }

        } catch (Exception e) {
            log.error("EvaluacionCondicionServiceImpl - generarDatos");
        }

        return table;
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

            setearBodyDataTitle(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("EvaluacionCondicionServiceImpl - createTitle " + e.getMessage());
            e.printStackTrace();
        }
    }


    private static void setearBodyDataTitle(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 12f, Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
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
        if (row > 1)
            c.setRowspan(row);
        if (colum > 1)
            c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        dato = dato != null && dato.equals("null") == false ? dato : "";
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private String convertDoubleToThreeDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.3f", d).toString();
        }
        return data;
    }
}
