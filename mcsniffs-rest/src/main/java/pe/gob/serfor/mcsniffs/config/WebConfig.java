package pe.gob.serfor.mcsniffs.config;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.DefaultServletHandlerConfigurer;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier;

import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.StringToFeatureCollecionConverter;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.StringToGeometryConverter;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.StringToGeometriesConverter;
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "pe.gob.serfor")
public class WebConfig implements WebMvcConfigurer {

	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(WebConfig.class);
	@Autowired
	private SerforProperties serforProperties;

	@Bean
	@ConditionalOnProperty(name = "serfor.cors.allowed-origins")
	public CorsFilter corsFilter() {
		log.debug("Registering CORS filter");
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		CorsConfiguration config = serforProperties.getCors();
		// config.addAllowedMethod( CorsConfiguration.ALL );
		// config.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS", "DELETE",
		// "PUT", "PATCH"));
		source.registerCorsConfiguration("/**", config);
		return new CorsFilter(source);
	}

	@Bean
	public ViewResolver viewResolver() {
		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
		viewResolver.setViewClass(JstlView.class);
		viewResolver.setPrefix("/app/");
		viewResolver.setSuffix(".jsp");
		return viewResolver;
	}

	@Override
	public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
		configurer.enable();
	}

	@Override
	public void addResourceHandlers(final ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/app/assets/**").addResourceLocations("/app/assets/");
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new RequestsHandlerInterceptorAdapter());
	}

	@Override
	public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
		for (HttpMessageConverter<?> converter : converters) {
			if (converter instanceof MappingJackson2HttpMessageConverter) {
				MappingJackson2HttpMessageConverter jacksonMessageConverter = (MappingJackson2HttpMessageConverter) converter;

				ObjectMapper objectMapper = jacksonMessageConverter.getObjectMapper();
				SimpleModule simpleModule = new SimpleModule();
				simpleModule.setDeserializerModifier(new BeanDeserializerModifier() {
					@Override
					public JsonDeserializer<?> modifyDeserializer(DeserializationConfig config,
							BeanDescription beanDesc, JsonDeserializer<?> deserializer) {
						if (Geometry.class.isAssignableFrom(beanDesc.getBeanClass())) {
							// return new RawResponseDeserializer(deserializer);
							return new GeometryDeserializer();
						}

						return deserializer;
					}
				});
				simpleModule.setSerializerModifier(new BeanSerializerModifier() {
					@Override
					public JsonSerializer<?> modifySerializer(SerializationConfig config, BeanDescription beanDesc,
							JsonSerializer<?> serializer) {
						if (Geometry.class.isAssignableFrom(beanDesc.getBeanClass())) {
							// return new RawResponseSerializer(serializer);
							return new GeometrySerializer();
						}
						return serializer;
					}
				});
				objectMapper.registerModule(simpleModule);

				break;
			}
		}
	}

	@Configuration
	public class RequestsHandlerInterceptorAdapter extends HandlerInterceptorAdapter {

		@Override
		public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
				throws Exception {
			return true;
		}
	}
	@Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new StringToGeometryConverter());
        registry.addConverter(new StringToGeometriesConverter());
        registry.addConverter(new StringToFeatureCollecionConverter());
    }
}