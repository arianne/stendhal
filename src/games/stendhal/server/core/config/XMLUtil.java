/***************************************************************************
 *                   (C) Copyright 2003-2026 - Stendhal                    *
 ***************************************************************************
 ***************************************************************************
 *                                                                         *
 *   This program is free software; you can redistribute it and/or modify  *
 *   it under the terms of the GNU General Public License as published by  *
 *   the Free Software Foundation; either version 2 of the License, or     *
 *   (at your option) any later version.                                   *
 *                                                                         *
 ***************************************************************************/
package games.stendhal.server.core.config;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

/**
 * XML utility methods for DOM reading.
 */
public class XMLUtil {
	private static final String DISALLOW_DOCTYPE_DECL = "http://apache.org/xml/features/disallow-doctype-decl";
	private static final String EXTERNAL_GENERAL_ENTITIES = "http://xml.org/sax/features/external-general-entities";
	private static final String EXTERNAL_PARAMETER_ENTITIES = "http://xml.org/sax/features/external-parameter-entities";
	private static final String LOAD_EXTERNAL_DTD = "http://apache.org/xml/features/nonvalidating/load-external-dtd";

	/**
	 * Create a SAX parser factory hardened against XML external entity (XXE)
	 * attacks.
	 *
	 * @return a hardened SAX parser factory
	 * @throws ParserConfigurationException if the parser cannot be configured
	 */
	public static SAXParserFactory createSafeSAXParserFactory() throws ParserConfigurationException {
		final SAXParserFactory factory = SAXParserFactory.newInstance();
		try {
			factory.setFeature(DISALLOW_DOCTYPE_DECL, true);
			factory.setFeature(EXTERNAL_GENERAL_ENTITIES, false);
			factory.setFeature(EXTERNAL_PARAMETER_ENTITIES, false);
			factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			factory.setXIncludeAware(false);
		} catch (final SAXNotRecognizedException | SAXNotSupportedException ex) {
			final ParserConfigurationException pce = new ParserConfigurationException(
					"Could not configure secure XML parser: " + ex.getMessage());
			pce.initCause(ex);
			throw pce;
		}
		return factory;
	}

	/**
	 * Create a DOM parser factory hardened against XML external entity (XXE)
	 * attacks.
	 *
	 * @return a hardened document builder factory
	 * @throws ParserConfigurationException if the parser cannot be configured
	 */
	public static DocumentBuilderFactory createSafeDocumentBuilderFactory() throws ParserConfigurationException {
		final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setFeature(EXTERNAL_GENERAL_ENTITIES, false);
		factory.setFeature(EXTERNAL_PARAMETER_ENTITIES, false);
		factory.setFeature(LOAD_EXTERNAL_DTD, false);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		factory.setXIncludeAware(false);
		factory.setExpandEntityReferences(false);
		return factory;
	}


	/**
	 * Get all the direct children elements of an element.
	 *
	 * @param parent
	 *            The parent element.
	 *
	 * @return A list of Element's.
	 */
	public static List<Element> getElements(final Element parent) {
		final LinkedList<Element> list = new LinkedList<Element>();

		Node node = parent.getFirstChild();

		while (node != null) {
			if (node.getNodeType() == Node.ELEMENT_NODE) {
				list.add((Element) node);
			}

			node = node.getNextSibling();
		}

		return list;
	}

	/**
	 * Get all the direct children elements of an element that have a specific
	 * tag name.
	 *
	 * @param parent
	 *            The parent element.
	 * @param name
	 *            The tag name to match.
	 *
	 * @return A list of Element's.
	 */
	public static List<Element> getElements(final Element parent,
			final String name) {
		final LinkedList<Element> list = new LinkedList<Element>();

		Node node = parent.getFirstChild();

		while (node != null) {
			if (node.getNodeType() == Node.ELEMENT_NODE) {
				final Element element = (Element) node;

				if (element.getTagName().equals(name)) {
					list.add(element);
				}
			}

			node = node.getNextSibling();
		}

		return list;
	}

