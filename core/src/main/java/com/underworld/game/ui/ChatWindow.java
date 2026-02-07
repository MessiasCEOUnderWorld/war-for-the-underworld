package com.underworld.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane.ScrollPaneStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.underworld.game.network.WebSocketManager;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.*;

/**
 * Janela de chat:
 * - Oculta por padrão
 * - Abre/fecha por atalho (gerenciado pelo MapScreen)
 * - Quando aberta, captura teclado e mostra mensagens com scroll.
 */
public class ChatWindow extends Window {

    private TextField inputField;
    private Table messageTable;
    private ScrollPane scrollPane;

    private final Skin skin;
    private final WebSocketManager webSocketManager;

    private boolean open = false;

    public ChatWindow(String title, Skin skin, WebSocketManager webSocketManager) {
        super(title, skin);
        this.skin = skin;
        this.webSocketManager = webSocketManager;

        setupWindowStyle();
        setupUI();

        // Começa oculto (como você quer)
        setOpen(false);

        // Listener de mensagens do WebSocket
        if (webSocketManager != null) {
            webSocketManager.setMessageListener(new WebSocketManager.MessageListener() {
                @Override
                public void onMessageReceived(String channel, String sender, String message) {
                    Gdx.app.postRunnable(() -> addMessage(sender, message));
                }

                @Override
                public void onConnectionError(String error) {
                    Gdx.app.error("ChatWindow", "Erro na conexão: " + error);
                }
            });
        }

        // Visual/Comportamento de janela
        setMovable(true);
        setResizable(false);
        setKeepWithinStage(true);
        padTop(28); // espaço pro título
    }

    private void setupWindowStyle() {
        WindowStyle ws = new WindowStyle(skin.get(WindowStyle.class));

        // Fonte do título: tenta custom, senão usa skin
        try {
            ws.titleFont = new BitmapFont(Gdx.files.internal("fonts/chat_font.fnt"));
        } catch (Exception e) {
            ws.titleFont = safeFont("window", "default", "font");
            Gdx.app.log("ChatWindow", "[WARN] fonts/chat_font.fnt não encontrado. Usando fonte do skin.");
        }

        ws.titleFontColor = Color.ORANGE;

        // Fundo (usar drawables existentes do skin)
        try {
            ws.background = skin.newDrawable("window", new Color(0.10f, 0.10f, 0.10f, 0.75f));
        } catch (Exception e) {
            ws.background = skin.newDrawable("alpha", new Color(0.10f, 0.10f, 0.10f, 0.75f));
        }

        setStyle(ws);
    }

    private void setupUI() {
        // Tabela de mensagens
        messageTable = new Table();
        messageTable.align(Align.topLeft);

        // ScrollPane
        ScrollPaneStyle spStyle = new ScrollPaneStyle();
        try {
            spStyle.background = skin.getDrawable("list");
        } catch (Exception e) {
            spStyle.background = skin.newDrawable("alpha", new Color(0, 0, 0, 0.45f));
        }

        scrollPane = new ScrollPane(messageTable, spStyle);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);

        // Campo de input
        inputField = new TextField("", buildTextFieldStyle());
        inputField.setMessageText("Digite e pressione ENTER...");

        // ENTER envia, ESC fecha (se estiver aberto)
        inputField.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ENTER) {
                    String msg = inputField.getText().trim();
                    if (!msg.isEmpty()) {
                        sendMessage("local", msg);
                        inputField.setText("");
                        // opcional: também espelha no próprio chat localmente
                        addMessage("Você", msg);
                    }
                    return true;
                }
                if (keycode == Input.Keys.ESCAPE) {
                    // quem decide o toggle é o MapScreen,
                    // mas fechar aqui ajuda quando o foco está preso no campo.
                    setOpen(false);
                    return true;
                }
                return false;
            }
        });

        // Layout dentro da janela
        defaults().pad(6);

        add(scrollPane).width(420).height(260).growX().row();
        add(inputField).width(420).height(40).growX().row();

        pack();
    }

    private TextFieldStyle buildTextFieldStyle() {
        TextFieldStyle tfs = new TextFieldStyle();
        tfs.font = safeFont("default", "font", "window");
        tfs.fontColor = Color.WHITE;

        try { tfs.background = skin.getDrawable("textfield_bg"); }
        catch (Exception e) { tfs.background = skin.newDrawable("alpha", new Color(0, 0, 0, 0.65f)); }

        try { tfs.focusedBackground = skin.getDrawable("textfield_focused"); } catch (Exception ignored) {}
        try { tfs.cursor = skin.getDrawable("black"); } catch (Exception ignored) {}
        try { tfs.selection = skin.getDrawable("highlight"); } catch (Exception ignored) {}

        return tfs;
    }

    private BitmapFont safeFont(String... names) {
        for (String n : names) {
            try { return skin.getFont(n); } catch (Exception ignored) {}
        }
        // fallback extremo
        return new BitmapFont();
    }

    /** Abre/fecha o chat (oculto por padrão). */
    public void setOpen(boolean open) {
        this.open = open;
        setVisible(open);
        setTouchable(open ? Touchable.enabled : Touchable.disabled);

        if (!open) {
            // Quando fecha, limpa foco
            if (getStage() != null) getStage().setKeyboardFocus(null);
        }
    }

    public boolean isOpen() {
        return open;
    }

    /** Deve ser chamado quando abrir o chat, pra capturar teclado. */
    public void focus(Stage stage) {
        if (stage == null) return;
        stage.setKeyboardFocus(inputField);
    }

    private void sendMessage(String channel, String message) {
        if (webSocketManager != null) {
            // Mantém sua assinatura: sendMessage(channel, message)
            webSocketManager.sendMessage(channel, "Jogador: " + message);
        }
    }

    public void addMessage(String sender, String message) {
        Label.LabelStyle ls = new Label.LabelStyle(safeFont("default", "font", "window"), Color.WHITE);
        Label label = new Label(sender + ": " + message, ls);
        label.setWrap(true);

        // GrowX + largura ajudam o wrap a funcionar consistente
        messageTable.add(label).width(400).growX().left().pad(4).row();

        // Força layout e scroll pro fim (isso resolve “log aparece mas UI não”)
        messageTable.invalidateHierarchy();
        messageTable.layout();

        scrollPane.invalidateHierarchy();
        scrollPane.layout();
        scrollPane.setScrollY(scrollPane.getMaxY());
    }
}
