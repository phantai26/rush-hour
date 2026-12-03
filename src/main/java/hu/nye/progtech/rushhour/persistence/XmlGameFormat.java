package hu.nye.progtech.rushhour.persistence;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import hu.nye.progtech.rushhour.model.SavedGame;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Saves / loads a whole game (player name, round, board) as XML, using only the JDK (DOM).
 * The rows reuse the text grid of {@link BoardTextFormat}:
 * <pre>
 * &lt;game player="Anna" round="3"&gt;
 *   &lt;row&gt;..C.&lt;/row&gt;
 *   &lt;row&gt;AAC.&lt;/row&gt;
 * &lt;/game&gt;
 * </pre>
 */
public final class XmlGameFormat {

    private static final String GAME = "game";
    private static final String PLAYER = "player";
    private static final String ROUND = "round";
    private static final String ROW = "row";

    private XmlGameFormat() {
    }

    /**
     * Writes the game to an XML file.
     *
     * @param file the target file
     * @param game the game state
     * @throws IOException if the file cannot be written
     */
    public static void write(Path file, SavedGame game) throws IOException {
        try {
            Document document = newFactory().newDocumentBuilder().newDocument();
            Element root = document.createElement(GAME);
            root.setAttribute(PLAYER, game.playerName());
            root.setAttribute(ROUND, String.valueOf(game.round()));
            document.appendChild(root);
            for (String line : BoardTextFormat.toLines(game.board())) {
                Element row = document.createElement(ROW);
                row.setTextContent(line);
                root.appendChild(row);
            }
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(document), new StreamResult(file.toFile()));
        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException("Cannot write XML file " + file, e);
        }
    }

    /**
     * Reads a game from an XML file.
     *
     * @param file the file to read
     * @return the game state (round 1 if the file has no round)
     * @throws IOException if the file is missing or is not well-formed XML
     */
    public static SavedGame read(Path file) throws IOException {
        try {
            Element root = newFactory().newDocumentBuilder().parse(file.toFile()).getDocumentElement();
            NodeList rows = root.getElementsByTagName(ROW);
            List<String> lines = IntStream.range(0, rows.getLength())
                    .mapToObj(i -> rows.item(i).getTextContent())
                    .toList();
            String round = root.getAttribute(ROUND);
            return new SavedGame(root.getAttribute(PLAYER), round.isEmpty() ? 1 : Integer.parseInt(round),
                    BoardTextFormat.fromLines(lines));
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Cannot read XML file " + file, e);
        }
    }

    private static DocumentBuilderFactory newFactory() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // security best practice: forbid DOCTYPE, so no external entities (XXE) can be loaded
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return factory;
    }
}
