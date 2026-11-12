package pc.common.validation;

import java.io.IOException;
import java.io.StringReader;
import java.util.logging.Logger;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.xml.sax.SAXException;

public class XMLValidator {
	
	
	private static final String XSD_DISTRIBUTION = "/schemas/distribution.xsd";
	private static final String XSD_CONTROL = "/schemas/control.xsd";
	private static final String XSD_RESPONSE = "/schemas/response.xsd";
	
	private static final Logger logger = Logger.getLogger(XMLValidator.class.getName());
	
	private final Validator distributionValidator;
	private final Validator controlValidator;
	private final Validator responseValidator;
	
	public XMLValidator() throws SAXException {
		SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		
		this.distributionValidator = loadValidator(factory, XSD_DISTRIBUTION);
		this.controlValidator = loadValidator(factory, XSD_CONTROL);
		this.responseValidator = loadValidator(factory, XSD_RESPONSE);
	}
	
	public boolean validateDistribution(String xml) {
		return validate(distributionValidator, xml);
	}
	
	public boolean validateControl(String xml) {
		return validate(controlValidator, xml);
	}
	
	public boolean validateResponse(String xml) {
		return validate(responseValidator, xml);
	}
	
	private boolean validate(Validator validator, String xml) {
		try {
			validator.validate(new StreamSource(new StringReader(xml)));
			return true;
		} catch (SAXException | IOException e) {
			logger.warning("XML validation failed: " + e.getMessage());
			return false;
		}
	}
	
	private Validator loadValidator(SchemaFactory factory, String path) throws SAXException {
		Schema schema = factory.newSchema(new StreamSource(getClass().getResourceAsStream(path)));
		return schema.newValidator();
	}
}
