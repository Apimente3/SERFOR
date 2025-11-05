package pe.gob.serfor.mcsniffs.entity.util.spatial;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

import org.geotools.feature.FeatureCollection;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.locationtech.jts.geom.Geometry;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.type.TypeFactory;

public class GeoJson {
	public static class GeometrySerializer extends JsonSerializer<Geometry> {
		@Override
		public void serialize(Geometry value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
			GeometryJSON g = new GeometryJSON();
			StringWriter writer = new StringWriter();
			g.write(value, writer);
			ObjectMapper om = new ObjectMapper();
			Object o = om.readValue(writer.toString(), Object.class);
			gen.writeObject(o);
		}

		@Override
		public Class<Geometry> handledType() {
			return Geometry.class;
		}
	}

	public static class GeometryDeserializer extends JsonDeserializer<Geometry> {
		@Override
		public Geometry deserialize(JsonParser p, DeserializationContext ctxt)
				throws IOException, JsonProcessingException {
			try {
				JsonNode node = p.readValueAsTree();
				Boolean isValue = node.isValueNode();
				String value = isValue == true ? node.asText() : node.toString();
				GeometryJSON g = new GeometryJSON();

				if (value != null) {
					Geometry geometry = g.read(new StringReader(value));
					return geometry;
				}
				return null;
			} catch (Exception ex) {
				return null;
			}
		}
	}

	public static class GeometriesSerializer extends JsonSerializer<Geometry[]> {

		@Override
		public void serialize(Geometry[] value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
			List<Object> items = new ArrayList<>();
			for (Geometry geometry : value) {
				GeometryJSON g = new GeometryJSON();
				StringWriter writer = new StringWriter();
				g.write(geometry, writer);
				ObjectMapper om = new ObjectMapper();
				Object o = om.readValue(writer.toString(), Object.class);
			}
			gen.writeObject(items);
		}

		@Override
		public Class<Geometry[]> handledType() {
			return Geometry[].class;
		}
	}

	public static class GeometriesDeserializer extends JsonDeserializer<Geometry[]> {
		@Override
		public Geometry[] deserialize(JsonParser p, DeserializationContext ctxt)
				throws IOException, JsonProcessingException {
			try {
				List<Geometry> items = new ArrayList<>();
				TreeNode tree = p.readValueAsTree();
				for (JsonNode node : (ArrayNode) tree) {
					Boolean isValue = node.isValueNode();
					String value = isValue == true ? node.asText() : node.toString();
					GeometryJSON g = new GeometryJSON();
					if (value != null) {
						Geometry geometry = g.read(new StringReader(value));
						items.add(geometry);
					}
				}
				return items.toArray(Geometry[]::new);
			} catch (Exception ex) {
				return null;
			}
		}
	}

	@Component
	public static class StringToGeometryConverter implements Converter<String, Geometry> {

		@Override
		public Geometry convert(String value) {
			try {
				GeometryJSON g = new GeometryJSON();
				if (value != null) {
					Geometry geometry = g.read(new StringReader(value));
					return geometry;
				}
				return null;
			} catch (Exception ex) {
				return null;
			}
		}
	}

	@Component
	public static class StringToGeometriesConverter implements Converter<String, Geometry[]> {

		@Override
		public Geometry[] convert(String value) {
			Geometry[] geometries = new Geometry[0];
			try {
				ObjectMapper mapper = new ObjectMapper();
				Object[] values = mapper.readValue(value, Object[].class);
				GeometryJSON g = new GeometryJSON();
				List<Geometry> items = new ArrayList<>();
				for (Object o : values) {
					value = mapper.writeValueAsString(o);
					if (o != null) {
						Geometry geometry = g.read(new StringReader(value));
						items.add(geometry);
					}
				}
				return items.toArray(new Geometry[0]);
			} catch (Exception ex) {
				return geometries;
			}
		}
	}

	@Component
	public static class StringToFeatureCollecionConverter implements Converter<String, FeatureCollection> {

		@Override
		public FeatureCollection convert(String value) {
			GeometryJSON gjson = new GeometryJSON(15);
			FeatureJSON json = new FeatureJSON(gjson);
			FeatureCollection collection = null;
			try (Reader stringReader = new StringReader(value)) {
				collection = json.readFeatureCollection(stringReader);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return collection;
		}

	}
}
