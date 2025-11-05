package pe.gob.serfor.mcsniffs.service.impl;

import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.TipoBosque.TipoBosqueDto;
import pe.gob.serfor.mcsniffs.service.TipoBosqueService;
import org.springframework.beans.factory.annotation.Autowired;

import pe.gob.serfor.mcsniffs.repository.ContratoRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.geotools.geojson.GeoJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.JTSFactoryFinder;

import java.util.List;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.operation.buffer.BufferOp;
import org.locationtech.jts.operation.buffer.BufferParameters;

@Service("TipoBosqueService")
public class TipoBosqueServiceImpl implements TipoBosqueService {
    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Servicio de Proceso oferta en esta clase consultan
     *               todo lo referente a esta tabla}
     *
     */
    private static final Logger log = LogManager.getLogger(TipoBosqueServiceImpl.class);
    @Autowired
    PlanManejoGeometriaRepository repositoryPlanManejo;

    @Autowired
    ContratoRepository repositoryContrato;

    @Override
    public ResultClassEntity identificarTipoBosque(TipoBosqueDto obj) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        try {

            List<Geometry> geometriesPlanManejo = this.repositoryPlanManejo.buscarGeometrias(obj.getIdPlanManejo(),
                    obj.getCodigoSeccion(), obj.getCodigoSubSeccion());
            for (Geometry g : geometriesPlanManejo) {
                String x = this.simplify(g).toString();
                System.out.println(x);
            }
            List<Geometry> geometriesContrato = this.repositoryContrato.buscarGeometrias(obj.getIdSContratos());
            for (Geometry g : geometriesContrato) {
                
            }

        } catch (Exception ex) {
            log.error("TipoBosqueServiceImpl - identificarTipoBosque"
                    + "Ocurrió un error :" + ex.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error al identificar los tipos de bosque.");
            result.setInnerException(ex.getMessage());
        }
        return result;
    }

    private Geometry simplify(Geometry geometry) {
        GeoJSON g = new GeoJSON();
        GeometryFactory factory = JTSFactoryFinder.getGeometryFactory();
        Geometry union = null;
        for (int i = 0; i < geometry.getNumGeometries(); i++) {
            Polygon polygon = (Polygon) geometry.getGeometryN(i);
            LinearRing linearRing = polygon.getExteriorRing();
            if (union == null)
                union = factory.createPolygon(linearRing);
            else
                union = union.union(factory.createPolygon(linearRing));
        }
        return deflate(inflate(union));
    }

    private Geometry deflate(Geometry geometry) {
        BufferParameters bufferParameters = new BufferParameters();
        bufferParameters.setEndCapStyle(BufferParameters.CAP_ROUND);
        bufferParameters.setJoinStyle(BufferParameters.JOIN_MITRE);
        Geometry buffered = BufferOp.bufferOp(geometry, -.0001, bufferParameters);
        buffered.setUserData(geometry.getUserData());
        return buffered;
    }

    private Geometry inflate(Geometry geometry) {
        BufferParameters bufferParameters = new BufferParameters();
        bufferParameters.setEndCapStyle(BufferParameters.CAP_ROUND);
        bufferParameters.setJoinStyle(BufferParameters.JOIN_MITRE);
        Geometry buffered = BufferOp.bufferOp(geometry, .0001, bufferParameters);
        buffered.setUserData(geometry.getUserData());
        return buffered;
    }
}
