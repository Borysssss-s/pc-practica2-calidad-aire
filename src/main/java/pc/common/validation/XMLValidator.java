package pc.common.validation;

import java.io.IOException;
import java.io.StringReader;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.xml.sax.SAXException;

public class XMLValidator {
	
	
	private static final String XSD_DISTRIBUTION = "/schemas/distribution.xsd";
	private static final String XSD_CONTROL = "/schemas/control.xsd";
	
	private final Validator distributionValidator;
	private final Validator controlValidator;
	
	public XMLValidator() throws SAXException {
		SchemaFactory factory = SchemaFactory.newInstance(javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI);
		Schema distributionSchema = factory.newSchema(new StreamSource(getClass().getResourceAsStream(XSD_DISTRIBUTION)));
		Schema controlSchema = factory.newSchema(new StreamSource(getClass().getResourceAsStream(XSD_CONTROL)));
		
		this.distributionValidator = distributionSchema.newValidator();
		this.controlValidator = controlSchema.newValidator();
	}
	
	public boolean validateDistribution(String xml) {
		return validate(distributionValidator, xml);
	}
	
	public boolean validateControl(String xml) {
		return validate(controlValidator, xml);
	}
	
	private boolean validate(Validator validator, String xml) {
		try {
			validator.validate(new StreamSource(new StringReader(xml)));
			return true;
		} catch (SAXException | IOException e) {
			System.err.println("XML Validation failed: " + e.getMessage());
			return false;
		}
	}
}