	/**
	 * Retrieve first element found.
	 */
	public static Element getElement(final Element parent,
			final String name) {
		final List<Element> es = getElements(parent, name);
		if (!es.isEmpty()) {
			return es.get(0);
		}

		return null;
	}

	/**
	 * Get the direct text content of an element.
	 *
	 * @param element
	 *            The element.
	 *
	 * @return The contained text.
	 */
	public static String getText(final Element element) {
		final StringBuilder sbuf = new StringBuilder();

		getText(element, sbuf, false);

		return sbuf.toString();
	}

	/**
	 * Get the text content of an element.
	 *
	 * @param element
	 *            The element.
	 * @param sbuf
	 *            The buffer to append to.
	 * @param decend
	 *            Whether to descend into child elements.
	 */
	public static void getText(final Element element, final StringBuilder sbuf,
			final boolean decend) {
		Node node = element.getFirstChild();

		while (node != null) {
			switch (node.getNodeType()) {
			case Node.TEXT_NODE:
				sbuf.append(node.getNodeValue());
				break;

			case Node.ELEMENT_NODE:
				if (decend) {
					getText((Element) node, sbuf, decend);
				}

				break;
			}

			node = node.getNextSibling();
		}
	}

	/**
	 * creates a child element at the specified position
	 *
	 * @param parent parent element
	 * @param name   name of new child element
	 * @param order  order of elements to insert the new child element at the correct position
	 * @return newly created child element
	 */
	public static Element createChildElement(Element parent, String name, List<String> order) {
		Element newChild = parent.getOwnerDocument().createElement(name);

		int pos = order.indexOf(name);
		if (pos < 0) {
			parent.appendChild(newChild);
			return newChild;
		}

		Set<String> before = new HashSet<>(order.subList(0, pos));

		for (Element child : XMLUtil.getElements(parent)) {
			if (!before.contains(child.getTagName())) {
				parent.insertBefore(newChild, child);
				return newChild;
			}
		}

		parent.appendChild(newChild);
		return newChild;
	}

	/**
	 * Parse an XML document.
	 *
	 * @param in
	 *            The input stream.
	 *
	 * @return A Document.
	 *
	 * @throws SAXException
	 *             If there is a parsing error.
	 * @throws IOException
	 *             If there is an I/O error.
	 * @throws IllegalArgumentException
	 *             If there is a parser configuration error.
	 */
	public static Document parse(final InputStream in) throws SAXException,
			IOException {
	return parse(new InputSource(in));
	}

	/**
	 * Parse an XML document.
	 *
	 * @param is
	 *            The input source.
	 *
	 * @return A Document.
	 *
	 * @throws SAXException
	 *             If there is a parsing error.
	 * @throws IOException
	 *             If there is an I/O error.
	 * @throws IllegalArgumentException
	 *             If there is a parser configuration error.
	 */
	public static Document parse(final InputSource is) throws SAXException,
			IOException {
		try {
			final DocumentBuilder builder = createSafeDocumentBuilderFactory().newDocumentBuilder();

			return builder.parse(is);
		} catch (final ParserConfigurationException ex) {
			throw new IllegalArgumentException(
					"DOM parser configuration error: " + ex.getMessage());
		}
	}


	/**
	 * writes an xml document to a file
	 *
	 * @param document DOM document
	 * @param filename filename
	 * @throws IOException in case of an input/output error
	 * @throws TransformerException in case of an transformation issue
	 */
	public static void writeFile(Document document, String filename) throws IOException, TransformerException {
		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer = transformerFactory.newTransformer();
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
		DOMSource source = new DOMSource(document);
		FileWriter writer = new FileWriter(new File(filename));
		StreamResult result = new StreamResult(writer);
		transformer.transform(source, result);
		writer.close();
	}



	/**
	 * checks if a condition is true
	 *
	 * @param condition value of the condition attribute
	 * @return result of the evaluation of the condition
	 */
	public static boolean checkCondition(String condition) {
		if ((condition == null) || condition.trim().equals("")) {
			return true;
		}

		String value  = condition.trim();
		if (value.charAt(0) == '!') {
			return System.getProperty(value.substring(1)) == null;
		}

		return System.getProperty(value) != null;
	}
}
