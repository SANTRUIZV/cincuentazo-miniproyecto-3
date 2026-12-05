package com.example.cincuentazo.view;

import com.example.cincuentazo.model.card.Card;
import java.io.InputStream;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Vista de una carta de la baraja.
 * <p>
 * Extiende {@link ImageView} para mostrar la cara de una {@link Card} o el
 * reverso. Las imágenes se buscan en
 * {@code /com/example/cincuentazo/images/} usando el nombre que devuelve
 * {@link Card#getImageName()} (por ejemplo {@code AS.png} o {@code 10D.png});
 * el reverso se llama {@code back.png}.
 * <p>
 * Si una imagen no existe, la vista no falla: dibuja un marcador de posición
 * para que la ventana siga siendo utilizable mientras se agregan los recursos.
 *
 * @author Juan Manuel Cadena
 * @version 1.0
 */
public class CardView extends ImageView {

    /** Ancho por defecto de la carta en píxeles. */
    public static final double CARD_WIDTH = 90.0;

    /** Alto por defecto de la carta en píxeles. */
    public static final double CARD_HEIGHT = 130.0;

    /** Carpeta de recursos donde están las imágenes de las cartas. */
    private static final String IMAGE_BASE_PATH =
            "/com/example/cincuentazo/images/";

    /** Nombre del archivo de la imagen del reverso. */
    private static final String BACK_IMAGE = "back.png";

    /** Imagen de respaldo cuando no se encuentra el reverso. */
    private static final Image FALLBACK_BACK =
            createPlaceholder(Color.web("#1f5f45"));

    /** Imagen de respaldo cuando no se encuentra la cara de una carta. */
    private static final Image FALLBACK_FACE =
            createPlaceholder(Color.WHITE);

    /** Carta que se está mostrando; {@code null} si se muestra el reverso. */
    private Card card;

    /** Indica si la vista está mostrando el reverso. */
    private boolean faceDown;

    /**
     * Crea una vista con el reverso de la carta.
     * <p>
     * Este constructor sin argumentos permite usar {@code <CardView/>} desde
     * el archivo FXML.
     */
    public CardView() {
        this(null);
    }

    /**
     * Crea una vista que muestra la carta indicada.
     *
     * @param card carta a mostrar; si es {@code null} se muestra el reverso
     */
    public CardView(Card card) {
        getStyleClass().add("card-view");
        setFitWidth(CARD_WIDTH);
        setFitHeight(CARD_HEIGHT);
        setPreserveRatio(true);
        setSmooth(true);
        setCache(true);
        showCard(card);
    }

    /**
     * Muestra la cara de una carta o el reverso si la carta es {@code null}.
     *
     * @param card carta a mostrar
     */
    public final void showCard(Card card) {
        this.card = card;
        if (card == null) {
            showBack();
            return;
        }
        faceDown = false;
        setImage(loadImage(card.getImageName(), FALLBACK_FACE));
        setAccessibleText("Carta " + card);
    }

    /**
     * Muestra el reverso de la carta.
     */
    public final void showBack() {
        faceDown = true;
        setImage(loadImage(BACK_IMAGE, FALLBACK_BACK));
        setAccessibleText("Carta boca abajo");
    }

    /**
     * Devuelve la carta que se está mostrando.
     *
     * @return la carta, o {@code null} si se muestra el reverso
     */
    public Card getCard() {
        return card;
    }

    /**
     * Indica si la vista muestra el reverso.
     *
     * @return {@code true} si la carta está boca abajo
     */
    public boolean isFaceDown() {
        return faceDown;
    }

    /**
     * Carga una imagen de los recursos de la aplicación.
     *
     * @param fileName nombre del archivo dentro de la carpeta de imágenes
     * @param fallback imagen que se devuelve si el archivo no existe o falla
     * @return la imagen cargada o la imagen de respaldo
     */
    private static Image loadImage(String fileName, Image fallback) {
        try (InputStream stream = CardView.class.getResourceAsStream(
                IMAGE_BASE_PATH + fileName)) {
            if (stream != null) {
                return new Image(stream);
            }
        } catch (Exception ignored) {
            // Se usa la imagen de respaldo para que la vista siga funcionando.
        }
        return fallback;
    }

    /**
     * Dibuja una imagen sencilla para usar cuando falta un archivo de carta.
     *
     * @param background color de fondo del marcador de posición
     * @return imagen generada en memoria
     */
    private static Image createPlaceholder(Color background) {
        int width = (int) CARD_WIDTH;
        int height = (int) CARD_HEIGHT;
        WritableImage image = new WritableImage(width, height);
        PixelWriter writer = image.getPixelWriter();
        Color border = Color.web("#d0d0d0");

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean edge = x < 2 || y < 2
                        || x >= width - 2 || y >= height - 2;
                writer.setColor(x, y, edge ? border : background);
            }
        }
        return image;
    }
}
