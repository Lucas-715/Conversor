import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import org.xml.sax.SAXParseException
import org.xml.sax.helpers.DefaultHandler

private const val ANDROID = "http://schemas.android.com/apk/res/android"

private fun parseManifest(text: String): Element {
    val builder = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
        isXIncludeAware = false
        isExpandEntityReferences = false
        setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "")
        setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")
    }.newDocumentBuilder()
    builder.setErrorHandler(object : DefaultHandler() {
        override fun fatalError(e: SAXParseException) = throw e
    })
    return try {
        builder.parse(InputSource(StringReader(text))).documentElement
    } catch (e: SAXParseException) {
        throw IllegalArgumentException("AndroidManifest.xml inválido ou com DTD na linha ${e.lineNumber}.", e)
    }
}

private data class Tag(val name: String, val attrs: Map<String, String>, val children: List<Tag>)

private fun Element.structure(depth: Int = 0): Tag {
    require(depth <= 6) { "Manifesto complexo demais para este perfil." }
    val attrs = (0 until attributes.length).map { attributes.item(it) }
        .filterNot { it.namespaceURI == XMLConstants.XMLNS_ATTRIBUTE_NS_URI }
        .associate { "${it.namespaceURI}:${it.localName}" to it.nodeValue }
    val children = (0 until childNodes.length).map { childNodes.item(it) }
    require(children.none { it.nodeType == Node.TEXT_NODE && it.nodeValue.isNotBlank() ||
        it.nodeType == Node.CDATA_SECTION_NODE }) { "Texto inesperado no manifesto." }
    return Tag("$namespaceURI:$localName", attrs, children.filterIsInstance<Element>().map { it.structure(depth + 1) })
}

fun manifestLabel(xml: String, expected: String): String {
    val root = parseManifest(xml)
    val app = requireNotNull(root.getElementsByTagName("application").item(0) as? Element) {
        "AndroidManifest.xml sem application."
    }
    val label = app.getAttributeNS(ANDROID, "label")
    require(label.isNotBlank() && label.matches(Regex("""[\p{L}0-9 _-]+"""))) { "Use um nome de app literal." }
    for (key in listOf("usesCleartextTraffic", "allowBackup")) {
        if (!app.hasAttributeNS(ANDROID, key)) app.setAttributeNS(ANDROID, "android:$key", "false")
    }
    require(root.structure() == parseManifest(expected.replace("@LABEL@", label)).structure()) {
        "AndroidManifest.xml fora do perfil. Revise permissões, atributos e componentes adicionais."
    }
    return label
}
