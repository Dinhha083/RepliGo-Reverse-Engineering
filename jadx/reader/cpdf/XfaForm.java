package com.cerience.reader.cpdf;

import android.util.Pair;
import com.cerience.reader.pdf.MemStream;
import com.cerience.reader.pdf.PDFArray;
import com.cerience.reader.pdf.PDFDict;
import com.cerience.reader.pdf.PDFRef;
import com.cerience.reader.pdf.PDFStream;
import com.cerience.reader.pdf.PDFString;
import com.microsoft.live.QueryParameters;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.SequenceInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.apache.commons.lang.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class XfaForm {
    private Map<String, XfaPacket> packets = new LinkedHashMap();
    private PdfForm pdfForm;
    private boolean renameHeaderFooter;

    private static class XfaPacket {
        ParseObject.ParseString name;
        ParseObject.ParseStream stream;
        ParseObject.ParseIndirect streamRef;

        XfaPacket(ParseObject.ParseString n, ParseObject.ParseStream s, ParseObject.ParseIndirect r) {
            this.name = n;
            this.stream = s;
            this.streamRef = r;
        }

        XfaPacket() {
        }
    }

    private class XfaDocument {
        Element data;
        XfaPacket dataset;
        Element datasets;
        Document doc;
        XfaPacket footer;
        XfaPacket header;

        private XfaDocument() {
        }

        /* synthetic */ XfaDocument(XfaForm xfaForm, XfaDocument xfaDocument) {
            this();
        }
    }

    public XfaForm(PdfForm pdfFormA, Object obj) {
        Element el;
        String tagName;
        this.pdfForm = pdfFormA;
        if (obj instanceof PDFArray) {
            PDFArray array = (PDFArray) obj;
            for (int i = 0; i < array.getLength(); i++) {
                Object obj2 = array.get(i * 2);
                String name = null;
                if (obj2 instanceof String) {
                    name = (String) obj2;
                } else if (obj2 instanceof PDFString) {
                    name = ((PDFString) obj2).getString();
                }
                Object obj3 = array.getNF((i * 2) + 1);
                if (obj3 instanceof PDFRef) {
                    Object obj4 = array.get((i * 2) + 1);
                    if (obj4 instanceof PDFStream) {
                        ParseObject.ParseString packetName = new ParseObject.ParseString(name);
                        ParseObject.ParseStream packetStream = (ParseObject.ParseStream) ParseObject.createObject(obj4);
                        ParseObject.ParseIndirect packetRef = new ParseObject.ParseIndirect(obj3);
                        this.packets.put(name, new XfaPacket(packetName, packetStream, packetRef));
                    }
                }
            }
            return;
        }
        if (obj instanceof PDFStream) {
            try {
                ParseObject.ParseStream packetStream2 = (ParseObject.ParseStream) ParseObject.createObject(obj);
                DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
                Document doc = db.parse(new ByteArrayInputStream(packetStream2.getData()));
                Element xdp = doc.getDocumentElement();
                NodeList kids = xdp.getChildNodes();
                for (int i2 = 0; i2 < kids.getLength(); i2++) {
                    Node kid = kids.item(i2);
                    if ((kid instanceof Element) && (tagName = (el = (Element) kid).getTagName()) != null && tagName.length() > 0) {
                        ParseObject.ParseString packetName2 = new ParseObject.ParseString(tagName);
                        ByteArrayOutputStream xmlBytes = new ByteArrayOutputStream();
                        writeNodeXml(el, xmlBytes);
                        PDFDict dict = new PDFDict(null);
                        byte[] xml = xmlBytes.toByteArray();
                        dict.put("/Length", new Integer(xml.length));
                        MemStream stream = new MemStream(xml, 0, xml.length, dict);
                        ParseObject.ParseStream pktStream = new ParseObject.ParseStream(stream);
                        this.packets.put(tagName, new XfaPacket(packetName2, pktStream, null));
                    }
                }
            } catch (Exception e) {
            }
        }
    }

    public boolean getRenameHeaderFooter() {
        return this.renameHeaderFooter;
    }

    public PDFRef getPacketRef(String string) {
        XfaPacket packet = findPacketNamed(string);
        if (packet == null) {
            return null;
        }
        return (PDFRef) packet.streamRef.getXpdfObj();
    }

    private XfaPacket findPacketNamed(String name) {
        XfaPacket result = this.packets.get(name);
        return result;
    }

    public void write(DataOutputStream dos, Iterable<PdfField> fieldIterable, List<PdfField> dirtyFields, PDFRef ref) throws Exception {
        if (findPacketNamed("datasets") == null) {
            createDataset(dos, translateFieldNames(fieldIterable), ref);
        } else {
            List<Pair<String, PdfField>> dirtyFieldNames = translateFieldNames(dirtyFields);
            rewriteDataset(dos, dirtyFieldNames);
        }
    }

    private static List<Pair<String, PdfField>> translateFieldNames(Iterable<PdfField> fields) {
        List<Pair<String, PdfField>> result = new ArrayList<>();
        for (PdfField field : fields) {
            String fieldName = field.fullyQualifiedName();
            result.add(new Pair<>(fieldName, field));
        }
        return result;
    }

    private void rewriteDataset(DataOutputStream dos, List<Pair<String, PdfField>> dirtyFields) throws Exception {
        Node data;
        this.renameHeaderFooter = false;
        XfaPacket footer = null;
        XfaPacket header = findPacketNamed("preamble");
        if (header != null) {
            footer = findPacketNamed("postamble");
            if (footer != null) {
                this.renameHeaderFooter = true;
            }
        } else {
            header = findPacketNamed("xdp:xdp");
            if (header != null) {
                footer = findPacketNamed("</xdp:xdp>");
            }
        }
        if (header == null || footer == null) {
            throw new Exception("no XDP header or footer");
        }
        XfaPacket datasetPacket = findPacketNamed("datasets");
        if (datasetPacket == null) {
            throw new Exception("no XDP datasets");
        }
        try {
            DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Vector<InputStream> vis = new Vector<>();
            vis.add(new ByteArrayInputStream(header.stream.streamData));
            vis.add(new ByteArrayInputStream(datasetPacket.stream.streamData));
            vis.add(new ByteArrayInputStream(footer.stream.streamData));
            Document doc = db.parse(new SequenceInputStream(vis.elements()));
            Element xdp = doc.getDocumentElement();
            Node datasetNode = null;
            NodeList datasets = xdp.getElementsByTagName("xfa:datasets");
            if (datasets != null && datasets.getLength() > 0) {
                datasetNode = datasets.item(0);
                NodeList dataNodes = ((Element) datasetNode).getElementsByTagName("xfa:data");
                if (dataNodes != null && dataNodes.getLength() > 0 && (data = dataNodes.item(0)) != null) {
                    updateFieldValues(doc, (Element) data, dirtyFields);
                }
            }
            ByteArrayOutputStream xfrmBytes = new ByteArrayOutputStream();
            writeNodeXml(datasetNode, xfrmBytes);
            byte[] xfrmBytesArray = PdfUtils.deflate(xfrmBytes.toByteArray());
            EncryptionContext ec = new EncryptionContext(this.pdfForm.getAcroFormDict().getXRef(), datasetPacket.streamRef.getNum(), datasetPacket.streamRef.getGen());
            ParseObject.ParseStream datasetStream = new ParseObject.ParseStream(null);
            datasetStream.streamMap.setValue("/Length", new ParseObject.ParseInteger(xfrmBytesArray.length));
            datasetStream.streamMap.setValue("/Filter", new ParseObject.ParseName("/FlateDecode"));
            datasetStream.streamData = xfrmBytesArray;
            datasetPacket.streamRef.writePdfDefine(dos, ec, datasetStream);
        } catch (Exception ex) {
            throw ex;
        }
    }

    private static void writeNodeXml(Node node, OutputStream outStream) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        Transformer transformer = factory.newTransformer();
        Properties outFormat = new Properties();
        outFormat.setProperty("indent", "yes");
        outFormat.setProperty(QueryParameters.METHOD, "xml");
        outFormat.setProperty("omit-xml-declaration", "yes");
        outFormat.setProperty("version", "1.0");
        outFormat.setProperty("encoding", "UTF-8");
        transformer.setOutputProperties(outFormat);
        DOMSource domSource = new DOMSource(node);
        transformer.transform(domSource, new StreamResult(outStream));
    }

    private static void updateFieldValues(Document doc, Element data, List<Pair<String, PdfField>> dirtyFields) {
        Map<String, List<Node>> nodeMap = new HashMap<>();
        fillNodeMap(data, StringUtils.EMPTY, nodeMap);
        for (Pair<String, PdfField> entry : dirtyFields) {
            Node findNode = null;
            List<Node> dataNodes = nodeMap.get(entry.first);
            if (dataNodes != null) {
                if (dataNodes.size() == 1) {
                    findNode = dataNodes.get(0);
                } else {
                    int index = getFieldIndex((PdfField) entry.second);
                    if (index < dataNodes.size()) {
                        findNode = dataNodes.get(index);
                    }
                }
            }
            if (findNode == null) {
                String baseName = extractBasename((String) entry.first);
                NodeList nodeList = data.getElementsByTagName(baseName);
                if (nodeList != null && nodeList.getLength() == 1) {
                    findNode = nodeList.item(0);
                }
            }
            if (findNode != null) {
                ((PdfField) entry.second).updateXfaNode(doc, findNode);
            } else {
                Node attrNode = findElementWithFieldAttr(data, (String) entry.first);
                if (attrNode != null) {
                    ((PdfField) entry.second).updateXfaAttribute(doc, (Element) attrNode, (String) entry.first);
                }
            }
        }
    }

    private static void fillNodeMap(Node node, String curName, Map<String, List<Node>> nodeMap) {
        if (node != null) {
            NodeList kids = node.getChildNodes();
            for (int i = 0; i < kids.getLength(); i++) {
                Node kid = kids.item(i);
                if (kid instanceof Element) {
                    StringBuffer buf = new StringBuffer();
                    buf.append(curName);
                    if (buf.toString().length() > 0) {
                        buf.append(".");
                    }
                    buf.append(((Element) kid).getTagName());
                    List<Node> nodeList = nodeMap.get(buf.toString());
                    if (nodeList == null) {
                        nodeList = new ArrayList<>();
                        nodeMap.put(buf.toString(), nodeList);
                    }
                    nodeList.add(kid);
                    fillNodeMap(kid, buf.toString(), nodeMap);
                }
            }
        }
    }

    private static String extractBasename(String name) {
        String lastName;
        String[] parts = name.split("\\.");
        if (parts.length > 1) {
            lastName = parts[parts.length - 1];
        } else {
            lastName = name;
        }
        Pattern p = Pattern.compile("(.+)\\[[0-9]+\\]$");
        Matcher m = p.matcher(lastName);
        if (m.matches()) {
            String result = m.group(1);
            return result;
        }
        String result2 = lastName;
        return result2;
    }

    private static int getFieldIndex(PdfField field) {
        String[] parts = field.getPartialName().split("\\[|\\]");
        if (parts.length == 2) {
            return Integer.valueOf(parts[1]).intValue();
        }
        return 0;
    }

    private static Node findElementWithFieldAttr(Node node, String key) {
        if (node.hasAttributes()) {
            Element el = (Element) node;
            if (el.hasAttribute(key)) {
                return node;
            }
        }
        if (node.hasChildNodes()) {
            NodeList kids = node.getChildNodes();
            for (int i = 0; i < kids.getLength(); i++) {
                Node kid = kids.item(i);
                Node found = findElementWithFieldAttr(kid, key);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void createDataset(DataOutputStream dos, List<Pair<String, PdfField>> fields, PDFRef ref) throws Exception {
        this.renameHeaderFooter = false;
        XfaPacket footer = null;
        XfaPacket header = findPacketNamed("preamble");
        if (header != null) {
            footer = findPacketNamed("postamble");
            if (footer != null) {
                this.renameHeaderFooter = true;
            }
        } else {
            header = findPacketNamed("xdp:xdp");
            if (header != null) {
                footer = findPacketNamed("</xdp:xdp>");
            }
        }
        if (header == null || footer == null) {
            throw new Exception("no XDP header or footer");
        }
        XfaPacket template = findPacketNamed("template");
        if (template == null) {
            throw new Exception("no XDP template");
        }
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Vector<InputStream> vis = new Vector<>();
        vis.add(new ByteArrayInputStream(header.stream.streamData));
        vis.add(new ByteArrayInputStream(template.stream.streamData));
        vis.add(new ByteArrayInputStream(footer.stream.streamData));
        Document doc = db.parse(new SequenceInputStream(vis.elements()));
        Element xdp = doc.getDocumentElement();
        Element templateEl = null;
        NodeList templates = xdp.getElementsByTagName("template");
        if (templates != null && templates.getLength() > 0) {
            templateEl = (Element) templates.item(0);
        }
        if (templateEl == null) {
            throw new Exception("did not find XDB template");
        }
        Element datasetsEl = doc.createElementNS("http://www.xfa.org/schema/xfa-data/1.0/", "xfa:datasets");
        xdp.appendChild(datasetsEl);
        Element dataEl = doc.createElement("xfa:data");
        datasetsEl.appendChild(dataEl);
        createDataFromTemplate(doc, dataEl, templateEl);
        updateFieldValues(doc, dataEl, fields);
        ByteArrayOutputStream xfrmBytes = new ByteArrayOutputStream();
        writeNodeXml(datasetsEl, xfrmBytes);
        byte[] xfrmBytesArray = PdfUtils.deflate(xfrmBytes.toByteArray());
        ParseObject.ParseStream datasetStream = new ParseObject.ParseStream(null);
        datasetStream.streamMap.setValue("/Length", new ParseObject.ParseInteger(xfrmBytesArray.length));
        datasetStream.streamMap.setValue("/Filter", new ParseObject.ParseName("/FlateDecode"));
        datasetStream.streamData = xfrmBytesArray;
        EncryptionContext ec = new EncryptionContext(this.pdfForm.getAcroFormDict().getXRef(), ref.getNum(), ref.getGen());
        new ParseObject.ParseIndirect(ref).writePdfDefine(dos, ec, datasetStream);
    }

    private static void createDataFromTemplate(Document doc, Element data, Element template) {
        NodeList kids = template.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++) {
            Node kid = kids.item(i);
            if (kid instanceof Element) {
                Element el = (Element) kid;
                String tagName = el.getTagName();
                if (tagName.equals("field") || tagName.equals("subform")) {
                    String name = el.getAttribute("name");
                    Element dataEl = data;
                    if (name != null && name.length() > 0) {
                        dataEl = doc.createElement(name);
                        data.appendChild(dataEl);
                    }
                    if (tagName.equals("subform")) {
                        createDataFromTemplate(doc, dataEl, el);
                    }
                }
            }
        }
    }

    void makeXfaNames(Set<String> names, Set<String> uniqueNames) {
        Element dataNode;
        try {
            Map<String, Integer> nameCounts = new HashMap<>();
            XfaDocument xfaDoc = assembleDatasetDocument();
            Element xdp = xfaDoc.doc.getDocumentElement();
            Element datasetNode = findChildElementNamed(xdp, "xfa:datasets", 2);
            if (datasetNode != null && (dataNode = findChildElementNamed(datasetNode, "xfa:data", 1)) != null) {
                walkFieldNames(dataNode, StringUtils.EMPTY, names, nameCounts);
                for (String key : nameCounts.keySet()) {
                    int count = nameCounts.get(key).intValue();
                    if (count == 1) {
                        uniqueNames.add(key);
                    }
                }
            }
        } catch (Exception e) {
        }
    }

    private XfaDocument assembleDatasetDocument() throws Exception {
        XfaDocument result = new XfaDocument(this, null);
        this.renameHeaderFooter = false;
        result.header = findPacketNamed("preamble");
        if (result.header != null) {
            result.footer = findPacketNamed("postamble");
            if (result.footer != null) {
                this.renameHeaderFooter = true;
            }
        } else {
            result.header = findPacketNamed("xdp:xdp");
            if (result.header != null) {
                result.footer = findPacketNamed("</xdp:xdp>");
            }
        }
        if (result.header == null || result.footer == null) {
            throw new Exception("no XDP header or footer");
        }
        result.dataset = findPacketNamed("datasets");
        if (result.dataset == null) {
            throw new Exception("no XDP datasets");
        }
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Vector<InputStream> vis = new Vector<>();
        vis.add(new ByteArrayInputStream(result.header.stream.streamData));
        vis.add(new ByteArrayInputStream(result.dataset.stream.streamData));
        vis.add(new ByteArrayInputStream(result.footer.stream.streamData));
        result.doc = db.parse(new SequenceInputStream(vis.elements()));
        return result;
    }

    private void walkFieldNames(Element el, String curName, Set<String> names, Map<String, Integer> nameCounts) {
        String tagName = el.getTagName();
        String nextName = null;
        if (tagName != null && tagName.length() > 0) {
            nextName = curName.length() > 0 ? String.valueOf(curName) + "." + tagName : tagName;
        }
        names.add(nextName);
        Integer count = nameCounts.get(tagName);
        nameCounts.put(tagName, Integer.valueOf(count == null ? 1 : count.intValue() + 1));
        NodeList kids = el.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++) {
            Node kid = kids.item(i);
            if (kid instanceof Element) {
                walkFieldNames((Element) kid, nextName, names, nameCounts);
            }
        }
    }

    private static Element findChildElementNamed(Element el, String name, int maxDepth) {
        NodeList kids = el.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++) {
            Node kid = kids.item(i);
            if (kid instanceof Element) {
                Element kidEl = (Element) kid;
                String tagName = el.getTagName();
                if (tagName != null && tagName.equals(name)) {
                    return kidEl;
                }
                if (maxDepth > 1) {
                    return findChildElementNamed(kidEl, name, maxDepth - 1);
                }
            }
        }
        return null;
    }

    private static PDFStream makeFakeXmlStream(PDFArray array) throws Exception {
        DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Vector<InputStream> vis = new Vector<>();
        for (int i = 0; i < array.getLength(); i++) {
            Object obj2 = array.get(i * 2);
            String name = null;
            if (obj2 instanceof String) {
                name = (String) obj2;
            } else if (obj2 instanceof PDFString) {
                name = ((PDFString) obj2).getString();
            }
            Object obj3 = array.getNF((i * 2) + 1);
            if (obj3 instanceof PDFRef) {
                Object obj4 = array.get((i * 2) + 1);
                if (obj4 instanceof PDFStream) {
                    new ParseObject.ParseString(name);
                    ParseObject.ParseStream packetStream = (ParseObject.ParseStream) ParseObject.createObject(obj4);
                    new ParseObject.ParseIndirect(obj3);
                    vis.add(new ByteArrayInputStream(packetStream.streamData));
                }
            }
        }
        InputStream xmlIn = new SequenceInputStream(vis.elements());
        ByteArrayOutputStream xmlBytes = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        while (true) {
            int c = xmlIn.read(buf, 0, buf.length);
            if (c > 0) {
                xmlBytes.write(buf, 0, c);
            } else {
                PDFDict dict = new PDFDict(null);
                byte[] result = xmlBytes.toByteArray();
                dict.put("/Length", new Integer(result.length));
                MemStream stream = new MemStream(result, 0, result.length, dict);
                return stream;
            }
        }
    }
}
